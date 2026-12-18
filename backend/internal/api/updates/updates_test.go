package updates

import (
	"encoding/json"
	"net/http/httptest"
	"os"
	"path/filepath"
	"strings"
	"testing"

	"mana-app/backend/internal/config"
)

func TestAndroidUpdateReportsVersionOnlyWhenAPKExists(t *testing.T) {
	for _, key := range []string{"MANA_ANDROID_APK_FILE", "MANA_ANDROID_UPDATE_MODE", "MANA_ANDROID_VERSION_CODE", "MANA_ANDROID_VERSION_NAME", "MANA_ANDROID_UPDATE_MSG_FA", "MANA_ANDROID_UPDATE_MSG_EN"} {
		t.Setenv(key, "")
	}
	dataDir := t.TempDir()
	server := &Handler{cfg: config.Config{DataDir: dataDir, PublicAPIURL: "https://api.mana-app.ir"}}
	request := httptest.NewRequest("GET", "/products/teb-soozani/forceUpdateAndroid.php", nil)
	response := httptest.NewRecorder()
	server.androidUpdate(response, request)
	var result map[string]any
	if err := json.Unmarshal(response.Body.Bytes(), &result); err != nil {
		t.Fatal(err)
	}
	if result["lastVC"] != float64(8) || result["versionName"] != "1.7-independent" {
		t.Fatalf("without an APK, update response = %#v", result)
	}
	if err := os.MkdirAll(filepath.Join(dataDir, "releases"), 0700); err != nil {
		t.Fatal(err)
	}
	if err := os.WriteFile(filepath.Join(dataDir, "releases", "mana-app-1.8.apk"), make([]byte, 2048), 0600); err != nil {
		t.Fatal(err)
	}
	response = httptest.NewRecorder()
	server.androidUpdate(response, request)
	if err := json.Unmarshal(response.Body.Bytes(), &result); err != nil {
		t.Fatal(err)
	}
	if result["lastVC"] != float64(9) || result["versionName"] != "1.8" {
		t.Fatalf("with an APK, update response = %#v", result)
	}
}

func TestAndroidReleaseFilenameIsRestrictedAndUsedForDownload(t *testing.T) {
	dir := t.TempDir()
	t.Setenv("MANA_ANDROID_APK_FILE", "mana-app-1.9.apk")
	t.Setenv("MANA_ANDROID_VERSION_CODE", "10")
	t.Setenv("MANA_ANDROID_VERSION_NAME", "1.9")
	if err := os.Mkdir(filepath.Join(dir, "releases"), 0700); err != nil {
		t.Fatal(err)
	}
	if err := os.WriteFile(filepath.Join(dir, "releases", "mana-app-1.9.apk"), make([]byte, 2048), 0600); err != nil {
		t.Fatal(err)
	}
	server := &Handler{cfg: config.Config{DataDir: dir}}
	update := httptest.NewRecorder()
	server.androidUpdate(update, httptest.NewRequest("GET", "/products/teb-soozani/forceUpdateAndroid.php", nil))
	var result map[string]any
	if err := json.Unmarshal(update.Body.Bytes(), &result); err != nil || result["lastVC"] != float64(10) {
		t.Fatalf("update response = %s, error = %v", update.Body.String(), err)
	}
	download := httptest.NewRecorder()
	server.androidDownload(download, httptest.NewRequest("GET", "/products/teb-soozani/download.php?download=1", nil))
	if download.Code != 200 || download.Header().Get("Content-Disposition") != `attachment; filename="mana-app-1.9.apk"` {
		t.Fatalf("download status=%d disposition=%q", download.Code, download.Header().Get("Content-Disposition"))
	}
	t.Setenv("MANA_ANDROID_APK_FILE", "../mana-app-1.9.apk")
	if androidAPKName() != "" {
		t.Fatal("path traversal must be rejected")
	}
}

func TestAndroidDownloadShowsUnavailablePageAndRejectsMissingAPKDownload(t *testing.T) {
	server := &Handler{cfg: config.Config{DataDir: t.TempDir()}}
	response := httptest.NewRecorder()
	server.androidDownload(response, httptest.NewRequest("GET", "/products/teb-soozani/download.php", nil))
	if response.Code != 200 || !strings.Contains(response.Body.String(), "هنوز برای دریافت") {
		t.Fatalf("missing release page returned HTTP %d: %s", response.Code, response.Body.String())
	}
	response = httptest.NewRecorder()
	server.androidDownload(response, httptest.NewRequest("GET", "/products/teb-soozani/download.php?download=1", nil))
	if response.Code != 404 {
		t.Fatalf("missing APK download returned HTTP %d, want 404", response.Code)
	}
}
