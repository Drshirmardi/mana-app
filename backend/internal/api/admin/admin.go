package admin

import (
	"bytes"
	"compress/gzip"
	"context"
	"crypto/hmac"
	"crypto/sha256"
	"database/sql"
	_ "embed"
	"encoding/base64"
	"encoding/hex"
	"encoding/json"
	"errors"
	"image"
	_ "image/jpeg"
	_ "image/png"
	"io"
	"net/http"
	"os"
	"path/filepath"
	"regexp"
	"strconv"
	"strings"
	"time"

	"mana-app/backend/internal/config"
	"mana-app/backend/internal/api/adminauth"
	"mana-app/backend/internal/api/auth"
	contentapi "mana-app/backend/internal/api/content"
	"mana-app/backend/internal/api/shared"
	medialib "mana-app/backend/internal/media"
)

type Handler struct {
	db   *sql.DB
	cfg  config.Config
	auth *auth.Handler
}

func New(db *sql.DB, cfg config.Config) *Handler {
	return &Handler{db: db, cfg: cfg, auth: auth.New(db, cfg)}
}
func (s *Handler) takeRateLimit(ctx context.Context, tx *sql.Tx, key string, limit int, span time.Duration, now time.Time) bool {
	return s.auth.TakeRateLimit(ctx, tx, key, limit, span, now)
}
func (s *Handler) RegisterRoutes(mux *http.ServeMux, diagnostics http.HandlerFunc) {
	mux.HandleFunc("GET /admin", s.adminPage)
	mux.HandleFunc("GET /admin/", s.adminPage)
	mux.HandleFunc("GET /admin/assets/IRANSansWeb.woff2", s.adminFontAsset)
	mux.HandleFunc("GET /products/teb-soozani/admin-panel/{page}", s.adminPage)
	mux.HandleFunc("POST /v1/admin/session", s.adminLogin)
	mux.HandleFunc("GET /v1/admin/session", s.admin(s.adminSession))
	if diagnostics != nil {
		mux.HandleFunc("GET /v1/admin/diagnostics", s.admin(diagnostics))
	}
	mux.HandleFunc("DELETE /v1/admin/session", s.adminLogout)
	mux.HandleFunc("GET /v1/admin/content/publish-status", s.admin(s.publishStatus))
	mux.HandleFunc("POST /v1/admin/content/publish", s.admin(s.publishContent))
	mux.HandleFunc("POST /v1/admin/media", s.admin(s.uploadMedia))
	mux.HandleFunc("GET /v1/admin/media", s.admin(s.adminMediaList))
	mux.HandleFunc("PUT /v1/admin/plan", s.admin(s.updatePlan))
	mux.HandleFunc("GET /v1/admin/users", s.admin(s.adminUsers))
	mux.HandleFunc("GET /v1/admin/users/{phone}", s.admin(s.adminUserDetail))
	mux.HandleFunc("POST /v1/admin/users/{phone}/subscription", s.admin(s.adminUserSubscription))
	mux.HandleFunc("GET /v1/admin/records", s.admin(s.adminTableList))
	mux.HandleFunc("GET /v1/admin/records/{table}", s.admin(s.adminRecordList))
	mux.HandleFunc("GET /v1/admin/records/{table}/{id}", s.admin(s.adminRecordGet))
	mux.HandleFunc("POST /v1/admin/records/{table}", s.admin(s.adminRecordCreate))
	mux.HandleFunc("PUT /v1/admin/records/{table}/{id}", s.admin(s.adminRecordUpdate))
	mux.HandleFunc("DELETE /v1/admin/records/{table}/{id}", s.admin(s.adminRecordDelete))
}
func NewHTTP(db *sql.DB, cfg config.Config) http.Handler {
	mux := http.NewServeMux()
	New(db, cfg).RegisterRoutes(mux, nil)
	return mux
}

