package content

import (
	"context"
	"crypto/sha256"
	"encoding/hex"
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

func TestMediaRangeResumesAndIfRangeRejectsStalePartialData(t *testing.T) {
	ctx := context.Background()
	dataDir := t.TempDir()
	db, err := database.Open(ctx, dataDir)
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	const mediaID = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
	const token = "0123456789abcdef0123456789abcdef"
	content := []byte("0123456789abcdef")
	hash := sha256.Sum256(content)
	if err = os.MkdirAll(filepath.Join(dataDir, "media"), 0700); err != nil {
		t.Fatal(err)
	}
	if err = os.WriteFile(filepath.Join(dataDir, "media", "sample.jpg"), content, 0600); err != nil {
		t.Fatal(err)
	}
	now := time.Now().UTC()
	stamp := now.Format("2006-01-02 15:04:05")
	if _, err = db.Exec(`INSERT INTO MediaAssets(id,fileName,mimeType,sha256,size,createdAt) VALUES(?,?,?,?,?,?)`, mediaID, "sample.jpg", "image/jpeg", hex.EncodeToString(hash[:]), len(content), stamp); err != nil {
		t.Fatal(err)
	}
	if _, err = db.Exec(`INSERT INTO ApiTokens(tokenHash,phone,createdAt,expiresAt) VALUES(?,?,?,?)`, shared.TokenHash(token), "9120000000", stamp, now.Add(24*time.Hour).Format("2006-01-02 15:04:05")); err != nil {
		t.Fatal(err)
	}
	if _, err = db.Exec(`INSERT INTO AppEntitlements(phone,startsAt,expiresAt,updatedAt) VALUES(?,?,?,?)`, "9120000000", now.Add(-time.Hour).Format("2006-01-02 15:04:05"), now.Add(24*time.Hour).Format("2006-01-02 15:04:05"), stamp); err != nil {
		t.Fatal(err)
	}
	handler := NewHTTP(db, config.Config{DataDir: dataDir})
	request := func(rangeValue, ifRange string) *httptest.ResponseRecorder {
		t.Helper()
		req := httptest.NewRequest(http.MethodGet, "/v1/media/"+mediaID, nil)
		req.Header.Set("Authorization", "Bearer "+token)
		if rangeValue != "" {
			req.Header.Set("Range", rangeValue)
		}
		if ifRange != "" {
			req.Header.Set("If-Range", ifRange)
		}
		response := httptest.NewRecorder()
		handler.ServeHTTP(response, req)
		return response
	}

	partial := request("bytes=4-7", "")
	if partial.Code != http.StatusPartialContent || partial.Body.String() != "4567" || partial.Header().Get("Content-Range") != "bytes 4-7/16" {
		t.Fatalf("range response status=%d body=%q content-range=%q", partial.Code, partial.Body.String(), partial.Header().Get("Content-Range"))
	}
	resumed := request("bytes=8-11", `"`+hex.EncodeToString(hash[:])+`"`)
	if resumed.Code != http.StatusPartialContent || resumed.Body.String() != "89ab" {
		t.Fatalf("matching If-Range did not resume: status=%d body=%q", resumed.Code, resumed.Body.String())
	}
	stale := request("bytes=8-11", `"stale-hash"`)
	if stale.Code != http.StatusOK || stale.Body.String() != string(content) {
		t.Fatalf("stale If-Range should return the full file: status=%d body=%q", stale.Code, stale.Body.String())
	}
}
