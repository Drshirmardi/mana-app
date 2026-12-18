package content

import (
	"crypto/hmac"
	"crypto/sha256"
	"crypto/subtle"
	"encoding/hex"
	"mana-app/backend/internal/api/shared"
	"net/http"
	"regexp"
	"strconv"
	"strings"
	"time"
)

var legacyPrivateMediaURL = regexp.MustCompile(`https?://[^/]+/products/teb-soozani/media/serve/([a-f0-9]{32})`)

// Some installed clients load images without an Authorization header. Give
// each legacy image a token-bound capability. Its lifetime follows the token
// because older clients may retain the catalog across restarts. The media
// handler checks token revocation and current entitlement on every request.
func (s *Handler) signLegacyMediaURLs(r *http.Request, body []byte, active bool) ([]byte, error) {
	if !s.auth.ValidOTPKey() {
		return body, nil
	}
	token := shared.Bearer(r)
	if token == "" {
		return body, nil
	}
	tokenDigest := shared.TokenHash(token)
	var expiresAt string
	if err := s.db.QueryRowContext(r.Context(), `SELECT expiresAt FROM ApiTokens WHERE tokenHash=? AND revokedAt IS NULL`, tokenDigest).Scan(&expiresAt); err != nil {
		return nil, err
	}
	deadline, err := time.Parse("2006-01-02 15:04:05", expiresAt)
	if err != nil {
		return nil, err
	}
	expiry := strconv.FormatInt(deadline.Unix(), 10)
	publicIcons := map[string]bool{}
	if !active {
		rows, err := s.db.QueryContext(r.Context(), `SELECT mediaId FROM ManaPublicIcons`)
		if err != nil {
			return nil, err
		}
		defer rows.Close()
		for rows.Next() {
			var id string
			if err := rows.Scan(&id); err != nil {
				return nil, err
			}
			publicIcons[id] = true
		}
		if err := rows.Err(); err != nil {
			return nil, err
		}
	}
	signed := make(map[string]string)
	return legacyPrivateMediaURL.ReplaceAllFunc(body, func(match []byte) []byte {
		id := string(legacyPrivateMediaURL.FindSubmatch(match)[1])
		if !active && !publicIcons[id] {
			return match
		}
		signature, ok := signed[id]
		if !ok {
			signature = s.legacyMediaSignature(id, expiry, tokenDigest)
			signed[id] = signature
		}
		return []byte(string(match) + "?cap=" + expiry + "." + tokenDigest + "." + signature)
	}), nil
}

func (s *Handler) legacyMediaSignature(id, expiry, tokenDigest string) string {
	mac := hmac.New(sha256.New, []byte(s.cfg.OTPKey))
	_, _ = mac.Write([]byte("mana-legacy-media-v1\n" + id + "\n" + expiry + "\n" + tokenDigest))
	return hex.EncodeToString(mac.Sum(nil))
}

func (s *Handler) legacyMediaPhone(r *http.Request) (string, bool) {
	if !strings.HasPrefix(r.URL.Path, "/products/teb-soozani/media/serve/") || !s.auth.ValidOTPKey() {
		return "", false
	}
	parts := strings.Split(r.URL.Query().Get("cap"), ".")
	if len(parts) != 3 || len(parts[1]) != 64 || len(parts[2]) != 64 {
		return "", false
	}
	expires, err := strconv.ParseInt(parts[0], 10, 64)
	now := time.Now().Unix()
	if err != nil || expires <= now {
		return "", false
	}
	id := r.PathValue("id")
	expected := s.legacyMediaSignature(id, parts[0], parts[1])
	if subtle.ConstantTimeCompare([]byte(expected), []byte(parts[2])) != 1 {
		return "", false
	}
	var phone string
	err = s.db.QueryRowContext(r.Context(), `SELECT phone FROM ApiTokens WHERE tokenHash=? AND revokedAt IS NULL AND expiresAt>strftime('%Y-%m-%d %H:%M:%S','now')`, parts[1]).Scan(&phone)
	return phone, err == nil
}
