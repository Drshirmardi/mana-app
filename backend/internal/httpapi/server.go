package httpapi

import (
	"context"
	"crypto/sha256"
	"database/sql"
	"encoding/base64"
	"encoding/hex"
	"encoding/json"
	"fmt"
	"log/slog"
	"net/http"
	"os"
	"path/filepath"
	"regexp"
	"runtime"
	"strconv"
	"strings"
	"time"

	"mana-app/backend/internal/config"
	medialib "mana-app/backend/internal/media"
)

type Server struct {
	db  *sql.DB
	cfg config.Config
	mux *http.ServeMux
}

func New(db *sql.DB, cfg config.Config) http.Handler {
	s := &Server{db: db, cfg: cfg, mux: http.NewServeMux()}
	s.routes()
	return s.logging(s.securityHeaders(s.mux))
}

func (s *Server) routes() {
	s.mux.HandleFunc("GET /health", s.health)
	s.mux.HandleFunc("GET /health/live", func(w http.ResponseWriter, _ *http.Request) { writeJSON(w, 200, map[string]string{"status": "ok"}) })
	s.mux.HandleFunc("GET /health/ready", s.ready)
	s.mux.HandleFunc("GET /admin", s.adminPage)
	s.mux.HandleFunc("GET /admin/", s.adminPage)
	s.mux.HandleFunc("GET /admin/assets/IRANSansWeb.woff2", s.adminFontAsset)
	// Keep bookmarks to the old PHP panel screens working while they are
	// gradually replaced by the Go panel. All writes still go through the
	// authenticated /v1/admin API.
	s.mux.HandleFunc("GET /products/teb-soozani/admin-panel/{page}", s.adminPage)
	s.mux.HandleFunc("POST /v1/admin/session", s.adminLogin)
	s.mux.HandleFunc("GET /v1/admin/session", s.admin(s.adminSession))
	s.mux.HandleFunc("GET /v1/admin/diagnostics", s.admin(s.diagnostics))
	s.mux.HandleFunc("DELETE /v1/admin/session", s.adminLogout)
	s.mux.HandleFunc("GET /products/teb-soozani/forceUpdateAndroid.php", s.androidUpdate)
	s.mux.HandleFunc("POST /products/teb-soozani/forceUpdateAndroid.php", s.androidUpdate)
	s.mux.HandleFunc("GET /products/teb-soozani/forceUpdateIos.php", s.iosUpdate)
	s.mux.HandleFunc("POST /products/teb-soozani/forceUpdateIos.php", s.iosUpdate)
	s.mux.HandleFunc("GET /products/teb-soozani/download.php", s.androidDownload)
	s.mux.HandleFunc("GET /v1/admin/content/publish-status", s.admin(s.publishStatus))
	s.mux.HandleFunc("POST /v1/admin/content/publish", s.admin(s.publishContent))
	s.mux.HandleFunc("POST /v1/admin/media", s.admin(s.uploadMedia))
	s.mux.HandleFunc("GET /v1/admin/media", s.admin(s.adminMediaList))
	s.mux.HandleFunc("PUT /v1/admin/plan", s.admin(s.updatePlan))
	s.mux.HandleFunc("GET /v1/admin/records", s.admin(s.adminTableList))
	s.mux.HandleFunc("GET /v1/admin/records/{table}", s.admin(s.adminRecordList))
	s.mux.HandleFunc("GET /v1/admin/records/{table}/{id}", s.admin(s.adminRecordGet))
	s.mux.HandleFunc("POST /v1/admin/records/{table}", s.admin(s.adminRecordCreate))
	s.mux.HandleFunc("PUT /v1/admin/records/{table}/{id}", s.admin(s.adminRecordUpdate))
	s.mux.HandleFunc("DELETE /v1/admin/records/{table}/{id}", s.admin(s.adminRecordDelete))
	s.mux.HandleFunc("GET /products/teb-soozani/billing/access", s.access)
	s.mux.HandleFunc("POST /products/teb-soozani/billing/checkout", s.checkout)
	s.mux.HandleFunc("POST /products/teb-soozani/billing/payment-status", s.paymentStatus)
	s.mux.HandleFunc("POST /products/teb-soozani/billing/gateway-webhook", s.gatewayWebhook)
	s.mux.HandleFunc("GET /products/teb-soozani/billing/return", s.paymentReturn)
	s.mux.HandleFunc("GET /v1/access", s.access)
	s.mux.HandleFunc("GET /products/teb-soozani/payamak/login.php", s.requestOTP)
	s.mux.HandleFunc("POST /products/teb-soozani/payamak/login.php", s.requestOTP)
	s.mux.HandleFunc("GET /products/teb-soozani/payamak/validation.php", s.verifyOTP)
	s.mux.HandleFunc("POST /products/teb-soozani/payamak/validation.php", s.verifyOTP)
	s.mux.HandleFunc("POST /products/teb-soozani/auth/logout", s.logout)
	s.mux.HandleFunc("GET /products/teb-soozani/ai/chat.php", s.aiChat)
	s.mux.HandleFunc("POST /products/teb-soozani/ai/chat.php", s.aiChat)
	s.mux.HandleFunc("GET /products/teb-soozani/data/showAll", s.content)
	s.mux.HandleFunc("POST /products/teb-soozani/data/showAll", s.content)
	s.mux.HandleFunc("GET /products/teb-soozani/data/getConf", s.legacyPlan)
	s.mux.HandleFunc("POST /products/teb-soozani/data/getConf", s.legacyPlan)
	s.mux.HandleFunc("GET /products/teb-soozani/data/showMethod/{id}", s.method)
	s.mux.HandleFunc("POST /products/teb-soozani/data/showMethod/{id}", s.method)
	s.mux.HandleFunc("GET /v1/content/catalog", s.content)
	s.mux.HandleFunc("GET /v1/content/manifest", s.manifest)
	s.mux.HandleFunc("GET /v1/content/download", s.content)
	s.mux.HandleFunc("GET /products/teb-soozani/category/showAll", s.categories)
	s.mux.HandleFunc("POST /products/teb-soozani/category/showAll", s.categories)
	s.mux.HandleFunc("POST /products/teb-soozani/pain/showPainsOfCategory", s.painsByCategory)
	s.mux.HandleFunc("GET /products/teb-soozani/media/serve/{id}", s.media)
	s.mux.HandleFunc("GET /v1/media/{id}", s.media)
	s.mux.HandleFunc("GET /products/teb-soozani/upload/{filename}", s.legacyUploadMedia)
}

