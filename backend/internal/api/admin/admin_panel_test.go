package admin

import (
	"context"
	"net/http"
	"net/http/httptest"
	"path/filepath"
	"strings"
	"testing"

	"mana-app/backend/internal/config"
	"mana-app/backend/internal/database"
)

func TestAdminSessionDoesNotChallengeBrowserWithBasicAuth(t *testing.T) {
	db, err := database.Open(context.Background(), t.TempDir())
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	response := httptest.NewRecorder()
	NewHTTP(db, config.Config{}).ServeHTTP(response, httptest.NewRequest(http.MethodGet, "/v1/admin/session", nil))
	if response.Code != http.StatusUnauthorized || response.Header().Get("WWW-Authenticate") != "" {
		t.Fatalf("session response status=%d challenge=%q", response.Code, response.Header().Get("WWW-Authenticate"))
	}
}

func TestAdminPanelServesEmbeddedPersianFont(t *testing.T) {
	db, err := database.Open(context.Background(), filepath.Join(t.TempDir(), "data"))
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	handler := NewHTTP(db, config.Config{})
	if isContentTable("Treatment") {
		t.Fatal("reusable image-library rows must stay outside the app-content publish cycle")
	}

	page := httptest.NewRecorder()
	handler.ServeHTTP(page, httptest.NewRequest(http.MethodGet, "/admin", nil))
	if page.Code != http.StatusOK || !strings.Contains(page.Body.String(), "IRANSans") || !strings.Contains(page.Body.String(), "workflowNav") || !strings.Contains(page.Body.String(), "imageLibrary") || !strings.Contains(page.Body.String(), "method-grid") || !strings.Contains(page.Body.String(), "renderTreatmentCollection") || !strings.Contains(page.Body.String(), "تصویر برای آیکون انتخاب شد") {
		t.Fatalf("admin page status=%d; expected brand font, method navigation, treatment pickers, and media selection", page.Code)
	}

	font := httptest.NewRecorder()
	handler.ServeHTTP(font, httptest.NewRequest(http.MethodGet, "/admin/assets/IRANSansWeb.woff2", nil))
	if font.Code != http.StatusOK || font.Header().Get("Content-Type") != "font/woff2" || font.Body.Len() < 1000 {
		t.Fatalf("admin font status=%d type=%q size=%d", font.Code, font.Header().Get("Content-Type"), font.Body.Len())
	}

	imageManager := httptest.NewRequest(http.MethodPost, "/v1/admin/records/Treatment", strings.NewReader(`{"title":"راهنمای تست","imageUrls":["https://example.test/a.jpg"]}`))
	imageManager.Header.Set("Content-Type", "application/json")
	imageManager.SetPathValue("table", "Treatment")
	created := httptest.NewRecorder()
	(&Handler{db: db}).adminRecordCreate(created, imageManager)
	if created.Code != http.StatusCreated {
		t.Fatalf("Treatment admin create returned HTTP %d: %s", created.Code, created.Body.String())
	}
	var title, imageURLs string
	if err = db.QueryRow(`SELECT title,imageUrls FROM Treatment`).Scan(&title, &imageURLs); err != nil {
		t.Fatal(err)
	}
	if title != "راهنمای تست" || imageURLs != `["https://example.test/a.jpg"]` {
		t.Fatalf("Treatment row title=%q imageUrls=%q", title, imageURLs)
	}
	listRequest := httptest.NewRequest(http.MethodGet, "/v1/admin/records/Treatment?limit=500", nil)
	listRequest.SetPathValue("table", "Treatment")
	listed := httptest.NewRecorder()
	(&Handler{db: db}).adminRecordList(listed, listRequest)
	if listed.Code != http.StatusOK || !strings.Contains(listed.Body.String(), "راهنمای تست") {
		t.Fatalf("Treatment list returned HTTP %d: %s", listed.Code, listed.Body.String())
	}
}

func TestLegacyAdminBookmarksSelectTheirOriginalWorkflow(t *testing.T) {
	cases := []struct {
		page, workflow, table, anchor string
	}{
		{"methodForm", "methods", "Method", ""},
		{"tangs", "tang", "Category", ""},
		{"tangDetails", "tang", "Category", ""},
		{"psychoTypes", "psychotypes", "Psychotype", ""},
		{"psychotypePains", "psychotypes", "Psychotype", ""},
		{"psychoTypePains", "psychotypes", "Psychotype", ""},
		{"diverjentPainDetails", "diverjents", "DiverjentPains", ""},
		{"shortcutPainDetails", "shortcuts", "ShortcutPains", ""},
		{"DisharmonyPains", "disharmonies", "Disharmony", ""},
		{"imagesManagerForm", "imageLibrary", "Treatment", "mediaManagement"},
		{"settingsForm", "methods", "", "planSettings"},
	}
	for _, test := range cases {
		workflow, table, anchor := legacyAdminDestination(test.page)
		if workflow != test.workflow || table != test.table || anchor != test.anchor {
			t.Errorf("legacy page %q mapped to (%q,%q,%q), want (%q,%q,%q)", test.page, workflow, table, anchor, test.workflow, test.table, test.anchor)
		}
	}

	db, err := database.Open(context.Background(), filepath.Join(t.TempDir(), "data"))
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	handler := NewHTTP(db, config.Config{})
	page := httptest.NewRecorder()
	handler.ServeHTTP(page, httptest.NewRequest(http.MethodGet, "/products/teb-soozani/admin-panel/tangs", nil))
	if page.Code != http.StatusOK || !strings.Contains(page.Body.String(), `window.MANA_INITIAL_STATE={"workflow":"tang","table":"Category"`) {
		t.Fatalf("legacy Tang bookmark did not select its workflow: status=%d", page.Code)
	}
}
