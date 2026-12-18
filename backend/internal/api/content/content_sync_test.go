package content

import (
	"context"
	"crypto/sha256"
	"encoding/base64"
	"encoding/hex"
	"encoding/json"
	"net/http"
	"net/http/httptest"
	"os"
	"path/filepath"
	"strings"
	"testing"
	"time"

	"mana-app/backend/internal/config"
	"mana-app/backend/internal/database"
	medialib "mana-app/backend/internal/media"

	"mana-app/backend/internal/api/shared"
)

func TestManifestIncludesChangedReferencedImagesOnly(t *testing.T) {
	db, err := database.Open(context.Background(), filepath.Join(t.TempDir(), "data"))
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	ctx := context.Background()
	token := "manifest-test-token"
	phone := "09120000000"
	now := time.Now().UTC()
	_, err = db.ExecContext(ctx, `INSERT INTO ApiTokens(tokenHash,phone,createdAt,expiresAt) VALUES(?,?,?,?)`,
		shared.TokenHash(token), phone, now.Add(-time.Hour).Format("2006-01-02 15:04:05"), now.Add(time.Hour).Format("2006-01-02 15:04:05"))
	if err != nil {
		t.Fatal(err)
	}
	_, err = db.ExecContext(ctx, `INSERT INTO AppEntitlements(phone,startsAt,expiresAt,updatedAt) VALUES(?,?,?,?)`,
		phone, now.Add(-time.Hour).Format("2006-01-02 15:04:05"), now.Add(time.Hour).Format("2006-01-02 15:04:05"), now.Format("2006-01-02 15:04:05"))
	if err != nil {
		t.Fatal(err)
	}
	first := "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
	second := "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
	orphan := "cccccccccccccccccccccccccccccccc"
	published := map[string]any{"methods": []any{map[string]any{"icon": "https://api.mana-app.ir/v1/media/" + first, "tangCats": []any{map[string]any{"tangPains": []any{map[string]any{"imagesUrl": []string{"https://api.mana-app.ir/v1/media/" + second}}}}}}}}
	content, err := json.Marshal(published)
	if err != nil {
		t.Fatal(err)
	}
	_, err = db.ExecContext(ctx, `INSERT INTO ManaContent(singleton,version,contentJson,publishedAt) VALUES(1,'version-1',?,?)`, content, now.Format("2006-01-02 15:04:05"))
	if err != nil {
		t.Fatal(err)
	}
	for _, asset := range []struct{ id, hash string }{{first, "hash-a"}, {second, "hash-b"}, {orphan, "hash-c"}} {
		_, err = db.ExecContext(ctx, `INSERT INTO MediaAssets(id,fileName,mimeType,sha256,size,createdAt) VALUES(?,?,'image/jpeg',?,100,?)`,
			asset.id, asset.id+".jpg", asset.hash, now.Format("2006-01-02 15:04:05"))
		if err != nil {
			t.Fatal(err)
		}
	}
	_, manifestJSON, err := buildContentManifest(ctx, db, "version-1", content, []byte("compressed"))
	if err != nil {
		t.Fatal(err)
	}
	if _, err = db.ExecContext(ctx, `UPDATE ManaContent SET manifestJson=? WHERE singleton=1`, manifestJSON); err != nil {
		t.Fatal(err)
	}
	// Unpublished asset metadata must not change the active manifest.
	if _, err = db.ExecContext(ctx, `UPDATE MediaAssets SET sha256='unpublished' WHERE id=?`, second); err != nil {
		t.Fatal(err)
	}
	knownJSON, _ := json.Marshal(map[string]string{first: "hash-a", second: "old-hash", orphan: "hash-c"})
	known := base64.RawURLEncoding.EncodeToString(knownJSON)
	request := httptest.NewRequest(http.MethodGet, "/v1/content/manifest?known="+known, nil)
	request.Header.Set("Authorization", "Bearer "+token)
	response := httptest.NewRecorder()
	NewHTTP(db, config.Config{}).ServeHTTP(response, request)
	if response.Code != http.StatusOK {
		t.Fatalf("manifest returned HTTP %d: %s", response.Code, response.Body.String())
	}
	var result struct {
		Images []struct {
			ID     string `json:"id"`
			SHA256 string `json:"sha256"`
		} `json:"images"`
		Removed []string `json:"removed"`
	}
	if err = json.Unmarshal(response.Body.Bytes(), &result); err != nil {
		t.Fatal(err)
	}
	if len(result.Images) != 1 || result.Images[0].ID != second || result.Images[0].SHA256 != "hash-b" {
		t.Fatalf("changed images = %#v, want only %s", result.Images, second)
	}
	if len(result.Removed) != 1 || result.Removed[0] != orphan {
		t.Fatalf("removed images = %#v, want only unused %s", result.Removed, orphan)
	}
}