func (s *Server) diagnostics(w http.ResponseWriter, _ *http.Request) {
	stats := s.db.Stats()
	var memory runtime.MemStats
	runtime.ReadMemStats(&memory)
	writeJSON(w, http.StatusOK, map[string]any{
		"database": map[string]any{
			"open_connections": stats.OpenConnections,
			"in_use":           stats.InUse,
			"wait_count":       stats.WaitCount,
			"wait_duration_ms": float64(stats.WaitDuration) / float64(time.Millisecond),
		},
		"process": map[string]any{
			"heap_bytes":    memory.HeapAlloc,
			"runtime_bytes": memory.Sys,
			"goroutines":    runtime.NumGoroutine(),
		},
	})
}

func (s *Server) health(w http.ResponseWriter, r *http.Request) {
	ctx, cancel := context.WithTimeout(r.Context(), 2*time.Second)
	defer cancel()
	if err := s.db.PingContext(ctx); err != nil {
		writeJSON(w, 503, map[string]string{"status": "unavailable"})
		return
	}
	writeJSON(w, 200, map[string]string{"status": "ok"})
}

func (s *Server) ready(w http.ResponseWriter, r *http.Request) {
	ctx, cancel := context.WithTimeout(r.Context(), 2*time.Second)
	defer cancel()
	if err := s.db.PingContext(ctx); err != nil {
		writeJSON(w, 503, map[string]string{"status": "unavailable"})
		return
	}
	var available int
	err := s.db.QueryRowContext(ctx, `SELECT 1 FROM ManaContent WHERE singleton=1 AND length(contentGzip)>0`).Scan(&available)
	if err != nil {
		writeJSON(w, 503, map[string]string{"status": "content unavailable"})
		return
	}
	writeJSON(w, 200, map[string]string{"status": "ok"})
}

