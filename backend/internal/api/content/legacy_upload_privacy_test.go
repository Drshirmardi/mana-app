package content

import (
	"context"
	"encoding/json"
	"net/http"
	"net/http/httptest"
	"net/url"
	"os"
	"path/filepath"
	"strings"
	"testing"

	"mana-app/backend/internal/config"
	"mana-app/backend/internal/database"
	medialib "mana-app/backend/internal/media"

	"mana-app/backend/internal/api/shared"
)

func TestLegacyUploadCannotExposePrivateImageBytes(t *testing.T) {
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
	filename := "original.jpg"
	alias := medialib.LegacyUploadID(filename)
	private := strings.Repeat("a", 32)
	exec(`INSERT INTO MediaAssets(id,fileName,mimeType,sha256,size,createdAt,legacyFileName) VALUES(?,?,'image/jpeg','same-hash',4,datetime('now'),?)`, alias, alias+".jpg", filename)
	exec(`INSERT INTO MediaAssets(id,fileName,mimeType,sha256,size,createdAt) VALUES(?,?,'image/jpeg','same-hash',4,datetime('now'))`, private, private+".jpg")
	exec(`INSERT INTO ApiTokens(tokenHash,phone,createdAt,expiresAt) VALUES(?,?,datetime('now'),datetime('now','+1 day'))`, shared.TokenHash("paid"), "9120000000")
	exec(`INSERT INTO AppEntitlements VALUES(?,datetime('now','-1 day'),datetime('now','+1 day'),datetime('now'))`, "9120000000")
	if err := os.MkdirAll(filepath.Join(dir, "media"), 0700); err != nil {
		t.Fatal(err)
	}
	if err := os.WriteFile(filepath.Join(dir, "media", alias+".jpg"), []byte("test"), 0600); err != nil {
		t.Fatal(err)
	}
	body := `{"methods":[{"icon":"https://api.mana-app.ir/v1/media/` + alias + `"}]}`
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
	if w := call("/products/teb-soozani/upload/"+filename, ""); w.Code != http.StatusForbidden {
		t.Fatalf("private upload exposed: %d", w.Code)
	}
	catalog := call("/products/teb-soozani/data/showAll", "paid")
	var content struct {
		Methods []struct {
			Icon string `json:"icon"`
		} `json:"methods"`
	}
	if err := json.Unmarshal(catalog.Body.Bytes(), &content); err != nil || len(content.Methods) != 1 {
		t.Fatalf("invalid catalog: %d %v", catalog.Code, err)
	}
	u, err := url.Parse(content.Methods[0].Icon)
	if err != nil || !strings.Contains(u.Path, "/media/serve/") || u.Query().Get("cap") == "" {
		t.Fatalf("missing protected URL: %v", err)
	}
	if w := call(u.RequestURI(), ""); w.Code != http.StatusOK || w.Body.String() != "test" {
		t.Fatalf("protected image: %d", w.Code)
	}
}
