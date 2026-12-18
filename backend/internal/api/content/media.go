package content

import (
	"mana-app/backend/internal/api/adminauth"
	"mana-app/backend/internal/api/shared"
	medialib "mana-app/backend/internal/media"
	"net/http"
	"os"
	"path/filepath"
	"regexp"
	"strings"
	"time"
)

func (s *Handler) media(w http.ResponseWriter, r *http.Request) {
	admin := false
	if username, valid := adminauth.ValidSession(r, s.cfg); valid && username == s.cfg.AdminUsername {
		admin = true
	} else if username, password, ok := r.BasicAuth(); ok && username == s.cfg.AdminUsername && adminauth.CheckPassword(password, s.cfg.AdminPasswordHash) {
		admin = true
	}
	phone := ""
	if !admin {
		var ok bool
		if shared.Bearer(r) == "" {
			phone, ok = s.legacyMediaPhone(r)
		}
		if !ok && shared.Bearer(r) != "" {
			phone, ok = s.auth.Authorize(w, r)
		}
		if !ok {
			if shared.Bearer(r) == "" {
				shared.WriteError(w, 401, "unauthorized")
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
	if !admin && !s.auth.HasEntitlement(r, phone) && !s.auth.IsPublicMethodIcon(r.Context(), id) {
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

func (s *Handler) legacyUploadMedia(w http.ResponseWriter, r *http.Request) {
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
	if private && !s.auth.IsPublicMethodIcon(r.Context(), id) {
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
