package adminauth

import (
	"crypto/hmac"
	"crypto/sha256"
	"encoding/base64"
	"encoding/hex"
	"net/http"
	"strconv"
	"strings"
	"time"

	"golang.org/x/crypto/bcrypt"
	"mana-app/backend/internal/config"
)

func ValidSession(r *http.Request, cfg config.Config) (string, bool) {
	cookie, err := r.Cookie("mana_admin")
	if err != nil {
		return "", false
	}
	parts := strings.Split(cookie.Value, ".")
	if len(parts) != 2 {
		return "", false
	}
	payload, err := base64.RawURLEncoding.DecodeString(parts[0])
	if err != nil {
		return "", false
	}
	signature, err := base64.RawURLEncoding.DecodeString(parts[1])
	if err != nil {
		return "", false
	}
	key, err := hex.DecodeString(cfg.AdminSessionKey)
	if err != nil || len(key) != 32 {
		return "", false
	}
	mac := hmac.New(sha256.New, key)
	_, _ = mac.Write(payload)
	if !hmac.Equal(signature, mac.Sum(nil)) {
		return "", false
	}
	fields := strings.Split(string(payload), "|")
	if len(fields) != 3 || fields[0] == "" {
		return "", false
	}
	expires, err := strconv.ParseInt(fields[1], 10, 64)
	if err != nil || time.Now().Unix() >= expires || fields[0] != cfg.AdminUsername {
		return "", false
	}
	return fields[0], true
}

func CheckPassword(password, encoded string) bool {
	// PHP password_hash() emits $2y$ hashes; the y prefix uses the same bcrypt
	// algorithm as Go's supported 2a format.
	if strings.HasPrefix(encoded, "$2y$") {
		encoded = "$2a$" + strings.TrimPrefix(encoded, "$2y$")
	}
	cost, err := bcrypt.Cost([]byte(encoded))
	return err == nil && cost <= 14 && bcrypt.CompareHashAndPassword([]byte(encoded), []byte(password)) == nil
}

func IsAdmin(r *http.Request, cfg config.Config) bool {
	if username, valid := ValidSession(r, cfg); valid && username == cfg.AdminUsername {
		return true
	}
	username, password, ok := r.BasicAuth()
	return ok && username == cfg.AdminUsername && CheckPassword(password, cfg.AdminPasswordHash)
}
