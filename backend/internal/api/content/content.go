package content

import (
	"crypto/sha256"
	"database/sql"
	"encoding/base64"
	"encoding/hex"
	"encoding/json"
	"fmt"
	"mana-app/backend/internal/config"
	"mana-app/backend/internal/api/auth"
	"mana-app/backend/internal/api/shared"
	"net/http"
	"strings"
)

type Handler struct {
	db   *sql.DB
	cfg  config.Config
	auth *auth.Handler
}

func New(db *sql.DB, cfg config.Config, authorizer *auth.Handler) *Handler {
	return &Handler{db: db, cfg: cfg, auth: authorizer}
}

func (s *Handler) RegisterRoutes(mux *http.ServeMux) {
	mux.HandleFunc("GET /products/teb-soozani/data/showAll", s.content)
	mux.HandleFunc("POST /products/teb-soozani/data/showAll", s.content)
	mux.HandleFunc("GET /products/teb-soozani/data/showMethod/{id}", s.method)
	mux.HandleFunc("POST /products/teb-soozani/data/showMethod/{id}", s.method)
	mux.HandleFunc("GET /v1/content/catalog", s.content)
	mux.HandleFunc("GET /v1/content/manifest", s.manifest)
	mux.HandleFunc("GET /v1/content/download", s.content)
	mux.HandleFunc("GET /products/teb-soozani/category/showAll", s.categories)
	mux.HandleFunc("POST /products/teb-soozani/category/showAll", s.categories)
	mux.HandleFunc("POST /products/teb-soozani/pain/showPainsOfCategory", s.painsByCategory)
	mux.HandleFunc("GET /products/teb-soozani/media/serve/{id}", s.media)
	mux.HandleFunc("GET /v1/media/{id}", s.media)
	mux.HandleFunc("GET /products/teb-soozani/upload/{filename}", s.legacyUploadMedia)
}

func NewHTTP(db *sql.DB, cfg config.Config) http.Handler {
	mux := http.NewServeMux()
	New(db, cfg, auth.New(db, cfg)).RegisterRoutes(mux)
	return mux
}

