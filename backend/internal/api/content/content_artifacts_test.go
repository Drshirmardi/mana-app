package content

import (
	"bytes"
	"compress/gzip"
	"context"
	"crypto/sha256"
	"encoding/hex"
	"encoding/json"
	"net/http"
	"net/http/httptest"
	"os"
	"path/filepath"
	"testing"
	"time"

	"mana-app/backend/internal/config"
	"mana-app/backend/internal/database"

	"mana-app/backend/internal/api/shared"
)

func TestEnsureContentArtifactsWritesAtomicCurrentFiles(t *testing.T) {
	ctx := context.Background()
	dataDir := t.TempDir()
	db, err := database.Open(ctx, dataDir)
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	plain := []byte(`{"methods":[]}`)
	var compressed bytes.Buffer
	writer := gzip.NewWriter(&compressed)
	if _, err = writer.Write(plain); err != nil {
		t.Fatal(err)
	}
	if err = writer.Close(); err != nil {
		t.Fatal(err)
	}
	if _, err = db.ExecContext(ctx, `INSERT INTO ManaContent(singleton,version,contentJson,contentGzip,publishedAt) VALUES(1,'text-version',?,?,?)`, plain, compressed.Bytes(), time.Now().UTC().Format("2006-01-02 15:04:05")); err != nil {
		t.Fatal(err)
	}
	if err = EnsureContentArtifacts(ctx, db, dataDir); err != nil {
		t.Fatal(err)
	}
	if err = EnsureContentArtifacts(ctx, db, dataDir); err != nil {
		t.Fatalf("second atomic replacement failed: %v", err)
	}
	contentPath := filepath.Join(dataDir, "content", "content.json.gz")
	gotCompressed, err := os.ReadFile(contentPath)
	if err != nil || !bytes.Equal(gotCompressed, compressed.Bytes()) {
		t.Fatalf("content artifact mismatch: err=%v", err)
	}
	manifestBytes, err := os.ReadFile(filepath.Join(dataDir, "content", "manifest.json"))
	if err != nil {
		t.Fatal(err)
	}
	var manifest contentManifest
	if err = json.Unmarshal(manifestBytes, &manifest); err != nil {
		t.Fatal(err)
	}
	hash := sha256.Sum256(compressed.Bytes())
	if manifest.Content.Version != "text-version" || manifest.Content.URL != "/v1/content/download?version=text-version" || manifest.Content.Size != int64(len(compressed.Bytes())) || manifest.Content.SHA256 != hex.EncodeToString(hash[:]) {
		t.Fatalf("unexpected content manifest: %#v", manifest.Content)
	}
	if len(manifest.Version) != 64 {
		t.Fatalf("manifest version is not a SHA-256 hash: %q", manifest.Version)
	}
	var storedManifestVersion string
	if err = db.QueryRowContext(ctx, `SELECT manifestVersion FROM ManaContent WHERE singleton=1`).Scan(&storedManifestVersion); err != nil {
		t.Fatal(err)
	}
	if storedManifestVersion != manifest.Version {
		t.Fatalf("stored manifest version %q differs from artifact %q", storedManifestVersion, manifest.Version)
	}
}

func TestManifestVersionChangesWhenOnlyAnImageChanges(t *testing.T) {
	ctx := context.Background()
	db, err := database.Open(ctx, t.TempDir())
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	id := "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
	if _, err = db.ExecContext(ctx, `INSERT INTO MediaAssets(id,fileName,mimeType,sha256,size,createdAt) VALUES(?,?,'image/jpeg','first-hash',10,'2026-01-01 00:00:00')`, id, id+".jpg"); err != nil {
		t.Fatal(err)
	}
	content := []byte(`{"methods":[{"icon":"https://api.mana-app.ir/v1/media/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"}]}`)
	compressed := []byte("compressed-content")
	first, _, err := buildContentManifest(ctx, db, "same-text-version", content, compressed)
	if err != nil {
		t.Fatal(err)
	}
	if _, err = db.ExecContext(ctx, `UPDATE MediaAssets SET sha256='second-hash' WHERE id=?`, id); err != nil {
		t.Fatal(err)
	}
	second, _, err := buildContentManifest(ctx, db, "same-text-version", content, compressed)
	if err != nil {
		t.Fatal(err)
	}
	if first.Version == second.Version || first.Content.SHA256 != second.Content.SHA256 {
		t.Fatalf("image-only change should advance the manifest but retain text hash: first=%#v second=%#v", first, second)
	}
}

