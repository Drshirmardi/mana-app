package config

import (
	"encoding/hex"
	"fmt"
	"net"
	"net/url"
	"os"
	"path/filepath"
	"strconv"
	"strings"

	"golang.org/x/crypto/bcrypt"
)

type Config struct {
	Environment           string
	ListenAddr            string
	DataDir               string
	MediaSourceDir        string
	LegacyUploadDir       string
	ContentSnapshotPath   string
	PublicAPIURL          string
	OTPKey                string
	AdminUsername         string
	AdminPasswordHash     string
	AdminSessionKey       string
	SMSMode               string
	SMSAPIURL             string
	SMSAPIKey             string
	SMSPatternCode        string
	SMSLineNumber         string
	SMSTestCaptureFile    string
	PaymentEnabled        bool
	PaymentPriceUnit      string
	GatewayAPIURL         string
	GatewayAllowHTTP      bool
	GatewayAPIKey         string
	GatewayCheckoutOrigin string
	GatewayWebhookSecret  string
	PaymentReturnURL      string
	AIAPIURL              string
	AIAPIKey              string
	AIModel               string
	AIPlannerModel        string
}

func Load() (Config, error) {
	cfg := Config{
		Environment:           value("MANA_ENVIRONMENT", "production"),
		ListenAddr:            value("MANA_LISTEN_ADDR", ":8080"),
		DataDir:               value("MANA_DATA_DIR", "./data"),
		MediaSourceDir:        os.Getenv("MANA_MEDIA_SOURCE_DIR"),
		LegacyUploadDir:       os.Getenv("MANA_LEGACY_UPLOAD_DIR"),
		ContentSnapshotPath:   os.Getenv("MANA_CONTENT_SNAPSHOT"),
		PublicAPIURL:          value("MANA_PUBLIC_API_URL", "http://localhost:8080"),
		OTPKey:                os.Getenv("MANA_OTP_HMAC_KEY"),
		AdminUsername:         os.Getenv("MANA_ADMIN_USERNAME"),
		AdminPasswordHash:     os.Getenv("MANA_ADMIN_PASSWORD_HASH"),
		AdminSessionKey:       os.Getenv("MANA_ADMIN_SESSION_KEY"),
		SMSMode:               value("MANA_SMS_MODE", "provider"),
		SMSAPIURL:             os.Getenv("MANA_SMS_API_URL"),
		SMSAPIKey:             os.Getenv("MANA_SMS_API_KEY"),
		SMSPatternCode:        os.Getenv("MANA_SMS_PATTERN_CODE"),
		SMSLineNumber:         os.Getenv("MANA_SMS_LINE_NUMBER"),
		SMSTestCaptureFile:    os.Getenv("MANA_SMS_TEST_CAPTURE_FILE"),
		PaymentPriceUnit:      strings.ToUpper(value("MANA_PAYMENT_PRICE_UNIT", "IRR")),
		GatewayAPIURL:         os.Getenv("MANA_GATEWAY_API_URL"),
		GatewayAPIKey:         os.Getenv("MANA_GATEWAY_API_KEY"),
		GatewayCheckoutOrigin: os.Getenv("MANA_GATEWAY_CHECKOUT_ORIGIN"),
		GatewayWebhookSecret:  os.Getenv("MANA_GATEWAY_WEBHOOK_SECRET"),
		PaymentReturnURL:      os.Getenv("MANA_PAYMENT_RETURN_URL"),
		AIAPIURL:              os.Getenv("MANA_AI_API_URL"),
		AIAPIKey:              os.Getenv("MANA_AI_API_KEY"),
		AIModel:               os.Getenv("MANA_AI_MODEL"),
		AIPlannerModel:        os.Getenv("MANA_AI_PLANNER_MODEL"),
	}
	var err error
	if cfg.AIPlannerModel == "" {
		cfg.AIPlannerModel = cfg.AIModel
	}
	cfg.PaymentEnabled, err = strconv.ParseBool(value("MANA_PAYMENT_ENABLED", "false"))
	if err != nil {
		return Config{}, fmt.Errorf("MANA_PAYMENT_ENABLED: %w", err)
	}
	cfg.GatewayAllowHTTP, err = strconv.ParseBool(value("MANA_GATEWAY_ALLOW_HTTP", "false"))
	if err != nil {
		return Config{}, fmt.Errorf("MANA_GATEWAY_ALLOW_HTTP: %w", err)
	}
	if cfg.DataDir, err = filepath.Abs(cfg.DataDir); err != nil {
		return Config{}, err
	}
	return cfg, nil
}

