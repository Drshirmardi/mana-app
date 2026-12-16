package main

import (
	"context"
	"encoding/base64"
	"encoding/json"
	"os"
	"path/filepath"
	"strings"
	"testing"

	"mana-app/backend/internal/database"
)

func TestFinancialDiffPreservesBeforeAfterAndRefusesOverwrite(t *testing.T) {
	ctx := context.Background()
	dir := t.TempDir()
	db, err := database.Open(ctx, filepath.Join(dir, "data"))
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	baseline, current, journal := filepath.Join(dir, "before.sqlite"), filepath.Join(dir, "after.sqlite"), filepath.Join(dir, "diff.jsonl")
	if err = database.Backup(ctx, db, baseline); err != nil {
		t.Fatal(err)
	}
	if _, err = db.ExecContext(ctx, "INSERT INTO AppEntitlements(phone,startsAt,expiresAt,updatedAt) VALUES('9120000000','2026-01-01','2027-01-01','2026-01-01')"); err != nil {
		t.Fatal(err)
	}
	if err = database.Backup(ctx, db, current); err != nil {
		t.Fatal(err)
	}
	if err = financialDiff(ctx, baseline, current, journal); err != nil {
		t.Fatal(err)
	}
	data, err := os.ReadFile(journal)
	if err != nil {
		t.Fatal(err)
	}
	var row struct {
		Table  string         `json:"table"`
		Before any            `json:"before"`
		After  map[string]any `json:"after"`
	}
	if err = json.Unmarshal([]byte(strings.TrimSpace(string(data))), &row); err != nil {
		t.Fatal(err)
	}
	if row.Table != "AppEntitlements" || row.Before != nil || row.After["phone"] != "9120000000" {
		t.Fatalf("unexpected journal: %s", data)
	}
	if financialDiff(ctx, baseline, current, journal) == nil {
		t.Fatal("overwrote journal")
	}
}

func TestFinancialDiffPreservesBinaryGatewayBody(t *testing.T) {
	ctx := context.Background()
	dir := t.TempDir()
	db, err := database.Open(ctx, filepath.Join(dir, "data"))
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	baseline, current, journal := filepath.Join(dir, "before.sqlite"), filepath.Join(dir, "after.sqlite"), filepath.Join(dir, "diff.jsonl")
	if err = database.Backup(ctx, db, baseline); err != nil {
		t.Fatal(err)
	}
	body := []byte{0, 255, 1, 128}
	_, err = db.ExecContext(ctx, `INSERT INTO ManaPaymentOrders(orderId,reference,phone,planId,requestKey,amount,currency,durationDays,status,gatewayCreateBody,createdAt,updatedAt) VALUES('order','reference','phone',1,'key',100,'IRR',30,'CREATING',?,'now','now')`, body)
	if err != nil {
		t.Fatal(err)
	}
	if err = database.Backup(ctx, db, current); err != nil {
		t.Fatal(err)
	}
	if err = financialDiff(ctx, baseline, current, journal); err != nil {
		t.Fatal(err)
	}
	data, err := os.ReadFile(journal)
	if err != nil {
		t.Fatal(err)
	}
	var entry struct {
		Table string `json:"table"`
		After struct {
			Body struct {
				Base64 string `json:"$base64"`
			} `json:"gatewayCreateBody"`
		} `json:"after"`
	}
	if err = json.Unmarshal(data, &entry); err != nil {
		t.Fatal(err)
	}
	decoded, err := base64.StdEncoding.DecodeString(entry.After.Body.Base64)
	if err != nil || entry.Table != "ManaPaymentOrders" || string(decoded) != string(body) {
		t.Fatalf("binary journal did not round-trip: %s, %v", data, err)
	}
}