func (s *Server) legacyPlan(w http.ResponseWriter, r *http.Request) {
	var price, duration, enabled int64
	if err := s.db.QueryRowContext(r.Context(), `SELECT price,durationDays,enabled FROM AppPlan WHERE id=1`).Scan(&price, &duration, &enabled); err != nil {
		writeError(w, 503, "service unavailable")
		return
	}
	amount, payable := paymentAmount(price, s.cfg.PaymentPriceUnit)
	var amountRial any
	if payable {
		amountRial = amount
	}
	// mysqli returns numeric columns as strings in this legacy endpoint. Keep
	// that wire shape for installed clients that deserialize these fields as
	// strings, while the newer /billing/access endpoint uses typed values.
	writeJSON(w, 200, []map[string]any{{"price": strconv.FormatInt(price, 10), "durationDays": strconv.FormatInt(duration, 10), "enabled": strconv.FormatInt(enabled, 10), "priceUnit": strings.ToUpper(s.cfg.PaymentPriceUnit), "priceIrr": amountRial, "currency": "IRR", "checkoutEnabled": enabled == 1 && duration >= 1 && duration <= 3650 && payable && s.paymentReady()}})
}

func (s *Server) access(w http.ResponseWriter, r *http.Request) {
	phone, ok := s.authorize(w, r)
	if !ok {
		return
	}
	var starts, expires string
	err := s.db.QueryRowContext(r.Context(), `SELECT startsAt,expiresAt FROM AppEntitlements WHERE phone=? AND startsAt<=strftime('%Y-%m-%d %H:%M:%S','now') AND expiresAt>strftime('%Y-%m-%d %H:%M:%S','now')`, phone).Scan(&starts, &expires)
	active := err == nil
	var price, duration, enabled int64
	if err = s.db.QueryRowContext(r.Context(), `SELECT price,durationDays,enabled FROM AppPlan WHERE id=1`).Scan(&price, &duration, &enabled); err != nil {
		writeError(w, 503, "service unavailable")
		return
	}
	_, payable := paymentAmount(price, s.cfg.PaymentPriceUnit)
	checkoutEnabled := enabled == 1 && duration >= 1 && duration <= 3650 && payable && s.paymentReady()
	var version, manifestVersion string
	_ = s.db.QueryRowContext(r.Context(), `SELECT version,manifestVersion FROM ManaContent WHERE singleton=1`).Scan(&version, &manifestVersion)
	var expiresToken string
	_ = s.db.QueryRowContext(r.Context(), `SELECT expiresAt FROM ApiTokens WHERE phone=? AND tokenHash=?`, phone, tokenHash(bearer(r))).Scan(&expiresToken)
	writeJSON(w, 200, map[string]any{"status": "success", "active": active, "starts_at": nullable(active, starts), "expires_at": nullable(active, expires), "server_now": time.Now().UTC().Format("2006-01-02 15:04:05"), "token_expires_at": expiresToken, "content_version": version, "manifest_version": manifestVersion, "plan": map[string]any{"price": strconv.FormatInt(price, 10), "price_unit": s.cfg.PaymentPriceUnit, "price_irr": planRial(price, s.cfg.PaymentPriceUnit), "currency": "IRR", "duration_days": duration, "enabled": enabled == 1, "checkout_enabled": checkoutEnabled}})
}

