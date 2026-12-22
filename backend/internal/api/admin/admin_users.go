package admin

import (
	"context"
	"database/sql"
	"encoding/json"
	"net/http"
	"strconv"
	"strings"
	"time"

	"mana-app/backend/internal/api/shared"
)

const subscriptionTimeLayout = "2006-01-02 15:04:05"

// Legacy tables are optional on a fresh installation. Login rows represent
// requests for a code and do not establish that the number was verified.
const knownAdminUsers = `WITH legacyRaw AS (
	SELECT '' AS rawPhone,'' AS seenAt,'' AS source WHERE 0 /* LEGACY_SOURCES */
), legacyPhones AS (
	SELECT rawPhone,seenAt,source,CASE
	WHEN rawPhone NOT GLOB '*[^0-9]*' AND length(rawPhone)=10 AND rawPhone GLOB '9*' THEN rawPhone
	WHEN rawPhone NOT GLOB '*[^0-9]*' AND length(rawPhone)=11 AND rawPhone GLOB '09*' THEN substr(rawPhone,2)
	WHEN rawPhone NOT GLOB '*[^0-9]*' AND length(rawPhone)=12 AND rawPhone GLOB '989*' THEN substr(rawPhone,3)
	WHEN length(rawPhone)=13 AND rawPhone GLOB '+989*' AND substr(rawPhone,2) NOT GLOB '*[^0-9]*' THEN substr(rawPhone,4)
	ELSE '' END AS phone FROM legacyRaw
), known AS (
	SELECT phone,COALESCE(MIN(seenAt),'') AS firstSeen,
	CASE WHEN MAX(source='current') THEN 'current' WHEN MAX(source='legacy_account') THEN 'legacy_account'
	WHEN MAX(source='legacy_payment') THEN 'legacy_payment' ELSE 'legacy_login' END AS source FROM (
		SELECT phone,createdAt AS seenAt,'current' AS source FROM ApiTokens
		UNION ALL SELECT phone,startsAt,'current' FROM AppEntitlements
		UNION ALL SELECT phone,createdAt,'current' FROM PaymentTransactions
		UNION ALL SELECT phone,createdAt,'current' FROM ManaPaymentOrders
		UNION ALL SELECT phone,seenAt,source FROM legacyPhones
	) WHERE phone<>'' GROUP BY phone
), adminUserList AS (
	SELECT k.phone,k.firstSeen,k.source,COALESCE(e.startsAt,'') AS startsAt,
	COALESCE(e.expiresAt,'') AS expiresAt,
	CASE WHEN e.phone IS NULL THEN 'none'
	WHEN e.expiresAt<=strftime('%Y-%m-%d %H:%M:%S','now') THEN 'expired'
	WHEN e.startsAt>strftime('%Y-%m-%d %H:%M:%S','now') THEN 'scheduled'
	ELSE 'active' END AS subscriptionStatus
	FROM known k LEFT JOIN AppEntitlements e ON e.phone=k.phone
) `

// Build only from known legacy columns that actually exist in this database.
func (s *Handler) adminUserQuery(ctx context.Context) (string, bool, error) {
	var sources strings.Builder
	legacyPayments := false
	for _, table := range []string{"Login", "ZarinpalPurchaces", "Users"} {
		rows, err := s.db.QueryContext(ctx, `SELECT name FROM pragma_table_info(?)`, table)
		if err != nil {
			return "", false, err
		}
		columns := map[string]bool{}
		for rows.Next() {
			var name string
			if err = rows.Scan(&name); err != nil {
				rows.Close()
				return "", false, err
			}
			columns[strings.ToLower(name)] = true
		}
		err = rows.Err()
		rows.Close()
		if err != nil {
			return "", false, err
		}
		phone, seen, source := "", "NULL", ""
		switch table {
		case "Login":
			if columns["phone"] {
				phone, source = "phone", "legacy_login"
			}
		case "ZarinpalPurchaces":
			if columns["mobile"] {
				phone, source = "mobile", "legacy_payment"
			}
			if columns["purchasetime"] {
				seen = "NULLIF(purchaseTime,'')"
			}
			legacyPayments = phone != "" && columns["purchasetime"] && columns["price"] && columns["purchasestate"] && columns["sku"]
		case "Users":
			if columns["phone"] {
				phone = "phone"
			} else if columns["mobile"] {
				phone = "mobile"
			}
			if phone != "" {
				source = "legacy_account"
			}
			if columns["createdat"] {
				seen = "NULLIF(createdAt,'')"
			}
		}
		if phone != "" {
			sources.WriteString(" UNION ALL SELECT trim(CAST(" + phone + " AS TEXT))," + seen + ",'" + source + "' FROM " + table)
		}
	}
	return strings.Replace(knownAdminUsers, "/* LEGACY_SOURCES */", sources.String(), 1), legacyPayments, nil
}