func (s *Handler) content(w http.ResponseWriter, r *http.Request) {
	phone, ok := s.auth.Authorize(w, r)
	if !ok {
		return
	}
	catalog := r.URL.Query().Get("catalog") == "1" || r.URL.Path == "/v1/content/catalog"
	active := s.auth.HasEntitlement(r, phone)
	versionedDownload := r.URL.Path == "/v1/content/download"
	if versionedDownload && !active {
		shared.WriteError(w, 403, "subscription required")
		return
	}
	var body, compressed []byte
	var version string
	if err := s.db.QueryRowContext(r.Context(), `SELECT contentJson,contentGzip,version FROM ManaContent WHERE singleton=1`).Scan(&body, &compressed, &version); err != nil {
		shared.WriteError(w, 503, "content unavailable")
		return
	}
	if versionedDownload {
		if requested := r.URL.Query().Get("version"); requested != "" && requested != version {
			shared.WriteJSON(w, http.StatusConflict, map[string]string{"status": "stale_content_version", "current_version": version})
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
			shared.WriteError(w, 503, "content unavailable")
			return
		}
		markCatalogMethods(value)
		value = shared.RedactContent(value, false)
		body, _ = json.Marshal(value)
	} else if active {
		var value any
		if json.Unmarshal(body, &value) != nil {
			shared.WriteError(w, 503, "content unavailable")
			return
		}
		shared.UnlockContent(value)
		if strings.HasSuffix(r.URL.Path, "/data/showAll") {
			if root, ok := value.(map[string]any); ok {
				root["content_version"] = version
			}
		}
		body, _ = json.Marshal(value)
	} else {
		var value any
		if json.Unmarshal(body, &value) != nil {
			shared.WriteError(w, 503, "content unavailable")
			return
		}
		value = shared.RedactContent(value, false)
		body, _ = json.Marshal(value)
	}
	if !strings.HasPrefix(r.URL.Path, "/v1/") {
		rewritten, err := s.legacyMediaURLs(r.Context(), body)
		if err == nil {
			rewritten, err = s.signLegacyMediaURLs(r, rewritten, active)
		}
		if err != nil {
			shared.WriteError(w, 503, "content unavailable")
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

func (s *Handler) method(w http.ResponseWriter, r *http.Request) {
	phone, ok := s.auth.Authorize(w, r)
	if !ok {
		return
	}
	active := s.auth.HasEntitlement(r, phone)
	var body []byte
	if err := s.db.QueryRowContext(r.Context(), `SELECT contentJson FROM ManaContent WHERE singleton=1`).Scan(&body); err != nil {
		shared.WriteError(w, 503, "content unavailable")
		return
	}
	var content struct {
		Methods []json.RawMessage `json:"methods"`
	}
	if json.Unmarshal(body, &content) != nil {
		shared.WriteError(w, 503, "content unavailable")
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
				shared.WriteError(w, 503, "content unavailable")
				return
			}
			if active {
				shared.UnlockContent(value)
			} else {
				value = shared.RedactContent(value, false)
			}
			encoded, _ := json.Marshal(value)
			rewritten, err := s.legacyMediaURLs(r.Context(), encoded)
			if err == nil {
				rewritten, err = s.signLegacyMediaURLs(r, rewritten, active)
			}
			if err != nil {
				shared.WriteError(w, 503, "content unavailable")
				return
			}
			encoded = rewritten
			shared.WriteJSON(w, 200, map[string]any{"methods": []json.RawMessage{encoded}})
			return
		}
	}
	shared.WriteError(w, 404, "content not found")
}

func (s *Handler) categories(w http.ResponseWriter, r *http.Request) {
	phone, ok := s.auth.Authorize(w, r)
	if !ok {
		return
	}
	var body []byte
	if err := s.db.QueryRowContext(r.Context(), `SELECT contentJson FROM ManaContent WHERE singleton=1`).Scan(&body); err != nil {
		shared.WriteError(w, 503, "content unavailable")
		return
	}
	var content struct {
		Methods []map[string]json.RawMessage `json:"methods"`
	}
	if json.Unmarshal(body, &content) != nil {
		shared.WriteError(w, 503, "content unavailable")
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
	shared.WriteJSON(w, 200, []any{})
}

func (s *Handler) painsByCategory(w http.ResponseWriter, r *http.Request) {
	phone, ok := s.auth.Authorize(w, r)
	if !ok {
		return
	}
	if err := r.ParseForm(); err != nil {
		shared.WriteError(w, 400, "invalid request")
		return
	}
	var raw struct {
		CatID any `json:"catId"`
	}
	encoded := r.FormValue("data")
	if encoded != "" {
		decoded, err := base64.StdEncoding.DecodeString(encoded)
		if err != nil || json.Unmarshal(decoded, &raw) != nil {
			shared.WriteError(w, 400, "invalid request")
			return
		}
	} else {
		raw.CatID = r.FormValue("catId")
	}
	wanted := fmt.Sprint(raw.CatID)
	var body []byte
	if err := s.db.QueryRowContext(r.Context(), `SELECT contentJson FROM ManaContent WHERE singleton=1`).Scan(&body); err != nil {
		shared.WriteError(w, 503, "content unavailable")
		return
	}
	var content struct {
		Methods []map[string]json.RawMessage `json:"methods"`
	}
	if json.Unmarshal(body, &content) != nil {
		shared.WriteError(w, 503, "content unavailable")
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
	shared.WriteJSON(w, 200, []any{})
}

// MySQL snapshots may encode identifiers as either JSON strings or numbers.
func legacyJSONID(raw json.RawMessage) string {
	var id json.Number
	if json.Unmarshal(raw, &id) != nil {
		return ""
	}
	return id.String()
}

func (s *Handler) writeLegacyRows(w http.ResponseWriter, r *http.Request, rows []any, phone string, inheritedPremium bool) {
	active := s.auth.HasEntitlement(r, phone)
	if rows == nil {
		rows = []any{}
	}
	if active {
		shared.UnlockContent(rows)
	} else {
		rows = shared.RedactContent(rows, inheritedPremium).([]any)
	}
	encoded, err := json.Marshal(rows)
	if err != nil {
		shared.WriteError(w, 503, "content unavailable")
		return
	}
	rewritten, err := s.legacyMediaURLs(r.Context(), encoded)
	if err == nil {
		rewritten, err = s.signLegacyMediaURLs(r, rewritten, active)
	}
	if err != nil {
		shared.WriteError(w, 503, "content unavailable")
		return
	}
	shared.WriteJSON(w, 200, json.RawMessage(rewritten))
}

func rawPremium(raw json.RawMessage) bool {
	var value any
	return json.Unmarshal(raw, &value) == nil && rawPremiumValue(value)
}

func rawPremiumValue(value any) bool {
	return value == float64(1) || value == "1" || value == "true" || value == true
}