func (s *Server) content(w http.ResponseWriter, r *http.Request) {
	phone, ok := s.authorize(w, r)
	if !ok {
		return
	}
	catalog := r.URL.Query().Get("catalog") == "1" || r.URL.Path == "/v1/content/catalog"
	active := s.hasEntitlement(r, phone)
	versionedDownload := r.URL.Path == "/v1/content/download"
	if versionedDownload && !active {
		writeError(w, 403, "subscription required")
		return
	}
	var body, compressed []byte
	var version string
	if err := s.db.QueryRowContext(r.Context(), `SELECT contentJson,contentGzip,version FROM ManaContent WHERE singleton=1`).Scan(&body, &compressed, &version); err != nil {
		writeError(w, 503, "content unavailable")
		return
	}
	if versionedDownload {
		if requested := r.URL.Query().Get("version"); requested != "" && requested != version {
			writeJSON(w, http.StatusConflict, map[string]string{"status": "stale_content_version", "current_version": version})
			return
		}
		hash := sha256.Sum256(compressed)
		etag := `"` + hex.EncodeToString(hash[:]) + `"`
		if r.Header.Get("If-None-Match") == etag {
			w.Header().Set("ETag", etag)
			w.WriteHeader(http.StatusNotModified)
			return
		}
		w.Header().Set("Content-Type", "application/gzip")
		w.Header().Set("Content-Disposition", `inline; filename="content.json.gz"`)
		w.Header().Set("Cache-Control", "private, no-store")
		w.Header().Set("ETag", etag)
		w.Header().Set("X-Content-Version", version)
		w.WriteHeader(http.StatusOK)
		_, _ = w.Write(compressed)
		return
	}
	if catalog {
		var value any
		if json.Unmarshal(body, &value) != nil {
			writeError(w, 503, "content unavailable")
			return
		}
		markCatalogMethods(value)
		value = redactContent(value, false)
		body, _ = json.Marshal(value)
	} else if active {
		var value any
		if json.Unmarshal(body, &value) != nil {
			writeError(w, 503, "content unavailable")
			return
		}
		unlockContent(value)
		if strings.HasSuffix(r.URL.Path, "/data/showAll") {
			if root, ok := value.(map[string]any); ok {
				root["content_version"] = version
			}
		}
		body, _ = json.Marshal(value)
	} else {
		var value any
		if json.Unmarshal(body, &value) != nil {
			writeError(w, 503, "content unavailable")
			return
		}
		value = redactContent(value, false)
		body, _ = json.Marshal(value)
	}
	if !strings.HasPrefix(r.URL.Path, "/v1/") {
		rewritten, err := s.legacyMediaURLs(r.Context(), body)
		if err == nil {
			rewritten, err = s.signLegacyMediaURLs(r, rewritten, active)
		}
		if err != nil {
			writeError(w, 503, "content unavailable")
			return
		}
		body = rewritten
	}
	// Legacy responses depend on entitlement and URL rewriting as well as the
	// published version. Validate the actual representation after both.
	bodyHash := sha256.Sum256(body)
	etag := `"` + hex.EncodeToString(bodyHash[:]) + `"`
	if r.Header.Get("If-None-Match") == etag {
		w.Header().Set("ETag", etag)
		w.WriteHeader(http.StatusNotModified)
		return
	}
	w.Header().Set("Content-Type", "application/json; charset=utf-8")
	w.Header().Set("Cache-Control", "private, no-store")
	w.Header().Set("ETag", etag)
	if !catalog && active && !strings.HasSuffix(r.URL.Path, "/data/showAll") && len(compressed) > 0 && strings.Contains(r.Header.Get("Accept-Encoding"), "gzip") {
		w.Header().Set("Content-Encoding", "gzip")
		w.Header().Set("Vary", "Accept-Encoding")
		body = compressed
	}
	w.WriteHeader(200)
	_, _ = w.Write(body)
}

func markCatalogMethods(value any) {
	root, ok := value.(map[string]any)
	if !ok {
		return
	}
	methods, ok := root["methods"].([]any)
	if !ok {
		return
	}
	for _, value := range methods {
		if method, ok := value.(map[string]any); ok {
			method["isPremium"] = float64(1)
		}
	}
}

