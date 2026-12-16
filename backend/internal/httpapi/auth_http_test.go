package httpapi

import (
	"context"
	"encoding/json"
	"net"
	"net/http"
	"net/http/httptest"
	"net/url"
	"os"
	"path/filepath"
	"strings"
	"testing"

	"mana-app/backend/internal/config"
	"mana-app/backend/internal/database"
)

func TestOTPHTTPCompatibilityAndSingleUse(t *testing.T) {
	db, err := database.Open(context.Background(), t.TempDir())
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	capture := filepath.Join(t.TempDir(), "sms.json")
	server := New(db, config.Config{
		Environment: "testing", SMSMode: "test", SMSTestCaptureFile: capture,
		OTPKey: strings.Repeat("a", 64),
	})
	post := func(path string, form url.Values, token string) *httptest.ResponseRecorder {
		t.Helper()
		req := httptest.NewRequest(http.MethodPost, path, strings.NewReader(form.Encode()))
		req = req.WithContext(context.WithValue(req.Context(), http.LocalAddrContextKey, &net.TCPAddr{IP: net.IPv4(127, 0, 0, 1), Port: 8080}))
		req.Header.Set("Content-Type", "application/x-www-form-urlencoded")
		if token != "" {
			req.Header.Set("Authorization", "Bearer "+token)
		}
		rec := httptest.NewRecorder()
		server.ServeHTTP(rec, req)
		return rec
	}
	login := "/products/teb-soozani/payamak/login.php"
	verify := "/products/teb-soozani/payamak/validation.php"
	invalid := post(login, url.Values{"number": {"bad"}}, "")
	if invalid.Code != 200 || !strings.Contains(invalid.Body.String(), "invalid number") {
		t.Fatalf("invalid number response: %d %s", invalid.Code, invalid.Body.String())
	}
	number := url.Values{"number": {"9120000000"}}
	if rec := post(login, number, ""); rec.Code != 200 {
		t.Fatalf("send: %d %s", rec.Code, rec.Body.String())
	}
	if rec := post(login, number, ""); rec.Code != 429 {
		t.Fatalf("cooldown: %d %s", rec.Code, rec.Body.String())
	}
	data, err := os.ReadFile(capture)
	if err != nil {
		t.Fatal(err)
	}
	var sms struct {
		Code string `json:"code"`
	}
	if json.Unmarshal(data, &sms) != nil || len(sms.Code) != 4 {
		t.Fatal("invalid captured SMS")
	}
	form := url.Values{"phone": {"9120000000"}, "code": {sms.Code}}
	if rec := post(verify, url.Values{"phone": {"9120000000"}, "code": {"0000"}}, ""); rec.Code != 401 {
		t.Fatalf("wrong code: %d %s", rec.Code, rec.Body.String())
	}
	rec := post(verify, form, "")
	var session struct {
		Token string `json:"access_token"`
	}
	if rec.Code != 200 || json.Unmarshal(rec.Body.Bytes(), &session) != nil || session.Token == "" {
		t.Fatalf("verify: %d %s", rec.Code, rec.Body.String())
	}
	if rec = post(verify, form, ""); rec.Code != 401 {
		t.Fatalf("reused OTP: %d %s", rec.Code, rec.Body.String())
	}
	if rec = post("/products/teb-soozani/auth/logout", nil, session.Token); rec.Code != 200 {
		t.Fatalf("logout: %d %s", rec.Code, rec.Body.String())
	}
	req := httptest.NewRequest(http.MethodGet, "/v1/access", nil)
	req.Header.Set("Authorization", "Bearer "+session.Token)
	rec = httptest.NewRecorder()
	server.ServeHTTP(rec, req)
	if rec.Code != 401 {
		t.Fatalf("revoked session: %d %s", rec.Code, rec.Body.String())
	}
}
