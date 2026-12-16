package config

import (
	"strings"
	"testing"

	"golang.org/x/crypto/bcrypt"
)

func validProductionConfig(t *testing.T) Config {
	t.Helper()
	hash, err := bcrypt.GenerateFromPassword([]byte("test-password"), bcrypt.MinCost)
	if err != nil {
		t.Fatal(err)
	}
	return Config{
		Environment:           "production",
		PublicAPIURL:          "https://api.mana-app.ir",
		OTPKey:                strings.Repeat("a", 64),
		AdminUsername:         "operator",
		AdminPasswordHash:     string(hash),
		AdminSessionKey:       strings.Repeat("b", 64),
		SMSMode:               "provider",
		SMSAPIURL:             "https://sms.example.test/send",
		SMSAPIKey:             strings.Repeat("s", 32),
		SMSPatternCode:        "pattern",
		SMSLineNumber:         "300000000",
		PaymentPriceUnit:      "IRR",
		GatewayAPIURL:         "https://gateway.example.test/pay/api/v1/payments",
		GatewayAPIKey:         strings.Repeat("g", 32),
		GatewayCheckoutOrigin: "https://checkout.example.test",
		GatewayWebhookSecret:  strings.Repeat("w", 32),
		PaymentReturnURL:      "https://api.mana-app.ir/products/teb-soozani/billing/return",
	}
}

func TestValidateProductionRequiresCoreCredentials(t *testing.T) {
	cfg := validProductionConfig(t)
	if err := cfg.ValidateProduction(); err != nil {
		t.Fatalf("valid production configuration rejected: %v", err)
	}

	cfg.OTPKey = ""
	if err := cfg.ValidateProduction(); err == nil {
		t.Fatal("missing OTP key accepted in production")
	}
}

func TestValidateProductionAllowsPaymentToBeDisabled(t *testing.T) {
	cfg := validProductionConfig(t)
	cfg.PaymentEnabled = false
	cfg.GatewayAPIKey = ""
	cfg.GatewayWebhookSecret = ""
	if err := cfg.ValidateProduction(); err != nil {
		t.Fatalf("disabled payment should not require gateway credentials: %v", err)
	}
}

func TestValidateProductionRequiresValidGatewayWhenEnabled(t *testing.T) {
	cfg := validProductionConfig(t)
	cfg.PaymentEnabled = true
	if err := cfg.ValidateProduction(); err != nil {
		t.Fatalf("valid payment configuration rejected: %v", err)
	}
	cfg.GatewayWebhookSecret = cfg.GatewayAPIKey
	if err := cfg.ValidateProduction(); err == nil {
		t.Fatal("gateway and webhook secrets must be distinct")
	}
}

func TestValidateProductionSkipsNonProductionEnvironment(t *testing.T) {
	if err := (Config{Environment: "development"}).ValidateProduction(); err != nil {
		t.Fatalf("development config should not require production secrets: %v", err)
	}
}

func TestValidateProductionRejectsUnknownEnvironment(t *testing.T) {
	for _, environment := range []string{"", "prod", "Production", "producton"} {
		if err := (Config{Environment: environment}).ValidateProduction(); err == nil {
			t.Fatalf("unknown environment %q bypassed production validation", environment)
		}
	}
}

func TestExistingGatewayHTTPRequiresExplicitIPOptIn(t *testing.T) {
	cfg := validProductionConfig(t)
	cfg.PaymentEnabled = true
	cfg.GatewayAPIURL = "http://192.0.2.10:38473/pay/api/v1/payments"
	if cfg.ValidateProduction() == nil {
		t.Fatal("HTTP accepted without opt-in")
	}
	cfg.GatewayAllowHTTP = true
	if err := cfg.ValidateProduction(); err != nil {
		t.Fatalf("restricted IP gateway rejected: %v", err)
	}
	cfg.GatewayAPIURL = "http://gateway.example.test/pay/api/v1/payments"
	if cfg.ValidateProduction() == nil {
		t.Fatal("HTTP hostname accepted")
	}
}