func TestLegacyUploadRouteServesMigratedImage(t *testing.T) {
	dataDir := t.TempDir()
	db, err := database.Open(context.Background(), dataDir)
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	filename := "ST36.jpg"
	id := medialib.LegacyUploadID(filename)
	name := id + ".jpg"
	image := []byte("legacy image bytes")
	if err = os.MkdirAll(filepath.Join(dataDir, "media"), 0700); err != nil {
		t.Fatal(err)
	}
	if err = os.WriteFile(filepath.Join(dataDir, "media", name), image, 0600); err != nil {
		t.Fatal(err)
	}
	hash := sha256.Sum256(image)
	if _, err = db.Exec(`INSERT INTO MediaAssets(id,fileName,mimeType,sha256,size,createdAt,legacyFileName) VALUES(?,?, 'image/jpeg',?,?,?,?)`, id, name, hex.EncodeToString(hash[:]), len(image), time.Now().UTC().Format("2006-01-02 15:04:05"), filename); err != nil {
		t.Fatal(err)
	}
	request := httptest.NewRequest(http.MethodGet, "/products/teb-soozani/upload/"+filename, nil)
	response := httptest.NewRecorder()
	NewHTTP(db, config.Config{DataDir: dataDir}).ServeHTTP(response, request)
	if response.Code != http.StatusOK || !strings.EqualFold(response.Header().Get("Content-Type"), "image/jpeg") || response.Body.String() != string(image) {
		t.Fatalf("legacy media response: status=%d type=%q body=%q", response.Code, response.Header().Get("Content-Type"), response.Body.String())
	}
	request = httptest.NewRequest(http.MethodGet, "/products/teb-soozani/upload/"+filename, nil)
	request.Header.Set("Range", "bytes=0-5")
	request.Header.Set("If-Range", `"`+hex.EncodeToString(hash[:])+`"`)
	response = httptest.NewRecorder()
	NewHTTP(db, config.Config{DataDir: dataDir}).ServeHTTP(response, request)
	if response.Code != http.StatusPartialContent || response.Body.String() != string(image[:6]) {
		t.Fatalf("validated range response: status=%d body=%q", response.Code, response.Body.String())
	}
	request.Header.Set("If-Range", `"stale-hash"`)
	response = httptest.NewRecorder()
	NewHTTP(db, config.Config{DataDir: dataDir}).ServeHTTP(response, request)
	if response.Code != http.StatusOK || response.Body.String() != string(image) {
		t.Fatalf("stale If-Range response: status=%d body=%q", response.Code, response.Body.String())
	}
}

func TestLegacyContentUsesPublicMigratedImageURL(t *testing.T) {
	dataDir := t.TempDir()
	db, err := database.Open(context.Background(), dataDir)
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	filename := "تصویر تست.jpg"
	id := medialib.LegacyUploadID(filename)
	if _, err = db.Exec(`INSERT INTO MediaAssets(id,fileName,mimeType,sha256,size,createdAt,legacyFileName) VALUES(?,?, 'image/jpeg','hash',1,?,?)`, id, id+".jpg", time.Now().UTC().Format("2006-01-02 15:04:05"), filename); err != nil {
		t.Fatal(err)
	}
	handler := &Handler{db: db, cfg: config.Config{PublicAPIURL: "https://api.mana-app.ir"}}
	body := []byte(`{"icon":"https://api.mana-app.ir/v1/media/` + id + `"}`)
	got, err := handler.legacyMediaURLs(context.Background(), body)
	if err != nil {
		t.Fatal(err)
	}
	want := "https://api.mana-app.ir/products/teb-soozani/upload/" + "%D8%AA%D8%B5%D9%88%DB%8C%D8%B1%20%D8%AA%D8%B3%D8%AA.jpg"
	if string(got) != `{"icon":"`+want+`"}` {
		t.Fatalf("legacy content URL = %s, want URL containing %s", got, want)
	}
}

func TestLegacyPrivateMediaKeepsAuthenticatedRoute(t *testing.T) {
	dir := t.TempDir()
	db, err := database.Open(context.Background(), dir)
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	id := "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
	handler := &Handler{db: db, cfg: config.Config{DataDir: dir, PublicAPIURL: "https://api.mana-app.ir"}}
	body := []byte(`{"image":"https://api.mana-app.ir/v1/media/` + id + `"}`)
	rewritten, err := handler.legacyMediaURLs(context.Background(), body)
	if err != nil || string(rewritten) != `{"image":"https://api.mana-app.ir/products/teb-soozani/media/serve/`+id+`"}` {
		t.Fatalf("private legacy URL = %s, error = %v", rewritten, err)
	}
	response := httptest.NewRecorder()
	NewHTTP(db, handler.cfg).ServeHTTP(response, httptest.NewRequest(http.MethodGet, "/products/teb-soozani/media/serve/"+id, nil))
	if response.Code != http.StatusUnauthorized {
		t.Fatalf("private media without token returned %d", response.Code)
	}
}