var mediaIDInURL = regexp.MustCompile(`(?i)https?://[^/]+/products/teb-soozani/media/serve/([a-f0-9]{32})`)
var anyMediaURL = regexp.MustCompile(`(?i)https?://[^/]+/(?:products/teb-soozani/media/serve|v1/media)/([a-f0-9]{32})`)

func (s *Handler) admin(next http.HandlerFunc) http.HandlerFunc {
	return func(w http.ResponseWriter, r *http.Request) {
		username, password, ok := r.BasicAuth()
		valid := ok && username == s.cfg.AdminUsername && adminauth.CheckPassword(password, s.cfg.AdminPasswordHash)
		if !valid {
			username, valid = adminauth.ValidSession(r, s.cfg)
		}
		if !valid || username != s.cfg.AdminUsername {
			// A Basic challenge on fetch opens the browser's native password
			// dialog and prevents the panel's session login from rendering.
			// Script clients may still send an Authorization header explicitly.
			shared.WriteError(w, http.StatusUnauthorized, "admin authentication required")
			return
		}
		next(w, r)
	}
}

func (s *Handler) adminLogin(w http.ResponseWriter, r *http.Request) {
	var credentials struct {
		Username string `json:"username"`
		Password string `json:"password"`
	}
	if json.NewDecoder(http.MaxBytesReader(w, r.Body, 4096)).Decode(&credentials) != nil {
		shared.WriteError(w, 400, "invalid login")
		return
	}
	ctx := r.Context()
	limitTx, err := s.db.BeginTx(ctx, nil)
	if err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	allowed := s.takeRateLimit(ctx, limitTx, "admin-ip:"+auth.ClientIP(r), 10, 15*time.Minute, time.Now().UTC())
	if commitErr := limitTx.Commit(); commitErr != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	if !allowed {
		shared.WriteError(w, 429, "too many login attempts")
		return
	}
	if credentials.Username != s.cfg.AdminUsername || !adminauth.CheckPassword(credentials.Password, s.cfg.AdminPasswordHash) {
		shared.WriteError(w, 401, "invalid username or password")
		return
	}
	key, err := hex.DecodeString(s.cfg.AdminSessionKey)
	if err != nil || len(key) != 32 {
		shared.WriteError(w, 503, "admin session is not configured")
		return
	}
	_, _ = s.db.ExecContext(ctx, `DELETE FROM AuthRateLimits WHERE rateKey=?`, shared.TokenHash("admin-ip:"+auth.ClientIP(r)))
	token := s.newAdminSession(credentials.Username, time.Now().Add(12*time.Hour), key)
	secureCookie := s.cfg.Environment == "production" || r.TLS != nil || strings.EqualFold(r.Header.Get("X-Forwarded-Proto"), "https")
	http.SetCookie(w, &http.Cookie{Name: "mana_admin", Value: token, Path: "/v1", MaxAge: 12 * 60 * 60, HttpOnly: true, Secure: secureCookie, SameSite: http.SameSiteStrictMode})
	w.Header().Set("Cache-Control", "no-store")
	shared.WriteJSON(w, 200, map[string]string{"status": "success", "username": credentials.Username})
}

func (s *Handler) adminSession(w http.ResponseWriter, r *http.Request) {
	username, _ := adminauth.ValidSession(r, s.cfg)
	shared.WriteJSON(w, 200, map[string]string{"status": "success", "username": username})
}

func (s *Handler) adminLogout(w http.ResponseWriter, r *http.Request) {
	secureCookie := s.cfg.Environment == "production" || r.TLS != nil || strings.EqualFold(r.Header.Get("X-Forwarded-Proto"), "https")
	http.SetCookie(w, &http.Cookie{Name: "mana_admin", Value: "", Path: "/v1", MaxAge: -1, HttpOnly: true, Secure: secureCookie, SameSite: http.SameSiteStrictMode})
	shared.WriteJSON(w, 200, map[string]string{"status": "success"})
}

