package content

import (
	"context"
	"encoding/base64"
	"net/http"
	"net/http/httptest"
	"net/url"
	"strings"
	"testing"
	"time"

	"mana-app/backend/internal/config"
	"mana-app/backend/internal/database"

	"mana-app/backend/internal/api/shared"
)

func TestLegacyCategoriesAndPainsRespectEntitlement(t *testing.T) {
	ctx := context.Background()
	db, err := database.Open(ctx, t.TempDir())
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	now := time.Now().UTC()
	stamp := now.Format("2006-01-02 15:04:05")
	expires := now.Add(time.Hour).Format("2006-01-02 15:04:05")
	for _, entry := range []struct{ token, phone string }{{"free", "09120000000"}, {"paid", "09120000001"}} {
		if _, err := db.ExecContext(ctx, `INSERT INTO ApiTokens(tokenHash,phone,createdAt,expiresAt) VALUES(?,?,?,?)`, shared.TokenHash(entry.token), entry.phone, stamp, expires); err != nil {
			t.Fatal(err)
		}
	}
	if _, err := db.ExecContext(ctx, `INSERT INTO AppEntitlements(phone,startsAt,expiresAt,updatedAt) VALUES(?,?,?,?)`, "09120000001", stamp, expires, stamp); err != nil {
		t.Fatal(err)
	}
	body := []byte(`{"methods":[{"id":"1","tangCats":[{"id":"2","isPremium":"0","tangPains":[{"id":"3","isPremium":"1","description":"secret"}]},{"id":"4","isPremium":"1","tangPains":[{"id":"5","description":"inherited-secret"}]}]}]}`)
	if _, err := db.ExecContext(ctx, `INSERT INTO ManaContent(singleton,version,contentJson,publishedAt) VALUES(1,'v1',?,?)`, body, stamp); err != nil {
		t.Fatal(err)
	}
	server := NewHTTP(db, config.Config{})
	request := func(token, path, cat string) string {
		t.Helper()
		form := url.Values{}
		if cat != "" {
			form.Set("data", base64.StdEncoding.EncodeToString([]byte(`{"catId":"`+cat+`"}`)))
		}
		req := httptest.NewRequest(http.MethodPost, path, strings.NewReader(form.Encode()))
		req.Header.Set("Content-Type", "application/x-www-form-urlencoded")
		req.Header.Set("Authorization", "Bearer "+token)
		rec := httptest.NewRecorder()
		server.ServeHTTP(rec, req)
		if rec.Code != http.StatusOK {
			t.Fatalf("status %d: %s", rec.Code, rec.Body.String())
		}
		return rec.Body.String()
	}
	cats := request("free", "/products/teb-soozani/category/showAll", "")
	if !strings.Contains(cats, `"id":"2"`) || strings.Contains(cats, "tangPains") {
		t.Fatalf("unexpected categories: %s", cats)
	}
	for _, tc := range []struct{ cat, secret string }{{"2", "secret"}, {"4", "inherited-secret"}} {
		path := "/products/teb-soozani/pain/showPainsOfCategory"
		free := request("free", path, tc.cat)
		paid := request("paid", path, tc.cat)
		if strings.Contains(free, tc.secret) || !strings.Contains(free, `"isPremium":1`) || !strings.Contains(paid, tc.secret) {
			t.Fatalf("category %s free=%s paid=%s", tc.cat, free, paid)
		}
	}
}