func TestPublicationRejectsSameSizeCorruptMedia(t *testing.T) {
	dir := t.TempDir()
	if err := os.Mkdir(filepath.Join(dir, "media"), 0700); err != nil {
		t.Fatal(err)
	}
	data := []byte("valid image")
	hash := sha256.Sum256(data)
	image := manifestImage{ID: "test", fileName: "test.jpg", Size: int64(len(data)), SHA256: hex.EncodeToString(hash[:])}
	path := filepath.Join(dir, "media", image.fileName)
	if err := os.WriteFile(path, data, 0600); err != nil {
		t.Fatal(err)
	}
	if err := validateManifestMedia(dir, []manifestImage{image}); err != nil {
		t.Fatal(err)
	}
	if err := os.WriteFile(path, []byte("other image"), 0600); err != nil {
		t.Fatal(err)
	}
	if err := validateManifestMedia(dir, []manifestImage{image}); err == nil {
		t.Fatal("expected same-size corruption to be rejected")
	}
}

func TestVersionedContentDownloadPinsTheSnapshot(t *testing.T) {
	ctx := context.Background()
	dataDir := t.TempDir()
	db, err := database.Open(ctx, dataDir)
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	plain := []byte(`{"methods":[{"id":1,"isPremium":0}]}`)
	var compressed bytes.Buffer
	writer := gzip.NewWriter(&compressed)
	_, _ = writer.Write(plain)
	if err = writer.Close(); err != nil {
		t.Fatal(err)
	}
	now := time.Now().UTC()
	token := "versioned-content-test-token"
	for _, query := range []struct {
		sql  string
		args []any
	}{
		{`INSERT INTO ApiTokens(tokenHash,phone,createdAt,expiresAt) VALUES(?,?,?,?)`, []any{shared.TokenHash(token), "09120000000", now.Add(-time.Hour).Format("2006-01-02 15:04:05"), now.Add(time.Hour).Format("2006-01-02 15:04:05")}},
		{`INSERT INTO AppEntitlements(phone,startsAt,expiresAt,updatedAt) VALUES(?,?,?,?)`, []any{"09120000000", now.Add(-time.Hour).Format("2006-01-02 15:04:05"), now.Add(time.Hour).Format("2006-01-02 15:04:05"), now.Format("2006-01-02 15:04:05")}},
		{`INSERT INTO ManaContent(singleton,version,contentJson,contentGzip,publishedAt) VALUES(1,'current-version',?,?,?)`, []any{plain, compressed.Bytes(), now.Format("2006-01-02 15:04:05")}},
	} {
		if _, err = db.ExecContext(ctx, query.sql, query.args...); err != nil {
			t.Fatal(err)
		}
	}
	handler := NewHTTP(db, config.Config{DataDir: dataDir})
	request := httptest.NewRequest(http.MethodGet, "/v1/content/download?version=old-version", nil)
	request.Header.Set("Authorization", "Bearer "+token)
	response := httptest.NewRecorder()
	handler.ServeHTTP(response, request)
	if response.Code != http.StatusConflict {
		t.Fatalf("stale snapshot status = %d, want 409", response.Code)
	}
	request = httptest.NewRequest(http.MethodGet, "/v1/content/download?version=current-version", nil)
	request.Header.Set("Authorization", "Bearer "+token)
	response = httptest.NewRecorder()
	handler.ServeHTTP(response, request)
	if response.Code != http.StatusOK || response.Header().Get("Content-Type") != "application/gzip" || !bytes.Equal(response.Body.Bytes(), compressed.Bytes()) {
		t.Fatalf("pinned snapshot response: status=%d type=%q body length=%d", response.Code, response.Header().Get("Content-Type"), response.Body.Len())
	}
}