func (s *Handler) newAdminSession(username string, expires time.Time, key []byte) string {
	payload := username + "|" + strconv.FormatInt(expires.Unix(), 10) + "|" + shared.RandomHex(16)
	mac := hmac.New(sha256.New, key)
	_, _ = mac.Write([]byte(payload))
	return base64.RawURLEncoding.EncodeToString([]byte(payload)) + "." + base64.RawURLEncoding.EncodeToString(mac.Sum(nil))
}

func (s *Handler) publishContent(w http.ResponseWriter, r *http.Request) {
	r.Body = http.MaxBytesReader(w, r.Body, 20<<20)
	requestBody, err := io.ReadAll(r.Body)
	if err != nil {
		shared.WriteError(w, 400, "invalid content document")
		return
	}
	var request struct {
		Content json.RawMessage `json:"content"`
	}
	if len(strings.TrimSpace(string(requestBody))) > 0 {
		if json.Unmarshal(requestBody, &request) != nil {
			shared.WriteError(w, 400, "invalid content document")
			return
		}
	}

	tx, err := s.db.BeginTx(r.Context(), nil)
	if err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	defer tx.Rollback()
	var content map[string]any
	if len(request.Content) == 0 {
		for _, table := range publishableTableNames {
			query := "UPDATE `" + table + "` SET `isPublish`=1"
			if table == "Method" {
				tehran, loadErr := time.LoadLocation("Asia/Tehran")
				if loadErr != nil {
					tehran = time.FixedZone("Asia/Tehran", 3*60*60+30*60)
				}
				query = "UPDATE `Method` SET `isPublish`=1,`date`=?"
				if _, err = tx.ExecContext(r.Context(), query, time.Now().In(tehran).Format("2006-01-02-03:04:05")); err != nil {
					_ = tx.Rollback()
					s.recordPublishEvent(r, "failed", "publishing content failed", "")
					shared.WriteError(w, 503, "content could not be published")
					return
				}
				continue
			}
			if _, err = tx.ExecContext(r.Context(), query); err != nil {
				_ = tx.Rollback()
				s.recordPublishEvent(r, "failed", "publishing content failed", "")
				shared.WriteError(w, 503, "content could not be published")
				return
			}
		}
		content, err = contentapi.BuildPublishedContent(r.Context(), tx, s.cfg.PublicAPIURL)
		if err != nil {
			_ = tx.Rollback()
			s.recordPublishEvent(r, "failed", "content snapshot build failed", "")
			shared.WriteError(w, 503, "content snapshot could not be built")
			return
		}
	} else if json.Unmarshal(request.Content, &content) != nil {
		shared.WriteError(w, 400, "invalid content document")
		return
	}
	methods, ok := content["methods"].([]any)
	if !ok || len(methods) == 0 {
		shared.WriteError(w, 400, "content must include methods")
		return
	}
	// Apply the same cleanup to explicitly supplied documents and snapshots
	// built from the database.
	contentapi.StripLegacyPurchaseFields(content)
	cleaned, err := json.Marshal(content)
	if err != nil {
		shared.WriteError(w, 400, "invalid content document")
		return
	}
	cleaned = mediaIDInURL.ReplaceAll(cleaned, []byte(strings.TrimRight(s.cfg.PublicAPIURL, "/")+"/v1/media/$1"))
	cleaned, err = medialib.RewriteLegacyUploadURLs(cleaned, s.cfg.PublicAPIURL)
	if err != nil {
		_ = tx.Rollback()
		s.recordPublishEvent(r, "failed", "legacy media URL validation failed", "")
		shared.WriteError(w, 422, "content contains an invalid legacy media URL")
		return
	}
	if err = s.validateContentMedia(r, cleaned); err != nil {
		_ = tx.Rollback()
		s.recordPublishEvent(r, "failed", "media validation failed", "")
		shared.WriteError(w, 422, "content references an unavailable media asset")
		return
	}
	var versionValue any
	if json.Unmarshal(cleaned, &versionValue) != nil {
		shared.WriteError(w, 400, "invalid content document")
		return
	}
	stripMethodDates(versionValue)
	versionJSON, err := json.Marshal(versionValue)
	if err != nil {
		shared.WriteError(w, 400, "invalid content document")
		return
	}
	versionHash := sha256.Sum256(versionJSON)
	version := hex.EncodeToString(versionHash[:])
	if err = syncPublicIcons(r.Context(), tx, content); err != nil {
		_ = tx.Rollback()
		s.recordPublishEvent(r, "failed", "public icon registration failed", version)
		shared.WriteError(w, 503, "content could not be published")
		return
	}
	var compressed bytes.Buffer
	gz := gzip.NewWriter(&compressed)
	if _, err = gz.Write(cleaned); err == nil {
		err = gz.Close()
	} else {
		_ = gz.Close()
	}
	if err != nil {
		shared.WriteError(w, 500, "content could not be compressed")
		return
	}
	now := time.Now().UTC().Format("2006-01-02 15:04:05")
	if _, err = tx.ExecContext(r.Context(), `INSERT INTO ManaContent(singleton,version,contentJson,contentGzip,publishedAt) VALUES(1,?,?,?,?) ON CONFLICT(singleton) DO UPDATE SET version=excluded.version,contentJson=excluded.contentJson,contentGzip=excluded.contentGzip,publishedAt=excluded.publishedAt`, version, cleaned, compressed.Bytes(), now); err == nil {
		_, err = tx.ExecContext(r.Context(), `INSERT INTO ManaContentPublishEvents(version,status,message,createdAt) VALUES(?,'published','content published',?)`, version, now)
	}
	if err != nil {
		_ = tx.Rollback()
		s.recordPublishEvent(r, "failed", "database publish failed", version)
		shared.WriteError(w, 503, "content could not be published")
		return
	}
	if err = contentapi.WriteContentArtifacts(r.Context(), tx, s.cfg.DataDir, version, cleaned, compressed.Bytes()); err != nil {
		_ = tx.Rollback()
		_ = contentapi.EnsureContentArtifacts(context.Background(), s.db, s.cfg.DataDir)
		s.recordPublishEvent(r, "failed", "content artifact generation failed", version)
		shared.WriteError(w, 503, "content could not be published")
		return
	}
	if err = tx.Commit(); err != nil {
		_ = contentapi.EnsureContentArtifacts(context.Background(), s.db, s.cfg.DataDir)
		s.recordPublishEvent(r, "failed", "database publish failed", version)
		shared.WriteError(w, 503, "content could not be published")
		return
	}
	shared.WriteJSON(w, http.StatusOK, map[string]any{"status": "success", "version": version, "published_at": now, "method_count": len(methods)})
}