func redactContent(value any, inheritedPremium bool) any {
	switch node := value.(type) {
	case []any:
		for i := range node {
			node[i] = redactContent(node[i], inheritedPremium)
		}
		return node
	case map[string]any:
		premium := inheritedPremium || rawPremiumValue(node["isPremium"])
		if premium {
			allowed := map[string]bool{"id": true, "catId": true, "pId": true, "sId": true, "diverjentId": true, "nameFa": true, "nameEn": true, "title": true, "titleFa": true, "titleEn": true, "date": true, "icon": true, "isPublish": true, "isPremium": true}
			trimmed := make(map[string]any)
			for key, child := range node {
				if allowed[key] {
					trimmed[key] = child
				}
			}
			trimmed["isPremium"] = 1
			node = trimmed
		}
		for key, child := range node {
			node[key] = redactContent(child, premium)
		}
		return node
	default:
		return value
	}
}

func unlockContent(value any) {
	switch node := value.(type) {
	case []any:
		for _, child := range node {
			unlockContent(child)
		}
	case map[string]any:
		if _, ok := node["isPremium"]; ok {
			node["isPremium"] = 0
		}
		for _, child := range node {
			unlockContent(child)
		}
	}
}

func (s *Server) method(w http.ResponseWriter, r *http.Request) {
	phone, ok := s.authorize(w, r)
	if !ok {
		return
	}
	active := s.hasEntitlement(r, phone)
	var body []byte
	if err := s.db.QueryRowContext(r.Context(), `SELECT contentJson FROM ManaContent WHERE singleton=1`).Scan(&body); err != nil {
		writeError(w, 503, "content unavailable")
		return
	}
	var content struct {
		Methods []json.RawMessage `json:"methods"`
	}
	if json.Unmarshal(body, &content) != nil {
		writeError(w, 503, "content unavailable")
		return
	}
	id := r.PathValue("id")
	for _, item := range content.Methods {
		var row struct {
			ID json.Number `json:"id"`
		}
		dec := json.NewDecoder(strings.NewReader(string(item)))
		dec.UseNumber()
		if dec.Decode(&row) == nil && row.ID.String() == id {
			var value any
			if json.Unmarshal(item, &value) != nil {
				writeError(w, 503, "content unavailable")
				return
			}
			if active {
				unlockContent(value)
			} else {
				value = redactContent(value, false)
			}
			encoded, _ := json.Marshal(value)
			rewritten, err := s.legacyMediaURLs(r.Context(), encoded)
			if err == nil {
				rewritten, err = s.signLegacyMediaURLs(r, rewritten, active)
			}
			if err != nil {
				writeError(w, 503, "content unavailable")
				return
			}
			encoded = rewritten
			writeJSON(w, 200, map[string]any{"methods": []json.RawMessage{encoded}})
			return
		}
	}
	writeError(w, 404, "content not found")
}

func (s *Server) categories(w http.ResponseWriter, r *http.Request) {
	phone, ok := s.authorize(w, r)
	if !ok {
		return
	}
	var body []byte
	if err := s.db.QueryRowContext(r.Context(), `SELECT contentJson FROM ManaContent WHERE singleton=1`).Scan(&body); err != nil {
		writeError(w, 503, "content unavailable")
		return
	}
	var content struct {
		Methods []map[string]json.RawMessage `json:"methods"`
	}
	if json.Unmarshal(body, &content) != nil {
		writeError(w, 503, "content unavailable")
		return
	}
	for _, method := range content.Methods {
		if legacyJSONID(method["id"]) == "1" {
			var categories []any
			if json.Unmarshal(method["tangCats"], &categories) != nil {
				categories = []any{}
			}
			for _, category := range categories {
				if row, ok := category.(map[string]any); ok {
					delete(row, "tangPains")
				}
			}
			s.writeLegacyRows(w, r, categories, phone, false)
			return
		}
	}
	writeJSON(w, 200, []any{})
}