type adminUser struct {
	Phone     string `json:"phone"`
	FirstSeen string `json:"first_seen"`
	StartsAt  string `json:"starts_at"`
	ExpiresAt string `json:"expires_at"`
	Status    string `json:"subscription_status"`
	Source    string `json:"source"`
}

func scanAdminUser(row *sql.Row) (adminUser, error) {
	var u adminUser
	err := row.Scan(&u.Phone, &u.FirstSeen, &u.StartsAt, &u.ExpiresAt, &u.Status, &u.Source)
	return u, err
}

func (s *Handler) adminUsers(w http.ResponseWriter, r *http.Request) {
	q := r.URL.Query()
	search, status := strings.TrimSpace(q.Get("search")), q.Get("status")
	if status == "" {
		status = "all"
	}
	if len(search) > 32 || (status != "all" && status != "active" && status != "expired" && status != "none" && status != "scheduled") {
		shared.WriteError(w, 400, "invalid user filter")
		return
	}
	limit, offset := 25, 0
	if n, err := strconv.Atoi(q.Get("limit")); err == nil && n > 0 && n <= 100 {
		limit = n
	}
	if n, err := strconv.Atoi(q.Get("offset")); err == nil && n >= 0 && n <= 1000000 {
		offset = n
	}
	query, _, err := s.adminUserQuery(r.Context())
	if err != nil {
		shared.WriteError(w, 503, "users unavailable")
		return
	}
	where := ` FROM adminUserList WHERE (?='' OR instr(phone,?)>0) AND (?='all' OR subscriptionStatus=?)`
	var total int
	if err := s.db.QueryRowContext(r.Context(), query+`SELECT COUNT(*)`+where, search, search, status, status).Scan(&total); err != nil {
		shared.WriteError(w, 503, "users unavailable")
		return
	}
	rows, err := s.db.QueryContext(r.Context(), query+`SELECT phone,firstSeen,startsAt,expiresAt,subscriptionStatus,source`+where+` ORDER BY firstSeen DESC,phone LIMIT ? OFFSET ?`, search, search, status, status, limit, offset)
	if err != nil {
		shared.WriteError(w, 503, "users unavailable")
		return
	}
	defer rows.Close()
	users := make([]adminUser, 0)
	for rows.Next() {
		var u adminUser
		if err = rows.Scan(&u.Phone, &u.FirstSeen, &u.StartsAt, &u.ExpiresAt, &u.Status, &u.Source); err != nil {
			shared.WriteError(w, 503, "users unavailable")
			return
		}
		users = append(users, u)
	}
	if rows.Err() != nil {
		shared.WriteError(w, 503, "users unavailable")
		return
	}
	shared.WriteJSON(w, 200, map[string]any{"users": users, "total": total, "limit": limit, "offset": offset})
}

func (s *Handler) adminUserDetail(w http.ResponseWriter, r *http.Request) {
	phone := r.PathValue("phone")
	userQuery, legacyPayments, err := s.adminUserQuery(r.Context())
	if err != nil {
		shared.WriteError(w, 503, "user unavailable")
		return
	}
	u, err := scanAdminUser(s.db.QueryRowContext(r.Context(), userQuery+`SELECT phone,firstSeen,startsAt,expiresAt,subscriptionStatus,source FROM adminUserList WHERE phone=?`, phone))
	if err == sql.ErrNoRows {
		shared.WriteError(w, 404, "user not found")
		return
	}
	if err != nil {
		shared.WriteError(w, 503, "user unavailable")
		return
	}
	queries := map[string]string{
		"orders":       `SELECT orderId,status,amount,currency,createdAt,COALESCE(verifiedAt,'') AS verifiedAt FROM ManaPaymentOrders WHERE phone=? ORDER BY createdAt DESC LIMIT 30`,
		"transactions": `SELECT provider,status,amount,createdAt,COALESCE(verifiedAt,'') AS verifiedAt FROM PaymentTransactions WHERE phone=? ORDER BY createdAt DESC LIMIT 30`,
		"changes":      `SELECT action,COALESCE(previousExpiresAt,'') AS previousExpiresAt,newExpiresAt,reason,createdAt FROM AdminSubscriptionChanges WHERE phone=? ORDER BY id DESC LIMIT 50`,
	}
	if legacyPayments {
		queries["legacy_payments"] = userQuery + `SELECT sku,price,purchaseState,purchaseTime FROM ZarinpalPurchaces WHERE trim(CAST(mobile AS TEXT)) IN (SELECT rawPhone FROM legacyPhones WHERE phone=? AND source='legacy_payment') ORDER BY purchaseTime DESC LIMIT 30`
	}
	result := map[string]any{"user": u}
	result["legacy_payments"] = []map[string]any{}
	for name, historyQuery := range queries {
		rows, queryErr := s.db.QueryContext(r.Context(), historyQuery, phone)
		if queryErr != nil {
			shared.WriteError(w, 503, "user history unavailable")
			return
		}
		items, scanErr := scanAdminRows(rows)
		rows.Close()
		if scanErr != nil {
			shared.WriteError(w, 503, "user history unavailable")
			return
		}
		result[name] = items
	}
	shared.WriteJSON(w, 200, result)
}

