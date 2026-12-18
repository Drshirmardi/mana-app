package auth

import (
	"context"
	"crypto/hmac"
	"crypto/rand"
	"crypto/sha256"
	"database/sql"
	"encoding/hex"
	"encoding/json"
	"fmt"
	"io"
	"math/big"
	"net"
	"net/http"
	"os"
	"path/filepath"
	"regexp"
	"strings"
	"time"

	"mana-app/backend/internal/config"
	"mana-app/backend/internal/api/shared"
)

type Handler struct {
	db  *sql.DB
	cfg config.Config
}

func New(db *sql.DB, cfg config.Config) *Handler { return &Handler{db: db, cfg: cfg} }

func (h *Handler) RegisterRoutes(mux *http.ServeMux) {
	mux.HandleFunc("GET /products/teb-soozani/payamak/login.php", h.requestOTP)
	mux.HandleFunc("POST /products/teb-soozani/payamak/login.php", h.requestOTP)
	mux.HandleFunc("GET /products/teb-soozani/payamak/validation.php", h.verifyOTP)
	mux.HandleFunc("POST /products/teb-soozani/payamak/validation.php", h.verifyOTP)
	mux.HandleFunc("POST /products/teb-soozani/auth/logout", h.logout)
}

var phonePattern = regexp.MustCompile(`^9[0-9]{9}$`)

