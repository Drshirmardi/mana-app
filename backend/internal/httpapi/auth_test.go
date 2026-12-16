package httpapi

import (
	"net/http/httptest"
	"testing"
)

func TestOTPHashMatchesPHPConfiguredStringKey(t *testing.T) {
	key := "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"
	const want = "3bb2fd3ca7565ca0d267af665b8b30e4aa3c80d87ff8f922ddddafc8a9a582bf"
	if got := otpHash(key, "9120000000", "1234"); got != want {
		t.Fatalf("OTP hash differs from PHP hash_hmac: %s", got)
	}
}

func TestClientIPUsesForwardedAddressAndValidatesIt(t *testing.T) {
	request := httptest.NewRequest("POST", "http://mana.local", nil)
	request.RemoteAddr = "172.20.0.4:54321"
	request.Header.Set("X-Forwarded-For", "203.0.113.17, 172.20.0.2")
	if got := clientIP(request); got != "203.0.113.17" {
		t.Fatalf("clientIP = %q, want first forwarded client address", got)
	}
	request.Header.Set("X-Forwarded-For", "not-an-ip")
	if got := clientIP(request); got != "172.20.0.4" {
		t.Fatalf("invalid forwarded address should fall back to the proxy peer, got %q", got)
	}
}
