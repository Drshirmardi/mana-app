package admin

import (
	"context"
	"encoding/json"
	"net/http"
	"net/http/httptest"
	"strings"
	"testing"
	"time"

	"mana-app/backend/internal/config"
	"mana-app/backend/internal/database"
	medialib "mana-app/backend/internal/media"
)

func TestAdminSubscriptionManagement(t *testing.T) {
	db, err := database.Open(context.Background(), t.TempDir())
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	h := &Handler{db: db}
	phone := "9000000000"
	if _, err = db.Exec(`INSERT INTO PaymentTransactions(provider,providerTransactionId,phone,amount,status,createdAt) VALUES('legacy','test',?,100,'PAID','2025-01-01 00:00:00')`, phone); err != nil {
		t.Fatal(err)
	}
	change := func(action string, days int, reason string) *httptest.ResponseRecorder {
		var expiry string
		_ = db.QueryRow(`SELECT expiresAt FROM AppEntitlements WHERE phone=?`, phone).Scan(&expiry)
		body, _ := json.Marshal(map[string]any{"action": action, "days": days, "reason": reason, "expected_expires_at": expiry})
		r := httptest.NewRequest(http.MethodPost, "/", strings.NewReader(string(body)))
		r.SetPathValue("phone", phone)
		w := httptest.NewRecorder()
		h.adminUserSubscription(w, r)
		return w
	}
	if w := change("extend", 30, "manual grant"); w.Code != 200 {
		t.Fatalf("grant: %d %s", w.Code, w.Body.String())
	}
	stale := httptest.NewRequest(http.MethodPost, "/", strings.NewReader(`{"action":"extend","days":30,"reason":"retry","expected_expires_at":""}`))
	stale.SetPathValue("phone", phone)
	conflict := httptest.NewRecorder()
	h.adminUserSubscription(conflict, stale)
	if conflict.Code != 409 {
		t.Fatalf("stale change: %d", conflict.Code)
	}
	var firstExpiry string
	if err = db.QueryRow(`SELECT expiresAt FROM AppEntitlements WHERE phone=?`, phone).Scan(&firstExpiry); err != nil {
		t.Fatal(err)
	}
	if w := change("extend", 10, "extension"); w.Code != 200 {
		t.Fatalf("extend: %d %s", w.Code, w.Body.String())
	}
	var secondExpiry string
	if err = db.QueryRow(`SELECT expiresAt FROM AppEntitlements WHERE phone=?`, phone).Scan(&secondExpiry); err != nil {
		t.Fatal(err)
	}
	first, err := time.Parse(subscriptionTimeLayout, firstExpiry)
	if err != nil {
		t.Fatal(err)
	}
	second, err := time.Parse(subscriptionTimeLayout, secondExpiry)
	if err != nil {
		t.Fatal(err)
	}
	if !second.Equal(first.AddDate(0, 0, 10)) {
		t.Fatal("extension did not preserve remaining time")
	}
	if w := change("expire", 30, "end subscription"); w.Code != 200 {
		t.Fatalf("expire: %d %s", w.Code, w.Body.String())
	}
	if w := change("extend", 0, "invalid"); w.Code != 400 {
		t.Fatalf("invalid change: %d", w.Code)
	}
	var payments, changes int
	if err = db.QueryRow(`SELECT COUNT(*) FROM PaymentTransactions WHERE phone=?`, phone).Scan(&payments); err != nil {
		t.Fatal(err)
	}
	if err = db.QueryRow(`SELECT COUNT(*) FROM AdminSubscriptionChanges WHERE phone=?`, phone).Scan(&changes); err != nil {
		t.Fatal(err)
	}
	if payments != 1 || changes != 3 {
		t.Fatalf("payments=%d changes=%d", payments, changes)
	}
	list := httptest.NewRecorder()
	h.adminUsers(list, httptest.NewRequest(http.MethodGet, "/?search=9000&status=expired", nil))
	var response struct {
		Total int         `json:"total"`
		Users []adminUser `json:"users"`
	}
	if list.Code != 200 || json.Unmarshal(list.Body.Bytes(), &response) != nil || response.Total != 1 || len(response.Users) != 1 || response.Users[0].Status != "expired" {
		t.Fatalf("list: %d %s", list.Code, list.Body.String())
	}
	detail := httptest.NewRecorder()
	r := httptest.NewRequest(http.MethodGet, "/", nil)
	r.SetPathValue("phone", phone)
	h.adminUserDetail(detail, r)
	if detail.Code != 200 || !strings.Contains(detail.Body.String(), "manual grant") || !strings.Contains(detail.Body.String(), "legacy") {
		t.Fatalf("detail: %d %s", detail.Code, detail.Body.String())
	}
}

