package content

import (
	"context"
	"encoding/json"
	"fmt"
	"net/http"
	"net/http/httptest"
	"net/url"
	"os"
	"path/filepath"
	"strings"
	"testing"

	"mana-app/backend/internal/config"
	"mana-app/backend/internal/database"

	"mana-app/backend/internal/api/shared"
)

func TestLegacyImageCapabilityChecksSessionAndEntitlement(t *testing.T) {
	dir := t.TempDir()
	db, err := database.Open(context.Background(), dir)
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	exec := func(query string, args ...any) {
		t.Helper()
		if _, err := db.Exec(query, args...); err != nil {
			t.Fatal(err)
		}
	}
	id := strings.Repeat("a", 32)
	exec(`INSERT INTO ApiTokens(tokenHash,phone,createdAt,expiresAt) VALUES(?,?,datetime('now'),datetime('now','+1 day'))`, shared.TokenHash("paid-token"), "9120000000")
	exec(`INSERT INTO AppEntitlements VALUES(?,datetime('now','-1 day'),datetime('now','+1 day'),datetime('now'))`, "9120000000")
	exec(`INSERT INTO MediaAssets(id,fileName,mimeType,sha256,size,createdAt) VALUES(?,?,'image/png','',4,datetime('now'))`, id, id+".png")
	if err := os.MkdirAll(filepath.Join(dir, "media"), 0700); err != nil {
		t.Fatal(err)
	}
	if err := os.WriteFile(filepath.Join(dir, "media", id+".png"), []byte("test"), 0600); err != nil {
		t.Fatal(err)
	}
	body := fmt.Sprintf(`{"methods":[{"id":"1","icon":"https://api.mana-app.ir/v1/media/%s"}]}`, id)
	exec(`INSERT INTO ManaContent(singleton,version,contentJson,publishedAt) VALUES(1,'v1',?,datetime('now'))`, body)
	handler := NewHTTP(db, config.Config{DataDir: dir, PublicAPIURL: "https://api.mana-app.ir", OTPKey: strings.Repeat("a", 64)})
	call := func(path, token string) *httptest.ResponseRecorder {
		r := httptest.NewRequest(http.MethodGet, path, nil)
		if token != "" {
			r.Header.Set("Authorization", "Bearer "+token)
		}
		w := httptest.NewRecorder()
		handler.ServeHTTP(w, r)
		return w
	}
	catalog := call("/products/teb-soozani/data/showAll", "paid-token")
	var content struct {
		Methods []struct {
			Icon string `json:"icon"`
		} `json:"methods"`
	}
	if err := json.Unmarshal(catalog.Body.Bytes(), &content); err != nil {
		t.Fatal(err)
	}
	if catalog.Code != 200 || len(content.Methods) != 1 || !strings.Contains(content.Methods[0].Icon, "?cap=") {
		t.Fatalf("missing signed legacy image: %d %s", catalog.Code, catalog.Body.String())
	}
	u, err := url.Parse(content.Methods[0].Icon)
	if err != nil {
		t.Fatal(err)
	}
	if w := call(u.RequestURI(), ""); w.Code != 200 || w.Body.String() != "test" {
		t.Fatalf("signed image: %d %s", w.Code, w.Body.String())
	}
	if w := call(u.Path, ""); w.Code != 401 {
		t.Fatalf("unsigned image: %d", w.Code)
	}
	if w := call(u.RequestURI()+"0", ""); w.Code != 401 {
		t.Fatalf("tampered image: %d", w.Code)
	}
	if w := call("/v1/media/"+id+"?"+u.RawQuery, ""); w.Code != 401 {
		t.Fatalf("capability accepted on new API: %d", w.Code)
	}
	server := &Handler{db: db, cfg: config.Config{OTPKey: strings.Repeat("a", 64)}}
	expired := "1." + shared.TokenHash("paid-token") + "." + server.legacyMediaSignature(id, "1", shared.TokenHash("paid-token"))
	if w := call(u.Path+"?cap="+expired, ""); w.Code != 401 {
		t.Fatalf("expired capability: %d", w.Code)
	}
	exec(`INSERT INTO ApiTokens(tokenHash,phone,createdAt,expiresAt) VALUES(?,?,datetime('now'),datetime('now','+1 day'))`, shared.TokenHash("free-token"), "9120000001")
	exec(`INSERT INTO ManaPublicIcons(mediaId) VALUES(?)`, id)
	free := call("/products/teb-soozani/data/showAll", "free-token")
	var freeContent struct {
		Methods []struct {
			Icon string `json:"icon"`
		} `json:"methods"`
	}
	if err := json.Unmarshal(free.Body.Bytes(), &freeContent); err != nil || len(freeContent.Methods) != 1 {
		t.Fatal("invalid free catalog", err)
	}
	icon, err := url.Parse(freeContent.Methods[0].Icon)
	if err != nil || icon.RawQuery == "" {
		t.Fatal("missing public icon capability", err)
	}
	if w := call(icon.RequestURI(), ""); w.Code != 200 {
		t.Fatalf("public icon: %d", w.Code)
	}
	exec(`DELETE FROM ManaPublicIcons`)
	exec(`UPDATE AppEntitlements SET expiresAt=datetime('now','-1 second')`)
	if w := call(u.RequestURI(), ""); w.Code != 403 {
		t.Fatalf("expired entitlement: %d", w.Code)
	}
	exec(`UPDATE ApiTokens SET revokedAt=datetime('now')`)
	if w := call(u.RequestURI(), ""); w.Code != 401 {
		t.Fatalf("revoked session: %d", w.Code)
	}
}