func syncPublicIcons(ctx context.Context, tx *sql.Tx, content map[string]any) error {
	methods, _ := content["methods"].([]any)
	if _, err := tx.ExecContext(ctx, `DELETE FROM ManaPublicIcons`); err != nil {
		return err
	}
	seen := map[string]bool{}
	for _, raw := range methods {
		method, ok := raw.(map[string]any)
		if !ok {
			continue
		}
		icon, ok := method["icon"].(string)
		if !ok {
			continue
		}
		match := anyMediaURL.FindStringSubmatch(icon)
		if len(match) != 2 {
			continue
		}
		id := strings.ToLower(match[1])
		if seen[id] {
			continue
		}
		if _, err := tx.ExecContext(ctx, `INSERT INTO ManaPublicIcons(mediaId) VALUES(?)`, id); err != nil {
			return err
		}
		seen[id] = true
	}
	return nil
}

func (s *Handler) validateContentMedia(r *http.Request, body []byte) error {
	for _, match := range anyMediaURL.FindAllSubmatch(body, -1) {
		id := strings.ToLower(string(match[1]))
		var name string
		if err := s.db.QueryRowContext(r.Context(), `SELECT fileName FROM MediaAssets WHERE id=?`, id).Scan(&name); err != nil {
			return err
		}
		if filepath.Base(name) != name {
			return errors.New("unsafe media filename")
		}
		if _, err := os.Stat(filepath.Join(s.cfg.DataDir, "media", name)); err != nil {
			return err
		}
	}
	return nil
}

