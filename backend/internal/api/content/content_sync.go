package content

import (
	"encoding/base64"
	"encoding/json"
	"mana-app/backend/internal/api/shared"
	"net/http"
	"regexp"
)

func (s *Handler) manifest(w http.ResponseWriter, r *http.Request) {
	phone, ok := s.auth.Authorize(w, r)
	if !ok {
		return
	}
	if !s.auth.HasEntitlement(r, phone) {
		shared.WriteError(w, 403, "subscription required")
		return
	}
	var manifestJSON []byte
	if err := s.db.QueryRowContext(r.Context(), `SELECT manifestJson FROM ManaContent WHERE singleton=1`).Scan(&manifestJSON); err != nil {
		shared.WriteError(w, 503, "content unavailable")
		return
	}
	var manifest contentManifest
	if json.Unmarshal(manifestJSON, &manifest) != nil || manifest.Version == "" {
		shared.WriteError(w, 503, "content manifest unavailable")
		return
	}
	known := map[string]string{}
	if raw := r.URL.Query().Get("known"); raw != "" {
		if len(raw) > 65536 {
			shared.WriteError(w, 400, "manifest request too large")
			return
		}
		decoded, decodeErr := base64.RawURLEncoding.DecodeString(raw)
		if decodeErr != nil || json.Unmarshal(decoded, &known) != nil {
			shared.WriteError(w, 400, "invalid manifest request")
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
	shared.WriteJSON(w, 200, map[string]any{
		"version":     manifest.Version,
		"content":     manifest.Content,
		"content_url": manifest.Content.URL,
		"images":      images,
		"removed":     removed,
	})
}