func (s *Server) painsByCategory(w http.ResponseWriter, r *http.Request) {
	phone, ok := s.authorize(w, r)
	if !ok {
		return
	}
	if err := r.ParseForm(); err != nil {
		writeError(w, 400, "invalid request")
		return
	}
	var raw struct {
		CatID any `json:"catId"`
	}
	encoded := r.FormValue("data")
	if encoded != "" {
		decoded, err := base64.StdEncoding.DecodeString(encoded)
		if err != nil || json.Unmarshal(decoded, &raw) != nil {
			writeError(w, 400, "invalid request")
			return
		}
	} else {
		raw.CatID = r.FormValue("catId")
	}
	wanted := fmt.Sprint(raw.CatID)
	var body []byte
	if err := s.db.QueryRowContext(r.Context(), `SELECT contentJson FROM ManaContent WHERE singleton=1`).Scan(&body); err != nil {
		writeError(w, 503, "content unavailable")
		return
	}
	var content struct {
		Methods []map[string]json.RawMessage `json:"methods"`
	}
	if json.Unmarshal(body, &content) != nil {
		writeError(w, 503, "content unavailable")
		return
	}
	for _, method := range content.Methods {
		if legacyJSONID(method["id"]) != "1" {
			continue
		}
		var cats []map[string]json.RawMessage
		_ = json.Unmarshal(method["tangCats"], &cats)
		for _, cat := range cats {
			if legacyJSONID(cat["id"]) != wanted {
				continue
			}
			var pains []any
			_ = json.Unmarshal(cat["tangPains"], &pains)
			s.writeLegacyRows(w, r, pains, phone, rawPremium(cat["isPremium"]))
			return
		}
	}
	writeJSON(w, 200, []any{})
}

// MySQL snapshots may encode identifiers as either JSON strings or numbers.
func legacyJSONID(raw json.RawMessage) string {
	var id json.Number
	if json.Unmarshal(raw, &id) != nil {
		return ""
	}
	return id.String()
}

func (s *Server) writeLegacyRows(w http.ResponseWriter, r *http.Request, rows []any, phone string, inheritedPremium bool) {
	active := s.hasEntitlement(r, phone)
	if rows == nil {
		rows = []any{}
	}
	if active {
		unlockContent(rows)
	} else {
		rows = redactContent(rows, inheritedPremium).([]any)
	}
	encoded, err := json.Marshal(rows)
	if err != nil {
		writeError(w, 503, "content unavailable")
		return
	}
	rewritten, err := s.legacyMediaURLs(r.Context(), encoded)
	if err == nil {
		rewritten, err = s.signLegacyMediaURLs(r, rewritten, active)
	}
	if err != nil {
		writeError(w, 503, "content unavailable")
		return
	}
	writeJSON(w, 200, json.RawMessage(rewritten))
}

func rawPremium(raw json.RawMessage) bool {
	var value any
	return json.Unmarshal(raw, &value) == nil && rawPremiumValue(value)
}

func rawPremiumValue(value any) bool {
	return value == float64(1) || value == "1" || value == "true" || value == true
}

func (s *Server) manifest(w http.ResponseWriter, r *http.Request) {
	phone, ok := s.authorize(w, r)
	if !ok {
		return
	}
	if !s.hasEntitlement(r, phone) {
		writeError(w, 403, "subscription required")
		return
	}
	var manifestJSON []byte
	if err := s.db.QueryRowContext(r.Context(), `SELECT manifestJson FROM ManaContent WHERE singleton=1`).Scan(&manifestJSON); err != nil {
		writeError(w, 503, "content unavailable")
		return
	}
	var manifest contentManifest
	if json.Unmarshal(manifestJSON, &manifest) != nil || manifest.Version == "" {
		writeError(w, 503, "content manifest unavailable")
		return
	}
	known := map[string]string{}
	if raw := r.URL.Query().Get("known"); raw != "" {
		if len(raw) > 65536 {
			writeError(w, 400, "manifest request too large")
			return
		}
		decoded, decodeErr := base64.RawURLEncoding.DecodeString(raw)
		if decodeErr != nil || json.Unmarshal(decoded, &known) != nil {
			writeError(w, 400, "invalid manifest request")
			return
		}
	}
	images := make([]manifestImage, 0)
	current := map[string]bool{}
	for _, image := range manifest.Images {
		current[image.ID] = true
		if known[image.ID] != image.SHA256 {
			images = append(images, image)
		}
	}
	removed := make([]string, 0)
	for id := range known {
		if !current[id] && regexp.MustCompile(`^[a-f0-9]{32}$`).MatchString(id) {
			removed = append(removed, id)
		}
	}
	writeJSON(w, 200, map[string]any{
		"version":     manifest.Version,
		"content":     manifest.Content,
		"content_url": manifest.Content.URL,
		"images":      images,
		"removed":     removed,
	})
}