func (s *Handler) recordPublishEvent(r *http.Request, status, message, version string) {
	_, _ = s.db.ExecContext(r.Context(), `INSERT INTO ManaContentPublishEvents(version,status,message,createdAt) VALUES(?,?,?,?)`, shared.NullIfEmpty(version), status, message, time.Now().UTC().Format("2006-01-02 15:04:05"))
}

func stripMethodDates(value any) {
	root, ok := value.(map[string]any)
	if !ok {
		return
	}
	methods, ok := root["methods"].([]any)
	if !ok {
		return
	}
	for _, raw := range methods {
		if method, ok := raw.(map[string]any); ok {
			delete(method, "date")
		}
	}
}

func (s *Handler) publishStatus(w http.ResponseWriter, r *http.Request) {
	rows, err := s.db.QueryContext(r.Context(), `SELECT id,COALESCE(version,''),status,message,createdAt FROM ManaContentPublishEvents ORDER BY id DESC LIMIT 50`)
	if err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	defer rows.Close()
	type event struct {
		ID        int64  `json:"id"`
		Version   string `json:"version"`
		Status    string `json:"status"`
		Message   string `json:"message"`
		CreatedAt string `json:"created_at"`
	}
	items := make([]event, 0)
	for rows.Next() {
		var item event
		if err = rows.Scan(&item.ID, &item.Version, &item.Status, &item.Message, &item.CreatedAt); err != nil {
			shared.WriteError(w, 503, "service unavailable")
			return
		}
		items = append(items, item)
	}
	if err = rows.Err(); err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	pending := make(map[string]int64)
	for _, table := range publishableTableNames {
		var count int64
		if err = s.db.QueryRowContext(r.Context(), "SELECT COUNT(*) FROM `"+table+"` WHERE `isPublish`<>1 OR `isPublish` IS NULL").Scan(&count); err != nil {
			shared.WriteError(w, 503, "service unavailable")
			return
		}
		if count > 0 {
			pending[table] = count
		}
	}
	var publishedVersion, publishedAt string
	_ = s.db.QueryRowContext(r.Context(), `SELECT version,publishedAt FROM ManaContent WHERE singleton=1`).Scan(&publishedVersion, &publishedAt)
	shared.WriteJSON(w, 200, map[string]any{"events": items, "pending": pending, "published_version": publishedVersion, "published_at": publishedAt})
}

func (s *Handler) updatePlan(w http.ResponseWriter, r *http.Request) {
	var plan struct {
		Price        int64 `json:"price"`
		DurationDays int64 `json:"duration_days"`
		Enabled      bool  `json:"enabled"`
	}
	if json.NewDecoder(http.MaxBytesReader(w, r.Body, 4096)).Decode(&plan) != nil || plan.Price < 0 || plan.Price > 1_000_000_000_000 || plan.DurationDays < 1 || plan.DurationDays > 3650 {
		shared.WriteError(w, 400, "invalid plan")
		return
	}
	enabled := 0
	if plan.Enabled {
		enabled = 1
	}
	if _, err := s.db.ExecContext(r.Context(), `UPDATE AppPlan SET price=?,durationDays=?,enabled=? WHERE id=1`, plan.Price, plan.DurationDays, enabled); err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	shared.WriteJSON(w, 200, map[string]string{"status": "success"})
}

