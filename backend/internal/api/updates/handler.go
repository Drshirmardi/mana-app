package updates

import (
	"fmt"
	"net/http"
	"os"
	"path/filepath"
	"regexp"
	"strconv"
	"strings"

	"mana-app/backend/internal/config"
	"mana-app/backend/internal/api/shared"
)

type Handler struct{ cfg config.Config }

func New(cfg config.Config) *Handler { return &Handler{cfg: cfg} }
func (s *Handler) RegisterRoutes(mux *http.ServeMux) {
	mux.HandleFunc("GET /products/teb-soozani/forceUpdateAndroid.php", s.androidUpdate)
	mux.HandleFunc("POST /products/teb-soozani/forceUpdateAndroid.php", s.androidUpdate)
	mux.HandleFunc("GET /products/teb-soozani/forceUpdateIos.php", s.iosUpdate)
	mux.HandleFunc("POST /products/teb-soozani/forceUpdateIos.php", s.iosUpdate)
	mux.HandleFunc("GET /products/teb-soozani/download.php", s.androidDownload)
}

func androidAPKName() string {
	name := os.Getenv("MANA_ANDROID_APK_FILE")
	if name == "" {
		return "mana-app-1.8.apk"
	}
	if !regexp.MustCompile(`^[A-Za-z0-9][A-Za-z0-9._-]*\.apk$`).MatchString(name) {
		return ""
	}
	return name
}

func (s *Handler) androidUpdate(w http.ResponseWriter, r *http.Request) {
	name := androidAPKName()
	path := filepath.Join(s.cfg.DataDir, "releases", name)
	info, err := os.Stat(path)
	available := name != "" && err == nil && info.Mode().IsRegular() && info.Size() > 1024
	mode, versionCode, versionName := "optional", 9, "1.8"
	if raw := os.Getenv("MANA_ANDROID_UPDATE_MODE"); raw == "required" || raw == "retired" {
		mode = raw
	}
	if raw := os.Getenv("MANA_ANDROID_VERSION_CODE"); raw != "" {
		if n, parseErr := strconv.Atoi(raw); parseErr == nil && n >= 8 {
			versionCode = n
		}
	}
	if raw := os.Getenv("MANA_ANDROID_VERSION_NAME"); raw != "" {
		versionName = raw
	}
	if !available {
		if mode != "retired" {
			mode = "optional"
		}
		versionCode = 8
		versionName = "1.7-independent"
	}
	force := mode == "required" || mode == "retired"
	link := strings.TrimRight(s.cfg.PublicAPIURL, "/") + "/products/teb-soozani/download.php"
	shared.WriteJSON(w, 200, map[string]any{"mode": mode, "forceEnable": force, "skipEnable": !force, "msgFa": os.Getenv("MANA_ANDROID_UPDATE_MSG_FA"), "msgEn": os.Getenv("MANA_ANDROID_UPDATE_MSG_EN"), "link": link, "lastVC": versionCode, "versionName": versionName})
}

func (s *Handler) iosUpdate(w http.ResponseWriter, _ *http.Request) {
	shared.WriteJSON(w, 200, map[string]any{"forceEnable": true, "skipEnable": false, "msgFa": "لطفا برنامه خود را بروزرسانی کنید", "msgEn": "Please update your app.", "link": "http://google.com", "lastVC": 1})
}

func (s *Handler) androidDownload(w http.ResponseWriter, r *http.Request) {
	name := androidAPKName()
	path := filepath.Join(s.cfg.DataDir, "releases", name)
	info, err := os.Stat(path)
	available := name != "" && err == nil && info.Mode().IsRegular() && info.Size() > 1024
	if r.URL.Query().Get("download") == "1" {
		if !available {
			http.Error(w, "نسخهٔ جدید هنوز برای دریافت آماده نشده است.", http.StatusNotFound)
			return
		}
		w.Header().Set("Content-Type", "application/vnd.android.package-archive")
		w.Header().Set("Content-Disposition", fmt.Sprintf(`attachment; filename="%s"`, name))
		w.Header().Set("X-Content-Type-Options", "nosniff")
		w.Header().Set("Cache-Control", "no-store")
		http.ServeFile(w, r, path)
		return
	}
	w.Header().Set("Content-Type", "text/html; charset=utf-8")
	w.Header().Set("X-Content-Type-Options", "nosniff")
	w.Header().Set("Cache-Control", "no-store")
	if !available {
		fmt.Fprint(w, `<!doctype html><html lang="fa" dir="rtl"><meta charset="utf-8"><meta name="viewport" content="width=device-width"><title>به‌روزرسانی اپلیکیشن مانا</title><body style="font-family:Tahoma,sans-serif;background:#f5f6fa;color:#30313a;display:grid;place-items:center;min-height:90vh"><main style="background:white;padding:2rem;border-radius:1rem;text-align:center"><h1>اپلیکیشن مانای دکتر شیرمردی</h1><p>نسخهٔ جدید هنوز برای دریافت روی سایت قرار نگرفته است.</p><p>لطفاً کمی بعد دوباره بررسی کنید.</p></main></body></html>`)
		return
	}
	fmt.Fprint(w, `<!doctype html><html lang="fa" dir="rtl"><meta charset="utf-8"><meta name="viewport" content="width=device-width"><title>به‌روزرسانی اپلیکیشن مانا</title><body style="font-family:Tahoma,sans-serif;background:#f5f6fa;color:#30313a;display:grid;place-items:center;min-height:90vh"><main style="background:white;padding:2rem;border-radius:1rem;text-align:center"><h1>اپلیکیشن مانای دکتر شیرمردی</h1><p>نسخهٔ جدید برنامه آمادهٔ نصب است.</p><a href="?download=1">دریافت نسخهٔ جدید</a><p>پس از دریافت، فایل را باز کنید و نصب را تأیید کنید.</p></main></body></html>`)
}