func (h *Handler) requestOTP(w http.ResponseWriter, r *http.Request) {
	if r.Method != http.MethodPost {
		shared.WriteError(w, 405, "invalid request")
		return
	}
	if err := r.ParseForm(); err != nil {
		shared.WriteError(w, 400, "invalid request")
		return
	}
	phone := strings.TrimSpace(r.FormValue("number"))
	if !phonePattern.MatchString(phone) {
		// The installed clients receive this validation error as JSON with
		// HTTP 200 from login.php.
		shared.WriteError(w, 200, "invalid number")
		return
	}
	if !h.validOTPKey() {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	if h.cfg.SMSMode != "test" && (h.cfg.SMSAPIKey == "" || h.cfg.SMSPatternCode == "" || h.cfg.SMSLineNumber == "" || !strings.HasPrefix(h.cfg.SMSAPIURL, "https://")) {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	now := time.Now().UTC()
	n, err := rand.Int(rand.Reader, big.NewInt(9000))
	if err != nil {
		shared.WriteError(w, 500, "server error")
		return
	}
	code := fmt.Sprintf("%04d", n.Int64()+1000)
	codeHash := otpHash(h.cfg.OTPKey, phone, code)
	tx, err := h.db.BeginTx(r.Context(), nil)
	if err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	defer tx.Rollback()
	var lastSent, window string
	var daily int
	err = tx.QueryRowContext(r.Context(), `SELECT lastSentAt,dailyWindowStartedAt,dailySendCount FROM AuthOtpChallenges WHERE phone=?`, phone).Scan(&lastSent, &window, &daily)
	if err == nil {
		last, _ := time.Parse("2006-01-02 15:04:05", lastSent)
		start, _ := time.Parse("2006-01-02 15:04:05", window)
		if now.Sub(last) < time.Minute {
			shared.WriteError(w, 429, "too many requests")
			return
		}
		if now.Sub(start) >= 24*time.Hour {
			daily = 0
			window = now.Format("2006-01-02 15:04:05")
		}
	} else if err == sql.ErrNoRows {
		window = now.Format("2006-01-02 15:04:05")
	} else {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	if daily >= 5 || !h.TakeRateLimit(r.Context(), tx, "ip:"+ClientIP(r), 30, time.Hour, now) {
		shared.WriteError(w, 429, "too many requests")
		return
	}
	stamp := now.Format("2006-01-02 15:04:05")
	_, err = tx.ExecContext(r.Context(), `INSERT INTO AuthOtpChallenges(phone,codeHash,createdAt,expiresAt,attempts,lastSentAt,dailyWindowStartedAt,dailySendCount) VALUES(?,?,?, ?,0,?,?,?) ON CONFLICT(phone) DO UPDATE SET codeHash=excluded.codeHash,createdAt=excluded.createdAt,expiresAt=excluded.expiresAt,attempts=0,lastSentAt=excluded.lastSentAt,dailyWindowStartedAt=excluded.dailyWindowStartedAt,dailySendCount=excluded.dailySendCount`, phone, codeHash, stamp, now.Add(2*time.Minute).Format("2006-01-02 15:04:05"), stamp, window, daily+1)
	if err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	if err = tx.Commit(); err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	if err = h.sendOTP(r.Context(), phone, code); err != nil {
		_, _ = h.db.ExecContext(r.Context(), `UPDATE AuthOtpChallenges SET expiresAt=?,attempts=5 WHERE phone=? AND codeHash=?`, stamp, phone, codeHash)
		shared.WriteError(w, 502, "sms error")
		return
	}
	shared.WriteJSON(w, 200, map[string]string{"status": "success", "message": "code sent"})
}

func (h *Handler) verifyOTP(w http.ResponseWriter, r *http.Request) {
	if !h.validOTPKey() {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	if r.Method != http.MethodPost {
		shared.WriteError(w, 405, "invalid request")
		return
	}
	if err := r.ParseForm(); err != nil {
		shared.WriteError(w, 400, "invalid request")
		return
	}
	phone, code := strings.TrimSpace(r.FormValue("phone")), strings.TrimSpace(r.FormValue("code"))
	if !phonePattern.MatchString(phone) || !regexp.MustCompile(`^[0-9]{4}$`).MatchString(code) {
		shared.WriteError(w, 400, "invalid code")
		return
	}
	wanted := otpHash(h.cfg.OTPKey, phone, code)
	tx, err := h.db.BeginTx(r.Context(), nil)
	if err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	defer tx.Rollback()
	var stored, expires string
	var attempts int
	err = tx.QueryRowContext(r.Context(), `SELECT codeHash,expiresAt,attempts FROM AuthOtpChallenges WHERE phone=?`, phone).Scan(&stored, &expires, &attempts)
	if err != nil && err != sql.ErrNoRows {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	deadline, _ := time.Parse("2006-01-02 15:04:05", expires)
	if err != nil || attempts >= 5 || !time.Now().UTC().Before(deadline) {
		shared.WriteError(w, 401, "invalid or expired code")
		return
	}
	if !hmac.Equal([]byte(stored), []byte(wanted)) {
		if _, err = tx.ExecContext(r.Context(), `UPDATE AuthOtpChallenges SET attempts=attempts+1 WHERE phone=?`, phone); err != nil {
			shared.WriteError(w, 503, "service unavailable")
			return
		}
		if err = tx.Commit(); err != nil {
			shared.WriteError(w, 503, "service unavailable")
			return
		}
		shared.WriteError(w, 401, "invalid or expired code")
		return
	}
	if _, err = tx.ExecContext(r.Context(), `DELETE FROM AuthOtpChallenges WHERE phone=?`, phone); err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	raw := make([]byte, 32)
	if _, err = rand.Read(raw); err != nil {
		shared.WriteError(w, 500, "server error")
		return
	}
	token := hex.EncodeToString(raw)
	now := time.Now().UTC()
	_, err = tx.ExecContext(r.Context(), `INSERT INTO ApiTokens(tokenHash,phone,createdAt,expiresAt,revokedAt) VALUES(?,?,?,?,NULL)`, shared.TokenHash(token), phone, now.Format("2006-01-02 15:04:05"), now.Add(30*24*time.Hour).Format("2006-01-02 15:04:05"))
	if err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	if err = tx.Commit(); err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	shared.WriteJSON(w, 200, map[string]any{"status": "success", "message": "authenticated", "access_token": token, "expires_in": 2592000})
}

func (h *Handler) ValidOTPKey() bool { return h.validOTPKey() }

func (h *Handler) validOTPKey() bool {
	if len(h.cfg.OTPKey) != 64 {
		return false
	}
	key, err := hex.DecodeString(h.cfg.OTPKey)
	return err == nil && len(key) == 32
}

// PHP hash_hmac receives the configured hexadecimal string as its key.
// Keep its bytes intact so challenges issued before cutover remain valid.
func otpHash(key, phone, code string) string {
	mac := hmac.New(sha256.New, []byte(key))
	_, _ = mac.Write([]byte(phone + ":" + code))
	return hex.EncodeToString(mac.Sum(nil))
}

func (h *Handler) logout(w http.ResponseWriter, r *http.Request) {
	token := shared.Bearer(r)
	if token == "" {
		shared.WriteError(w, 401, "unauthorized")
		return
	}
	_, err := h.db.ExecContext(r.Context(), `UPDATE ApiTokens SET revokedAt=? WHERE tokenHash=? AND revokedAt IS NULL`, time.Now().UTC().Format("2006-01-02 15:04:05"), shared.TokenHash(token))
	if err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	shared.WriteJSON(w, 200, map[string]string{"status": "success", "message": "logged out"})
}

func (h *Handler) TakeRateLimit(ctx context.Context, tx *sql.Tx, key string, limit int, span time.Duration, now time.Time) bool {
	hash := shared.TokenHash(key)
	stamp := now.Format("2006-01-02 15:04:05")
	var started string
	var count int
	err := tx.QueryRowContext(ctx, `SELECT windowStartedAt,requestCount FROM AuthRateLimits WHERE rateKey=?`, hash).Scan(&started, &count)
	if err == sql.ErrNoRows {
		_, err = tx.ExecContext(ctx, `INSERT INTO AuthRateLimits(rateKey,windowStartedAt,requestCount) VALUES(?,?,1)`, hash, stamp)
		return err == nil
	}
	if err != nil {
		return false
	}
	start, _ := time.Parse("2006-01-02 15:04:05", started)
	if now.Sub(start) >= span {
		_, err = tx.ExecContext(ctx, `UPDATE AuthRateLimits SET windowStartedAt=?,requestCount=1 WHERE rateKey=?`, stamp, hash)
		return err == nil
	}
	if count >= limit {
		return false
	}
	_, err = tx.ExecContext(ctx, `UPDATE AuthRateLimits SET requestCount=requestCount+1 WHERE rateKey=?`, hash)
	return err == nil
}

func (h *Handler) sendOTP(ctx context.Context, phone, code string) error {
	if h.cfg.SMSMode == "test" {
		if h.cfg.Environment != "testing" || h.cfg.SMSTestCaptureFile == "" || !isLoopback(ctx) {
			return fmt.Errorf("test SMS is disabled outside local testing")
		}
		if err := os.MkdirAll(filepath.Dir(h.cfg.SMSTestCaptureFile), 0700); err != nil {
			return err
		}
		body, _ := json.Marshal(map[string]string{"phone": phone, "code": code})
		return os.WriteFile(h.cfg.SMSTestCaptureFile, body, 0600)
	}
	payload, _ := json.Marshal(map[string]any{"code": h.cfg.SMSPatternCode, "attributes": map[string]string{"code": code}, "recipient": "0" + phone, "line_number": h.cfg.SMSLineNumber, "number_format": "english"})
	req, err := http.NewRequestWithContext(ctx, http.MethodPost, h.cfg.SMSAPIURL, strings.NewReader(string(payload)))
	if err != nil {
		return err
	}
	req.Header.Set("Api-Key", h.cfg.SMSAPIKey)
	req.Header.Set("Accept", "application/json")
	req.Header.Set("Content-Type", "application/json")
	client := http.Client{Timeout: 20 * time.Second, CheckRedirect: func(*http.Request, []*http.Request) error { return http.ErrUseLastResponse }}
	resp, err := client.Do(req)
	if err != nil {
		return err
	}
	defer resp.Body.Close()
	responseBody, readErr := io.ReadAll(io.LimitReader(resp.Body, 8193))
	var result struct {
		Status string `json:"status"`
	}
	if readErr != nil || len(responseBody) > 8192 || resp.StatusCode < 200 || resp.StatusCode >= 300 || json.Unmarshal(responseBody, &result) != nil || result.Status != "success" {
		return fmt.Errorf("SMS provider rejected request")
	}
	return nil
}

func ClientIP(r *http.Request) string {
	// The API container is private and receives requests only through Caddy,
	// which replaces untrusted X-Forwarded-For values before proxying. Prefer
	// the originating address there so IP-based OTP/admin limits don't collapse
	// every client behind Caddy into one bucket.
	for _, forwarded := range strings.Split(r.Header.Get("X-Forwarded-For"), ",") {
		if ip := net.ParseIP(strings.TrimSpace(forwarded)); ip != nil {
			return ip.String()
		}
	}
	host, _, err := net.SplitHostPort(r.RemoteAddr)
	if err != nil {
		if ip := net.ParseIP(r.RemoteAddr); ip != nil {
			return ip.String()
		}
		return "unknown"
	}
	if ip := net.ParseIP(host); ip != nil {
		return ip.String()
	}
	return "unknown"
}
func isLoopback(ctx context.Context) bool {
	addr, _ := ctx.Value(http.LocalAddrContextKey).(net.Addr)
	if addr == nil {
		return false
	}
	host, _, err := net.SplitHostPort(addr.String())
	if err != nil {
		return false
	}
	ip := net.ParseIP(host)
	return ip != nil && ip.IsLoopback()
}