// ValidateProduction rejects incomplete credentials before the public API
// starts. Local and test environments remain configurable without production
// secrets.
func (cfg Config) ValidateProduction() error {
	switch cfg.Environment {
	case "development", "testing":
		return nil
	case "production":
		// Continue with the production checks.
	default:
		return fmt.Errorf("MANA_ENVIRONMENT must be production, development, or testing")
	}
	publicURL, err := url.Parse(cfg.PublicAPIURL)
	if err != nil || publicURL.Scheme != "https" || publicURL.Host == "" || publicURL.User != nil ||
		(publicURL.Path != "" && publicURL.Path != "/") || publicURL.RawQuery != "" || publicURL.Fragment != "" {
		return fmt.Errorf("MANA_PUBLIC_API_URL must be an HTTPS origin")
	}
	if key, decodeErr := hex.DecodeString(cfg.OTPKey); decodeErr != nil || len(key) != 32 || len(cfg.OTPKey) != 64 {
		return fmt.Errorf("MANA_OTP_HMAC_KEY must be 32 random bytes encoded as 64 hex characters")
	}
	if cfg.AdminUsername == "" {
		return fmt.Errorf("MANA_ADMIN_USERNAME is required in production")
	}
	passwordHash := strings.Replace(cfg.AdminPasswordHash, "$2y$", "$2a$", 1)
	if cost, hashErr := bcrypt.Cost([]byte(passwordHash)); hashErr != nil || cost > 14 {
		return fmt.Errorf("MANA_ADMIN_PASSWORD_HASH must be a valid bcrypt hash with cost 14 or lower")
	}
	if key, decodeErr := hex.DecodeString(cfg.AdminSessionKey); decodeErr != nil || len(key) != 32 || len(cfg.AdminSessionKey) != 64 {
		return fmt.Errorf("MANA_ADMIN_SESSION_KEY must be 32 random bytes encoded as 64 hex characters")
	}
	if cfg.SMSMode != "provider" || cfg.SMSAPIKey == "" || strings.HasPrefix(cfg.SMSAPIKey, "REPLACE_") ||
		cfg.SMSPatternCode == "" || cfg.SMSLineNumber == "" {
		return fmt.Errorf("production SMS provider credentials are incomplete")
	}
	smsURL, err := url.Parse(cfg.SMSAPIURL)
	if err != nil || smsURL.Scheme != "https" || smsURL.Host == "" || smsURL.User != nil {
		return fmt.Errorf("MANA_SMS_API_URL must be an HTTPS URL")
	}
	if cfg.PaymentEnabled && !validProductionPaymentConfig(cfg) {
		return fmt.Errorf("payment is enabled but gateway configuration is incomplete or invalid")
	}
	return nil
}

func validProductionPaymentConfig(cfg Config) bool {
	if len(cfg.GatewayAPIKey) < 32 || len(cfg.GatewayAPIKey) > 256 || len(cfg.GatewayWebhookSecret) < 32 || len(cfg.GatewayWebhookSecret) > 256 || cfg.GatewayAPIKey == cfg.GatewayWebhookSecret {
		return false
	}
	apiURL, err := url.Parse(cfg.GatewayAPIURL)
	if err != nil || !cfg.AllowsGatewayURL(apiURL) || apiURL.Host == "" || apiURL.User != nil || apiURL.RawQuery != "" || apiURL.Fragment != "" || strings.TrimRight(apiURL.Path, "/") != "/pay/api/v1/payments" {
		return false
	}
	origin, err := url.Parse(cfg.GatewayCheckoutOrigin)
	if err != nil || origin.Scheme != "https" || origin.Host == "" || origin.User != nil || (origin.Path != "" && origin.Path != "/") || origin.RawQuery != "" || origin.Fragment != "" {
		return false
	}
	return cfg.PaymentReturnURL == "https://"+publicHost(cfg.PublicAPIURL)+"/products/teb-soozani/billing/return" &&
		(cfg.PaymentPriceUnit == "IRR" || cfg.PaymentPriceUnit == "TOMAN")
}

// The existing gateway can be reached over an explicitly configured IP-only
// HTTP endpoint on a firewall-restricted network. HTTPS remains the default.
func (cfg Config) AllowsGatewayURL(u *url.URL) bool {
	if u == nil {
		return false
	}
	return u.Scheme == "https" || (cfg.GatewayAllowHTTP && u.Scheme == "http" && net.ParseIP(u.Hostname()) != nil)
}

func publicHost(raw string) string {
	u, _ := url.Parse(raw)
	if u == nil {
		return ""
	}
	return u.Host
}

func value(key, fallback string) string {
	if v := os.Getenv(key); v != "" {
		return v
	}
	return fallback
}
