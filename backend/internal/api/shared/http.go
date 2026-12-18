package shared

import (
	"crypto/sha256"
	"encoding/hex"
	"encoding/json"
	"net/http"
	"strings"
)

func Bearer(r *http.Request) string {
	v := r.Header.Get("Authorization")
	if len(v) < 8 || !strings.EqualFold(v[:7], "Bearer ") {
		return ""
	}
	return strings.TrimSpace(v[7:])
}

func TokenHash(token string) string {
	sum := sha256.Sum256([]byte(token))
	return hex.EncodeToString(sum[:])
}

func Nullable(ok bool, value string) any {
	if !ok {
		return nil
	}
	return value
}

func NullIfEmpty(value string) any {
	if value == "" {
		return nil
	}
	return value
}

func WriteJSON(w http.ResponseWriter, status int, value any) {
	w.Header().Set("Content-Type", "application/json; charset=utf-8")
	w.Header().Set("Cache-Control", "no-store")
	w.WriteHeader(status)
	_ = json.NewEncoder(w).Encode(value)
}

func WriteError(w http.ResponseWriter, status int, message string) {
	WriteJSON(w, status, map[string]string{"status": "fail", "message": message})
}

func Contains(items []string, want string) bool {
	for _, item := range items {
		if item == want {
			return true
		}
	}
	return false
}

func RedactContent(value any, inheritedPremium bool) any {
	switch node := value.(type) {
	case []any:
		for i := range node {
			node[i] = RedactContent(node[i], inheritedPremium)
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
			node[key] = RedactContent(child, premium)
		}
		return node
	default:
		return value
	}
}

func UnlockContent(value any) {
	switch node := value.(type) {
	case []any:
		for _, child := range node {
			UnlockContent(child)
		}
	case map[string]any:
		if _, ok := node["isPremium"]; ok {
			node["isPremium"] = 0
		}
		for _, child := range node {
			UnlockContent(child)
		}
	}
}

func rawPremiumValue(value any) bool {
	return value == float64(1) || value == "1" || value == "true" || value == true
}

var adminTableNames = []string{"Method", "Category", "Pain", "Psychotype", "PsychoPains", "Diverjent", "DiverjentPains", "ShortcutExtra", "ShortcutPains", "Disharmony", "Treatment"}

func AdminTableNames() []string {
	return append([]string(nil), adminTableNames...)
}

func AllowedContentTable(table string) bool {
	for _, candidate := range adminTableNames {
		if candidate == table {
			return true
		}
	}
	return false
}