func (s *Server) media(w http.ResponseWriter, r *http.Request) {
	admin := false
	if username, valid := s.validAdminSession(r); valid && username == s.cfg.AdminUsername {
		admin = true
	} else if username, password, ok := r.BasicAuth(); ok && username == s.cfg.AdminUsername && checkAdminPassword(password, s.cfg.AdminPasswordHash) {
		admin = true
	}
	phone := ""
	if !admin {
		var ok bool
		if bearer(r) == "" {
			phone, ok = s.legacyMediaPhone(r)
		}
		if !ok && bearer(r) != "" {
			phone, ok = s.authorize(w, r)
		}
		if !ok {
			if bearer(r) == "" {
				writeError(w, 401, "unauthorized")
			}
			return
		}
	}
	id := r.PathValue("id")
	if !regexp.MustCompile(`^[a-f0-9]{32}$`).MatchString(id) {
		http.NotFound(w, r)
		return
	}
	var name, mime, hash string
	var size int64
	if err := s.db.QueryRowContext(r.Context(), `SELECT fileName,mimeType,sha256,size FROM MediaAssets WHERE id=?`, id).Scan(&name, &mime, &hash, &size); err != nil {
		http.NotFound(w, r)
		return
	}
	if !admin && !s.hasEntitlement(r, phone) && !s.isPublicMethodIcon(r.Context(), id) {
		http.Error(w, "forbidden", 403)
		return
	}
	clean := filepath.Base(name)
	if clean != name {
		http.NotFound(w, r)
		return
	}
	path := filepath.Join(s.cfg.DataDir, "media", clean)
	f, err := os.Open(path)
	if err != nil {
		http.NotFound(w, r)
		return
	}
	defer f.Close()
	if hash != "" {
		w.Header().Set("ETag", `"`+hash+`"`)
	}
	w.Header().Set("Cache-Control", "private, max-age=86400")
	if r.URL.Query().Get("cap") != "" {
		w.Header().Set("Cache-Control", "private, no-store")
	}
	w.Header().Set("Content-Type", mime)
	http.ServeContent(w, r, clean, time.Time{}, f)
}

func (s *Server) legacyUploadMedia(w http.ResponseWriter, r *http.Request) {
	filename := r.PathValue("filename")
	if filename == "" || filepath.Base(filename) != filename || strings.ContainsAny(filename, `/\\`) {
		http.NotFound(w, r)
		return
	}
	id := medialib.LegacyUploadID(filename)
	var name, mime, hash string
	var private bool
	if err := s.db.QueryRowContext(r.Context(), `SELECT a.fileName,a.mimeType,a.sha256,
		EXISTS(SELECT 1 FROM MediaAssets p WHERE p.legacyFileName='' AND p.sha256<>'' AND p.sha256=a.sha256)
		FROM MediaAssets a WHERE a.id=? AND a.legacyFileName=?`, id, filename).Scan(&name, &mime, &hash, &private); err != nil {
		http.NotFound(w, r)
		return
	}
	// An old public upload may contain the same bytes as a protected asset.
	// Keep it out of the public filename route. Catalog responses use the
	// authenticated media route for these aliases.
	if private && !s.isPublicMethodIcon(r.Context(), id) {
		http.Error(w, "forbidden", http.StatusForbidden)
		return
	}
	clean := filepath.Base(name)
	if clean != name {
		http.NotFound(w, r)
		return
	}
	f, err := os.Open(filepath.Join(s.cfg.DataDir, "media", clean))
	if err != nil {
		http.NotFound(w, r)
		return
	}
	defer f.Close()
	if hash != "" {
		w.Header().Set("ETag", `"`+hash+`"`)
	}
	// Legacy URLs are filename-based, so unlike /v1/media IDs they can point
	// to replaced content after a publish. Keep their public cache short.
	w.Header().Set("Cache-Control", "public, max-age=3600")
	w.Header().Set("Content-Type", mime)
	http.ServeContent(w, r, clean, time.Time{}, f)
}