func TestLegacyShowAllReturnsPublicMigratedImageURL(t *testing.T) {
	dataDir := t.TempDir()
	db, err := database.Open(context.Background(), dataDir)
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	now := time.Now().UTC()
	token := "legacy-content-token"
	phone := "09120000000"
	stamp := now.Format("2006-01-02 15:04:05")
	if _, err = db.Exec(`INSERT INTO ApiTokens(tokenHash,phone,createdAt,expiresAt) VALUES(?,?,?,?)`, shared.TokenHash(token), phone, now.Add(-time.Hour).Format("2006-01-02 15:04:05"), now.Add(time.Hour).Format("2006-01-02 15:04:05")); err != nil {
		t.Fatal(err)
	}
	if _, err = db.Exec(`INSERT INTO AppEntitlements(phone,startsAt,expiresAt,updatedAt) VALUES(?,?,?,?)`, phone, now.Add(-time.Hour).Format("2006-01-02 15:04:05"), now.Add(time.Hour).Format("2006-01-02 15:04:05"), stamp); err != nil {
		t.Fatal(err)
	}
	filename := "ST36.jpg"
	id := medialib.LegacyUploadID(filename)
	if _, err = db.Exec(`INSERT INTO MediaAssets(id,fileName,mimeType,sha256,size,createdAt,legacyFileName) VALUES(?,?, 'image/jpeg','hash',1,?,?)`, id, id+".jpg", stamp, filename); err != nil {
		t.Fatal(err)
	}
	content := []byte(`{"methods":[{"id":1,"isPremium":1,"icon":"https://api.mana-app.ir/v1/media/` + id + `"}]}`)
	if _, err = db.Exec(`INSERT INTO ManaContent(singleton,version,contentJson,publishedAt) VALUES(1,'legacy-v1',?,?)`, content, stamp); err != nil {
		t.Fatal(err)
	}
	request := httptest.NewRequest(http.MethodGet, "/products/teb-soozani/data/showAll", nil)
	request.Header.Set("Authorization", "Bearer "+token)
	response := httptest.NewRecorder()
	NewHTTP(db, config.Config{DataDir: dataDir, PublicAPIURL: "https://api.mana-app.ir"}).ServeHTTP(response, request)
	if response.Code != http.StatusOK {
		t.Fatalf("legacy showAll returned HTTP %d: %s", response.Code, response.Body.String())
	}
	want := "https://api.mana-app.ir/products/teb-soozani/upload/ST36.jpg"
	if !strings.Contains(response.Body.String(), want) || !strings.Contains(response.Body.String(), `"isPremium":0`) {
		t.Fatalf("legacy showAll did not preserve the old image URL and unlocked content: %s", response.Body.String())
	}
}

func TestPublicCatalogDoesNotExposePremiumDetails(t *testing.T) {
	ctx := context.Background()
	db, err := database.Open(ctx, t.TempDir())
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	now := time.Now().UTC()
	stamp := now.Format("2006-01-02 15:04:05")
	token := "catalog-test-token"
	if _, err = db.ExecContext(ctx, "INSERT INTO ApiTokens(tokenHash,phone,createdAt,expiresAt) VALUES(?,?,?,?)", shared.TokenHash(token), "09120000000", stamp, now.Add(time.Hour).Format("2006-01-02 15:04:05")); err != nil {
		t.Fatal(err)
	}
	body := []byte(`{"methods":[{"id":1,"nameFa":"method","isPremium":0,"icon":"https://api.mana-app.ir/v1/media/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa","tangCats":[{"description":"private detail"}]}]}`)
	if _, err = db.ExecContext(ctx, "INSERT INTO ManaContent(singleton,version,contentJson,publishedAt) VALUES(1,'v1',?,?)", body, stamp); err != nil {
		t.Fatal(err)
	}
	request := httptest.NewRequest(http.MethodGet, "/v1/content/catalog", nil)
	request.Header.Set("Authorization", "Bearer "+token)
	response := httptest.NewRecorder()
	NewHTTP(db, config.Config{PublicAPIURL: "https://api.mana-app.ir"}).ServeHTTP(response, request)
	if response.Code != http.StatusOK || strings.Contains(response.Body.String(), "private detail") ||
		!strings.Contains(response.Body.String(), "/v1/media/") || !strings.Contains(response.Body.String(), `"isPremium":1`) {
		t.Fatalf("unexpected public catalog: %d %s", response.Code, response.Body.String())
	}
}