func (s *Handler) uploadMedia(w http.ResponseWriter, r *http.Request) {
	r.Body = http.MaxBytesReader(w, r.Body, 15<<20)
	file, _, err := r.FormFile("file")
	if err != nil {
		shared.WriteError(w, 400, "image file required")
		return
	}
	defer file.Close()
	data, err := io.ReadAll(io.LimitReader(file, (15<<20)+1))
	if err != nil || len(data) == 0 || len(data) > 15<<20 {
		shared.WriteError(w, 413, "image is too large")
		return
	}
	mimeType := http.DetectContentType(data)
	extension := map[string]string{"image/jpeg": ".jpg", "image/png": ".png"}[mimeType]
	if extension == "" {
		shared.WriteError(w, 415, "only JPEG and PNG images are supported")
		return
	}
	configuration, _, decodeErr := image.DecodeConfig(bytes.NewReader(data))
	if decodeErr != nil || configuration.Width < 1 || configuration.Height < 1 || int64(configuration.Width)*int64(configuration.Height) > 30_000_000 {
		shared.WriteError(w, 415, "invalid or oversized image")
		return
	}
	id := shared.RandomHex(16)
	name := id + extension
	dir := filepath.Join(s.cfg.DataDir, "media")
	if err = os.MkdirAll(dir, 0700); err != nil {
		shared.WriteError(w, 503, "media storage unavailable")
		return
	}
	temporary, err := os.CreateTemp(dir, ".upload-*")
	if err != nil {
		shared.WriteError(w, 503, "media storage unavailable")
		return
	}
	if _, err = temporary.Write(data); err == nil {
		err = temporary.Sync()
	}
	if closeErr := temporary.Close(); err == nil {
		err = closeErr
	}
	if err == nil {
		err = os.Rename(temporary.Name(), filepath.Join(dir, name))
	}
	if err != nil {
		_ = os.Remove(temporary.Name())
		shared.WriteError(w, 503, "media storage unavailable")
		return
	}
	hash := sha256.Sum256(data)
	_, err = s.db.ExecContext(r.Context(), `INSERT INTO MediaAssets(id,fileName,mimeType,sha256,size,createdAt) VALUES(?,?,?,?,?,?)`, id, name, mimeType, hex.EncodeToString(hash[:]), len(data), time.Now().UTC().Format("2006-01-02 15:04:05"))
	if err != nil {
		_ = os.Remove(filepath.Join(dir, name))
		shared.WriteError(w, 503, "media could not be registered")
		return
	}
	shared.WriteJSON(w, 201, map[string]any{"id": id, "url": strings.TrimRight(s.cfg.PublicAPIURL, "/") + "/v1/media/" + id, "sha256": hex.EncodeToString(hash[:]), "size": len(data), "type": mimeType})
}

func (s *Handler) adminMediaList(w http.ResponseWriter, r *http.Request) {
	rows, err := s.db.QueryContext(r.Context(), `SELECT id,fileName,mimeType,sha256,size,createdAt FROM MediaAssets ORDER BY createdAt DESC LIMIT 2000`)
	if err != nil {
		shared.WriteError(w, 503, "media list unavailable")
		return
	}
	defer rows.Close()
	type asset struct {
		ID        string `json:"id"`
		FileName  string `json:"file_name"`
		Type      string `json:"type"`
		SHA256    string `json:"sha256"`
		Size      int64  `json:"size"`
		CreatedAt string `json:"created_at"`
		URL       string `json:"url"`
	}
	items := make([]asset, 0)
	for rows.Next() {
		var item asset
		if err = rows.Scan(&item.ID, &item.FileName, &item.Type, &item.SHA256, &item.Size, &item.CreatedAt); err != nil {
			shared.WriteError(w, 503, "media list unavailable")
			return
		}
		item.URL = strings.TrimRight(s.cfg.PublicAPIURL, "/") + "/v1/media/" + item.ID
		items = append(items, item)
	}
	if err = rows.Err(); err != nil {
		shared.WriteError(w, 503, "media list unavailable")
		return
	}
	shared.WriteJSON(w, 200, items)
}
