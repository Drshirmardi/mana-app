package content

import (
	"context"
	"net/http"
	"net/http/httptest"
	"strings"
	"testing"
	"time"

	"mana-app/backend/internal/config"
	"mana-app/backend/internal/database"

	"mana-app/backend/internal/api/shared"
)

func TestLegacyContentETagChangesWithEntitlement(t *testing.T) {
	ctx := context.Background()
	db, err := database.Open(ctx, t.TempDir())
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	now := time.Now().UTC()
	stamp := now.Format("2006-01-02 15:04:05")
	expiry := now.Add(time.Hour).Format("2006-01-02 15:04:05")
	for _, entry := range []struct{ token, phone string }{{"free", "09120000000"}, {"paid", "09120000001"}} {
		if _, err = db.ExecContext(ctx, `INSERT INTO ApiTokens(tokenHash,phone,createdAt,expiresAt) VALUES(?,?,?,?)`, shared.TokenHash(entry.token), entry.phone, stamp, expiry); err != nil {
			t.Fatal(err)
		}
	}
	if _, err = db.ExecContext(ctx, `INSERT INTO AppEntitlements(phone,startsAt,expiresAt,updatedAt) VALUES(?,?,?,?)`, "09120000001", stamp, expiry, stamp); err != nil {
		t.Fatal(err)
	}
	if _, err = db.ExecContext(ctx, `INSERT INTO ManaContent(singleton,version,contentJson,publishedAt) VALUES(1,'v1',?,?)`, []byte(`{"methods":[{"id":"1","isPremium":"1","description":"secret"}]}`), stamp); err != nil {
		t.Fatal(err)
	}
	server := NewHTTP(db, config.Config{})
	request := func(token, etag string) *httptest.ResponseRecorder {
		req := httptest.NewRequest(http.MethodGet, "/products/teb-soozani/data/showAll", nil)
		req.Header.Set("Authorization", "Bearer "+token)
		req.Header.Set("If-None-Match", etag)
		rec := httptest.NewRecorder()
		server.ServeHTTP(rec, req)
		return rec
	}
	paid := request("paid", "")
	if paid.Code != 200 || !strings.Contains(paid.Body.String(), "secret") {
		t.Fatalf("paid response: %d %s", paid.Code, paid.Body.String())
	}
	etag := paid.Header().Get("ETag")
	if etag == "" || request("paid", etag).Code != 304 {
		t.Fatal("unchanged paid response should validate")
	}
	free := request("free", etag)
	if free.Code != 200 || strings.Contains(free.Body.String(), "secret") || free.Header().Get("ETag") == etag {
		t.Fatalf("free response: %d %s", free.Code, free.Body.String())
	}
}