func (s *Server) authorize(w http.ResponseWriter, r *http.Request) (string, bool) {
	token := bearer(r)
	if token == "" {
		writeError(w, 401, "unauthorized")
		return "", false
	}
	var phone string
	err := s.db.QueryRowContext(r.Context(), `SELECT phone FROM ApiTokens WHERE tokenHash=? AND revokedAt IS NULL AND expiresAt>strftime('%Y-%m-%d %H:%M:%S','now')`, tokenHash(token)).Scan(&phone)
	if err != nil {
		writeError(w, 401, "unauthorized")
		return "", false
	}
	return phone, true
}

func (s *Server) hasEntitlement(r *http.Request, phone string) bool {
	var n int
	return s.db.QueryRowContext(r.Context(), `SELECT 1 FROM AppEntitlements WHERE phone=? AND startsAt<=strftime('%Y-%m-%d %H:%M:%S','now') AND expiresAt>strftime('%Y-%m-%d %H:%M:%S','now')`, phone).Scan(&n) == nil
}
func (s *Server) isPublicMethodIcon(ctx context.Context, id string) bool {
	var n int
	return s.db.QueryRowContext(ctx, `SELECT 1 FROM ManaPublicIcons WHERE mediaId=? LIMIT 1`, id).Scan(&n) == nil
}
func bearer(r *http.Request) string {
	v := r.Header.Get("Authorization")
	if len(v) < 8 || !strings.EqualFold(v[:7], "Bearer ") {
		return ""
	}
	return strings.TrimSpace(v[7:])
}
func tokenHash(token string) string {
	sum := sha256.Sum256([]byte(token))
	return hex.EncodeToString(sum[:])
}
func nullable(ok bool, value string) any {
	if !ok {
		return nil
	}
	return value
}
func planRial(price int64, unit string) any {
	if amount, ok := paymentAmount(price, unit); ok {
		return amount
	}
	return nil
}
func writeJSON(w http.ResponseWriter, status int, value any) {
	w.Header().Set("Content-Type", "application/json; charset=utf-8")
	w.Header().Set("Cache-Control", "no-store")
	w.WriteHeader(status)
	_ = json.NewEncoder(w).Encode(value)
}
func writeError(w http.ResponseWriter, status int, message string) {
	writeJSON(w, status, map[string]string{"status": "fail", "message": message})
}
func (s *Server) logging(next http.Handler) http.Handler {
	return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		started := time.Now()
		tracked := &trackedResponseWriter{ResponseWriter: w}
		next.ServeHTTP(tracked, r)
		duration := time.Since(started)
		if tracked.status >= 500 {
			slog.Error("request failed", "method", r.Method, "path", r.URL.Path, "status", tracked.status, "duration", duration.String())
		} else if duration > time.Second {
			slog.Warn("slow request", "method", r.Method, "path", r.URL.Path, "status", tracked.status, "duration", duration.String())
		}
	})
}

type trackedResponseWriter struct {
	http.ResponseWriter
	status int
}

func (w *trackedResponseWriter) WriteHeader(status int) {
	if w.status != 0 {
		return
	}
	w.status = status
	w.ResponseWriter.WriteHeader(status)
}

func (w *trackedResponseWriter) Write(body []byte) (int, error) {
	if w.status == 0 {
		w.WriteHeader(http.StatusOK)
	}
	return w.ResponseWriter.Write(body)
}

func (w *trackedResponseWriter) Flush() {
	if w.status == 0 {
		w.WriteHeader(http.StatusOK)
	}
	if flusher, ok := w.ResponseWriter.(http.Flusher); ok {
		flusher.Flush()
	}
}

func (w *trackedResponseWriter) Unwrap() http.ResponseWriter { return w.ResponseWriter }
func (s *Server) securityHeaders(next http.Handler) http.Handler {
	return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		w.Header().Set("X-Content-Type-Options", "nosniff")
		w.Header().Set("Referrer-Policy", "strict-origin-when-cross-origin")
		next.ServeHTTP(w, r)
	})
}