func TestAdminMediaReferencesUseCurrentOrigin(t *testing.T) {
	h := &Handler{cfg: config.Config{PublicAPIURL: "https://api.example.test"}}
	id := "0123456789abcdef0123456789abcdef"
	filename := "sample.png"
	rows := []map[string]any{{"icon": "https://old.example/products/teb-soozani/media/serve/" + id, "imageUrls": `["https://old.example/products/teb-soozani/upload/` + filename + `"]`, "title": "https://old.example/unchanged"}}
	h.normalizeAdminMedia(rows)
	if rows[0]["icon"] != "https://api.example.test/v1/media/"+id {
		t.Fatalf("icon: %v", rows[0]["icon"])
	}
	if !strings.Contains(rows[0]["imageUrls"].(string), "/v1/media/"+medialib.LegacyUploadID(filename)) {
		t.Fatalf("images: %v", rows[0]["imageUrls"])
	}
	if rows[0]["title"] != "https://old.example/unchanged" {
		t.Fatal("non-media field changed")
	}
}

func TestAdminUsersIncludeLegacyRecords(t *testing.T) {
	db, err := database.Open(context.Background(), t.TempDir())
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	for _, statement := range []string{
		`CREATE TABLE Login(phone TEXT)`,
		`CREATE TABLE ZarinpalPurchaces(mobile TEXT,sku TEXT,price TEXT,purchaseState TEXT,purchaseTime TEXT)`,
		`CREATE TABLE Users(phone TEXT,createdAt TEXT)`,
		`INSERT INTO Login VALUES('09000000001'),('9000000002'),('invalid')`,
		`INSERT INTO ZarinpalPurchaces VALUES('989000000001','plan','100','OK','2025-01-01 00:00:00'),('+989000000001','plan','100','OK','2025-02-01 00:00:00')`,
		`INSERT INTO Users VALUES('9000000003','2024-01-01 00:00:00')`,
	} {
		if _, err = db.Exec(statement); err != nil {
			t.Fatal(err)
		}
	}
	h := &Handler{db: db}
	query, _, err := h.adminUserQuery(context.Background())
	if err != nil {
		t.Fatal(err)
	}
	var count int
	if err = db.QueryRow(query + `SELECT COUNT(*) FROM adminUserList`).Scan(&count); err != nil {
		t.Fatal(err)
	}
	list := httptest.NewRecorder()
	h.adminUsers(list, httptest.NewRequest(http.MethodGet, "/", nil))
	var response struct {
		Total int         `json:"total"`
		Users []adminUser `json:"users"`
	}
	if list.Code != 200 || json.Unmarshal(list.Body.Bytes(), &response) != nil || response.Total != 3 {
		t.Fatalf("legacy list: %d %s", list.Code, list.Body.String())
	}
	detail := httptest.NewRecorder()
	r := httptest.NewRequest(http.MethodGet, "/", nil)
	r.SetPathValue("phone", "9000000001")
	h.adminUserDetail(detail, r)
	var result struct {
		User     adminUser        `json:"user"`
		Payments []map[string]any `json:"legacy_payments"`
	}
	if detail.Code != 200 || json.Unmarshal(detail.Body.Bytes(), &result) != nil || result.User.Source != "legacy_payment" || len(result.Payments) != 2 {
		t.Fatalf("legacy detail: %d %s", detail.Code, detail.Body.String())
	}
}
