package main

import (
	"context"
	"database/sql"
	"encoding/base64"
	"encoding/json"
	"fmt"
	"os"
	"path/filepath"
	"sort"
	"strings"
)

// financialDiff writes a private, reviewable change journal between two
// consistent SQLite backups. It never writes to either database or to MySQL.
func financialDiff(ctx context.Context, baseline, current, destination string) error {
	open := func(path string) (*sql.DB, error) {
		abs, err := filepath.Abs(path)
		if err != nil {
			return nil, err
		}
		if _, err = os.Stat(abs); err != nil {
			return nil, err
		}
		return sql.Open("sqlite", "file:"+filepath.ToSlash(abs)+"?mode=ro&_pragma=query_only(1)")
	}
	old, err := open(baseline)
	if err != nil {
		return err
	}
	defer old.Close()
	newDB, err := open(current)
	if err != nil {
		return err
	}
	defer newDB.Close()
	oldTx, err := old.BeginTx(ctx, &sql.TxOptions{ReadOnly: true})
	if err != nil {
		return err
	}
	defer oldTx.Rollback()
	newTx, err := newDB.BeginTx(ctx, &sql.TxOptions{ReadOnly: true})
	if err != nil {
		return err
	}
	defer newTx.Rollback()
	// Refuse to overwrite an existing journal.
	out, err := os.OpenFile(destination, os.O_WRONLY|os.O_CREATE|os.O_EXCL, 0600)
	if err != nil {
		return err
	}
	complete := false
	defer func() {
		out.Close()
		if !complete {
			os.Remove(destination)
		}
	}()
	encoder := json.NewEncoder(out)
	for _, table := range []string{"ApiTokens", "AuthOtpChallenges", "AuthRateLimits", "AppPlan", "AppEntitlements", "PaymentTransactions", "ManaPaymentOrders", "ManaPaymentRequests", "ManaPaymentWebhookEvents"} {
		before, err := financialRows(ctx, oldTx, table)
		if err != nil {
			return fmt.Errorf("baseline %s: %w", table, err)
		}
		after, err := financialRows(ctx, newTx, table)
		if err != nil {
			return fmt.Errorf("current %s: %w", table, err)
		}
		keys := make(map[string]bool)
		for key := range before {
			keys[key] = true
		}
		for key := range after {
			keys[key] = true
		}
		ordered := make([]string, 0, len(keys))
		for key := range keys {
			ordered = append(ordered, key)
		}
		sort.Strings(ordered)
		for _, key := range ordered {
			a, b := before[key], after[key]
			aJSON, _ := json.Marshal(a)
			bJSON, _ := json.Marshal(b)
			if string(aJSON) == string(bJSON) {
				continue
			}
			if err = encoder.Encode(map[string]any{"table": table, "primary_key": json.RawMessage(key), "before": a, "after": b}); err != nil {
				return err
			}
		}
	}
	if err = out.Sync(); err != nil {
		return err
	}
	if err = out.Close(); err != nil {
		return err
	}
	complete = true
	return nil
}

func financialRows(ctx context.Context, tx *sql.Tx, table string) (map[string]map[string]any, error) {
	// table is selected exclusively from the fixed list above.
	info, err := tx.QueryContext(ctx, `PRAGMA table_info("`+table+`")`)
	if err != nil {
		return nil, err
	}
	pk := make(map[int]string)
	for info.Next() {
		var cid, notNull, position int
		var name, typ string
		var defaultValue any
		if err = info.Scan(&cid, &name, &typ, &notNull, &defaultValue, &position); err != nil {
			info.Close()
			return nil, err
		}
		if position > 0 {
			pk[position] = name
		}
	}
	err = info.Err()
	info.Close()
	if err != nil {
		return nil, err
	}
	if len(pk) == 0 {
		return nil, fmt.Errorf("missing table or primary key")
	}
	rows, err := tx.QueryContext(ctx, `SELECT * FROM "`+strings.ReplaceAll(table, `"`, `""`)+`"`)
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	columns, err := rows.Columns()
	if err != nil {
		return nil, err
	}
	result := make(map[string]map[string]any)
	for rows.Next() {
		values := make([]any, len(columns))
		pointers := make([]any, len(columns))
		for i := range values {
			pointers[i] = &values[i]
		}
		if err = rows.Scan(pointers...); err != nil {
			return nil, err
		}
		row := make(map[string]any, len(columns))
		for i, col := range columns {
			if bytes, ok := values[i].([]byte); ok {
				// JSON otherwise silently turns BLOBs into ordinary strings,
				// indistinguishable from text during financial reconciliation.
				row[col] = map[string]string{"$base64": base64.StdEncoding.EncodeToString(bytes)}
			} else {
				row[col] = values[i]
			}
		}
		key := make([]any, len(pk))
		for i := range key {
			key[i] = row[pk[i+1]]
		}
		encoded, err := json.Marshal(key)
		if err != nil {
			return nil, err
		}
		result[string(encoded)] = row
	}
	return result, rows.Err()
}