func (s *Handler) adminUserSubscription(w http.ResponseWriter, r *http.Request) {
	var input struct {
		Action            string  `json:"action"`
		Days              int     `json:"days"`
		Reason            string  `json:"reason"`
		ExpectedExpiresAt *string `json:"expected_expires_at"`
	}
	if json.NewDecoder(http.MaxBytesReader(w, r.Body, 4096)).Decode(&input) != nil {
		shared.WriteError(w, 400, "invalid subscription change")
		return
	}
	input.Reason = strings.TrimSpace(input.Reason)
	if (input.Action != "extend" && input.Action != "expire") || (input.Action == "extend" && (input.Days < 1 || input.Days > 3650)) || input.Reason == "" || len([]rune(input.Reason)) > 240 || input.ExpectedExpiresAt == nil {
		shared.WriteError(w, 400, "invalid subscription change")
		return
	}
	phone := r.PathValue("phone")
	userQuery, _, err := s.adminUserQuery(r.Context())
	if err != nil {
		shared.WriteError(w, 503, "subscription unavailable")
		return
	}
	tx, err := s.db.BeginTx(r.Context(), nil)
	if err != nil {
		shared.WriteError(w, 503, "subscription unavailable")
		return
	}
	defer tx.Rollback()
	var exists int
	err = tx.QueryRowContext(r.Context(), userQuery+`SELECT 1 FROM adminUserList WHERE phone=?`, phone).Scan(&exists)
	if err == sql.ErrNoRows {
		shared.WriteError(w, 404, "user not found")
		return
	}
	if err != nil {
		shared.WriteError(w, 503, "subscription unavailable")
		return
	}
	var starts, expires string
	err = tx.QueryRowContext(r.Context(), `SELECT startsAt,expiresAt FROM AppEntitlements WHERE phone=?`, phone).Scan(&starts, &expires)
	if err != nil && err != sql.ErrNoRows {
		shared.WriteError(w, 503, "subscription unavailable")
		return
	}
	if *input.ExpectedExpiresAt != expires {
		shared.WriteError(w, 409, "subscription changed; reload user")
		return
	}
	now := time.Now().UTC().Truncate(time.Second)
	nowText := now.Format(subscriptionTimeLayout)
	start, startErr := time.Parse(subscriptionTimeLayout, starts)
	end, endErr := time.Parse(subscriptionTimeLayout, expires)
	if expires != "" && (startErr != nil || endErr != nil) {
		shared.WriteError(w, 409, "invalid existing subscription dates")
		return
	}
	var nextStart, nextEnd time.Time
	if input.Action == "extend" {
		nextStart, nextEnd = now, now
		if endErr == nil && end.After(now) {
			nextEnd = end
			if startErr == nil && !start.After(now) {
				nextStart = start
			}
		}
		nextEnd = nextEnd.AddDate(0, 0, input.Days)
	} else {
		if endErr != nil || !end.After(now) {
			shared.WriteError(w, 409, "no current subscription to expire")
			return
		}
		nextStart, nextEnd = start, now
		if nextStart.After(now) {
			nextStart = now
		}
	}
	newExpiry := nextEnd.Format(subscriptionTimeLayout)
	_, err = tx.ExecContext(r.Context(), `INSERT INTO AppEntitlements(phone,startsAt,expiresAt,updatedAt) VALUES(?,?,?,?) ON CONFLICT(phone) DO UPDATE SET startsAt=excluded.startsAt,expiresAt=excluded.expiresAt,updatedAt=excluded.updatedAt`, phone, nextStart.Format(subscriptionTimeLayout), newExpiry, nowText)
	if err == nil {
		_, err = tx.ExecContext(r.Context(), `INSERT INTO AdminSubscriptionChanges(phone,action,previousExpiresAt,newExpiresAt,reason,createdAt) VALUES(?,?,?,?,?,?)`, phone, input.Action, shared.NullIfEmpty(expires), newExpiry, input.Reason, nowText)
	}
	if err != nil || tx.Commit() != nil {
		shared.WriteError(w, 503, "subscription could not be changed")
		return
	}
	shared.WriteJSON(w, 200, map[string]string{"status": "success", "expires_at": newExpiry})
}
