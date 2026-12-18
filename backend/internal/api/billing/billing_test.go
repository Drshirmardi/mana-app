package billing

import (
	"strings"
	"testing"

	"mana-app/backend/internal/config"
)

func TestValidCheckoutURL(t *testing.T) {
	validToken := "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"
	tests := []struct {
		name   string
		url    string
		origin string
		valid  bool
	}{
		{"gateway token", "https://drshirmardi.com/pay/checkout/" + validToken, "https://drshirmardi.com", true},
		{"wrong host", "https://evil.example/pay/checkout/" + validToken, "https://drshirmardi.com", false},
		{"short token", "https://drshirmardi.com/pay/checkout/0123456789abcdef0123456789abcdef", "https://drshirmardi.com", false},
		{"query string", "https://drshirmardi.com/pay/checkout/" + validToken + "?next=https://evil.example", "https://drshirmardi.com", false},
		{"userinfo", "https://drshirmardi.com@evil.example/pay/checkout/" + validToken, "https://drshirmardi.com", false},
		{"loopback test gateway", "http://localhost:8080/pay/checkout/" + validToken, "http://localhost:8080", true},
		{"remote http", "http://drshirmardi.com/pay/checkout/" + validToken, "http://drshirmardi.com", false},
	}
	for _, test := range tests {
		t.Run(test.name, func(t *testing.T) {
			if got := validCheckoutURL(test.url, "payment-id-is-not-the-url-token", test.origin); got != test.valid {
				t.Fatalf("validCheckoutURL() = %v, want %v", got, test.valid)
			}
		})
	}
}

func TestPaymentAmount(t *testing.T) {
	tests := []struct {
		price int64
		unit  string
		want  int64
		ok    bool
	}{
		{100, "IRR", 100, true},
		{100, "TOMAN", 1000, true},
		{0, "IRR", 0, false},
		{1, "UNKNOWN", 0, false},
		{int64(^uint64(0) >> 1), "TOMAN", 0, false},
	}
	for _, test := range tests {
		got, ok := paymentAmount(test.price, test.unit)
		if got != test.want || ok != test.ok {
			t.Errorf("paymentAmount(%d, %q) = (%d, %v), want (%d, %v)", test.price, test.unit, got, ok, test.want, test.ok)
		}
	}
}

func TestPaymentReadyValidatesProviderConfiguration(t *testing.T) {
	cfg := config.Config{
		Environment:           "production",
		PaymentEnabled:        true,
		GatewayAPIURL:         "https://gateway.example/pay/api/v1/payments",
		GatewayAPIKey:         strings.Repeat("a", 32),
		GatewayCheckoutOrigin: "https://checkout.example",
		GatewayWebhookSecret:  strings.Repeat("b", 32),
		PaymentReturnURL:      "https://api.mana-app.ir/products/teb-soozani/billing/return",
	}
	if !(&Handler{cfg: cfg}).paymentReady() {
		t.Fatal("valid production configuration was rejected")
	}
	cfg.GatewayAPIURL = "https://gateway.example/other/path"
	if (&Handler{cfg: cfg}).paymentReady() {
		t.Fatal("unexpected provider endpoint was accepted")
	}
	cfg.Environment = "testing"
	cfg.GatewayAPIURL = "http://127.0.0.1:8000/pay/api/v1/payments"
	cfg.GatewayCheckoutOrigin = "http://127.0.0.1:8000"
	if !(&Handler{cfg: cfg}).paymentReady() {
		t.Fatal("loopback HTTP gateway should be permitted in testing")
	}
}
