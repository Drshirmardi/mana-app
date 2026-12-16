package httpapi

import (
	"context"
	"net/http"
	"net/http/httptest"
	"strings"
	"testing"

	"mana-app/backend/internal/config"
	"mana-app/backend/internal/database"
)

func TestExplicitPublicationStripsLegacyPurchaseFields(t *testing.T) {
	dir := t.TempDir()
	db, err := database.Open(context.Background(), dir)
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	s := &Server{db: db, cfg: config.Config{DataDir: dir, PublicAPIURL: "https://api.mana-app.ir"}}
	req := httptest.NewRequest(http.MethodPost, "/v1/admin/content/publish", strings.NewReader(
		`{"content":{"methods":[{"id":"1","nameFa":"تانگ","sku":"old","tangCats":[{"id":"2","price":"500","tangPains":[{"id":"3","sku":"private"}]}]}]}}`))
	rec := httptest.NewRecorder()
	s.publishContent(rec, req)
	if rec.Code != http.StatusOK {
		t.Fatalf("publish: %d %s", rec.Code, rec.Body.String())
	}
	var content string
	if err = db.QueryRow(`SELECT contentJson FROM ManaContent WHERE singleton=1`).Scan(&content); err != nil {
		t.Fatal(err)
	}
	if strings.Contains(content, `"sku"`) || strings.Contains(content, `"price"`) || !strings.Contains(content, "تانگ") {
		t.Fatalf("unexpected published content: %s", content)
	}
}
