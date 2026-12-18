package billing

import (
	"context"
	"crypto/hmac"
	"crypto/sha256"
	"database/sql"
	"encoding/hex"
	"encoding/json"
	"fmt"
	"net/http"
	"net/http/httptest"
	"path/filepath"
	"strings"
	"sync"
	"sync/atomic"
	"testing"
	"time"

	"mana-app/backend/internal/config"
	"mana-app/backend/internal/database"

	"mana-app/backend/internal/api/shared"
)

func openBillingTestDB(t *testing.T) *sql.DB {
	t.Helper()
	db, err := database.Open(context.Background(), filepath.Join(t.TempDir(), "data"))
	if err != nil {
		t.Fatal(err)
	}
	t.Cleanup(func() { _ = db.Close() })
	return db
}

func insertBillingTestOrder(t *testing.T, db *sql.DB, orderID, root, status, paymentID string, duration int64) paymentOrder {
	t.Helper()
	now := time.Now().UTC().Format("2006-01-02 15:04:05")
	reference := "mana-plan-" + orderID[:8]
	_, err := db.Exec(`INSERT INTO ManaPaymentOrders
		(orderId,reference,phone,planId,requestKey,amount,currency,durationDays,status,gatewayPaymentId,gatewayStatus,retryRootOrderId,createdAt,updatedAt)
		VALUES(?,?,?,1,?,100,'IRR',?,?,?,'PAID',?,?,?)`,
		orderID, reference, "09120000000", "request-"+orderID, duration, status, shared.NullIfEmpty(paymentID), shared.NullIfEmpty(root), now, now)
	if err != nil {
		t.Fatal(err)
	}
	return paymentOrder{ID: orderID, Reference: reference, Phone: "09120000000", Amount: 100, Currency: "IRR", DurationDays: duration, Status: status, RetryRoot: root}
}

func TestStoreGatewayResultPreservesStartWhenRenewing(t *testing.T) {
	db := openBillingTestDB(t)
	server := &Handler{db: db}
	orderID := "0123456789abcdef0123456789abcdef"
	order := insertBillingTestOrder(t, db, orderID, "", "PENDING", "", 365)
	now := time.Now().UTC()
	start := now.Add(-20 * 24 * time.Hour).Truncate(time.Second)
	expires := now.Add(30 * 24 * time.Hour).Truncate(time.Second)
	_, err := db.Exec(`INSERT INTO AppEntitlements(phone,startsAt,expiresAt,updatedAt) VALUES(?,?,?,?)`,
		order.Phone, start.Format("2006-01-02 15:04:05"), expires.Format("2006-01-02 15:04:05"), now.Format("2006-01-02 15:04:05"))
	if err != nil {
		t.Fatal(err)
	}
	payment := gatewayPayment{ID: "abcdef0123456789abcdef0123456789", Reference: order.Reference, Amount: order.Amount, Currency: "IRR", Status: "PAID"}
	if err = server.storeGatewayResult(context.Background(), order, payment); err != nil {
		t.Fatal(err)
	}
	var gotStart, gotExpires string
	if err = db.QueryRow(`SELECT startsAt,expiresAt FROM AppEntitlements WHERE phone=?`, order.Phone).Scan(&gotStart, &gotExpires); err != nil {
		t.Fatal(err)
	}
	if want := start.Format("2006-01-02 15:04:05"); gotStart != want {
		t.Fatalf("startsAt changed to %q, want %q", gotStart, want)
	}
	gotEnd, err := time.Parse("2006-01-02 15:04:05", gotExpires)
	if err != nil {
		t.Fatal(err)
	}
	wantEnd := expires.Add(365 * 24 * time.Hour)
	if delta := gotEnd.Sub(wantEnd); delta < -time.Second || delta > time.Second {
		t.Fatalf("expiresAt = %s, want about %s", gotEnd, wantEnd)
	}
}

func TestStoreGatewayResultDoesNotExtendRetryIntentTwice(t *testing.T) {
	db := openBillingTestDB(t)
	server := &Handler{db: db}
	rootID := "0123456789abcdef0123456789abcdef"
	rootOrder := insertBillingTestOrder(t, db, rootID, "", "PENDING", "", 365)
	firstPayment := gatewayPayment{ID: "11111111111111111111111111111111", Reference: rootOrder.Reference, Amount: 100, Currency: "IRR", Status: "PAID"}
	if err := server.storeGatewayResult(context.Background(), rootOrder, firstPayment); err != nil {
		t.Fatal(err)
	}
	var startsBefore, expiresBefore string
	if err := db.QueryRow(`SELECT startsAt,expiresAt FROM AppEntitlements WHERE phone=?`, rootOrder.Phone).Scan(&startsBefore, &expiresBefore); err != nil {
		t.Fatal(err)
	}
	retryID := "abcdefabcdefabcdefabcdefabcdefab"
	retryOrder := insertBillingTestOrder(t, db, retryID, rootID, "PENDING", "", 365)
	retryPayment := gatewayPayment{ID: "22222222222222222222222222222222", Reference: retryOrder.Reference, Amount: 100, Currency: "IRR", Status: "PAID"}
	if err := server.storeGatewayResult(context.Background(), retryOrder, retryPayment); err != nil {
		t.Fatal(err)
	}
	var startsAfter, expiresAfter, reviewAt string
	if err := db.QueryRow(`SELECT startsAt,expiresAt FROM AppEntitlements WHERE phone=?`, rootOrder.Phone).Scan(&startsAfter, &expiresAfter); err != nil {
		t.Fatal(err)
	}
	if err := db.QueryRow(`SELECT duplicateReviewAt FROM ManaPaymentOrders WHERE orderId=?`, retryID).Scan(&reviewAt); err != nil {
		t.Fatal(err)
	}
	if startsAfter != startsBefore || expiresAfter != expiresBefore || reviewAt == "" {
		t.Fatalf("retry duplicate must be recorded without extending entitlement: start %q -> %q, expiry %q -> %q, review %q", startsBefore, startsAfter, expiresBefore, expiresAfter, reviewAt)
	}
	var transactions int
	if err := db.QueryRow(`SELECT COUNT(*) FROM PaymentTransactions WHERE phone=? AND status='PAID'`, rootOrder.Phone).Scan(&transactions); err != nil {
		t.Fatal(err)
	}
	if transactions != 2 {
		t.Fatalf("got %d paid transactions, want both attempts to remain available for review", transactions)
	}
}

func TestCheckoutRecoveryAndDuplicateWebhook(t *testing.T) {
	db := openBillingTestDB(t)
	now := time.Now().UTC()
	stamp := now.Format("2006-01-02 15:04:05")
	token := "billing-test-token"
	if _, err := db.Exec("INSERT INTO ApiTokens(tokenHash,phone,createdAt,expiresAt) VALUES(?,?,?,?)", shared.TokenHash(token), "9120000000", stamp, now.Add(time.Hour).Format("2006-01-02 15:04:05")); err != nil {
		t.Fatal(err)
	}
	if _, err := db.Exec("UPDATE AppPlan SET price=100,durationDays=30,enabled=1 WHERE id=1"); err != nil {
		t.Fatal(err)
	}
	var offline atomic.Bool
	offline.Store(true)
	var mu sync.Mutex
	payments := map[string]gatewayPayment{}
	gateway := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		if offline.Load() {
			http.Error(w, "unavailable", 503)
			return
		}
		mu.Lock()
		defer mu.Unlock()
		if r.Method == http.MethodPost {
			var request struct {
				Reference string `json:"reference"`
				Amount    int64  `json:"amount"`
			}
			if json.NewDecoder(r.Body).Decode(&request) != nil {
				http.Error(w, "bad", 400)
				return
			}
			hash := sha256.Sum256([]byte(request.Reference))
			id := hex.EncodeToString(hash[:16])
			if _, ok := payments[id]; !ok {
				payments[id] = gatewayPayment{ID: id, Reference: request.Reference, Amount: request.Amount, Currency: "IRR", Status: "PENDING"}
			}
			w.WriteHeader(http.StatusCreated)
			_ = json.NewEncoder(w).Encode(payments[id])
			return
		}
		id := strings.TrimPrefix(r.URL.Path, "/pay/api/v1/payments/")
		p, ok := payments[id]
		if !ok {
			http.NotFound(w, r)
			return
		}
		_ = json.NewEncoder(w).Encode(p)
	}))
	defer gateway.Close()
	secret := strings.Repeat("w", 32)
	cfg := config.Config{Environment: "testing", PaymentEnabled: true, PaymentPriceUnit: "IRR", GatewayAPIURL: gateway.URL + "/pay/api/v1/payments", GatewayAPIKey: strings.Repeat("k", 32), GatewayCheckoutOrigin: "https://drshirmardi.com", GatewayWebhookSecret: secret, PaymentReturnURL: "https://api.mana-app.ir/products/teb-soozani/billing/return"}
	handler := NewHTTP(db, cfg)
	request := func(path, body string, headers map[string]string) *httptest.ResponseRecorder {
		r := httptest.NewRequest(http.MethodPost, path, strings.NewReader(body))
		r.Header.Set("Authorization", "Bearer "+token)
		for k, v := range headers {
			r.Header.Set(k, v)
		}
		w := httptest.NewRecorder()
		handler.ServeHTTP(w, r)
		return w
	}
	checkout := "/products/teb-soozani/billing/checkout"
	// Concurrent retries must converge to the same durable order even while
	// the gateway is unavailable.
	start := make(chan struct{})
	responses := make(chan *httptest.ResponseRecorder, 12)
	for i := 0; i < 12; i++ {
		go func() {
			<-start
			responses <- request(checkout, "", map[string]string{"Idempotency-Key": "test-request-key-123456"})
		}()
	}
	close(start)
	first := <-responses
	if first.Code != http.StatusAccepted {
		t.Fatalf("outage: %d %s", first.Code, first.Body.String())
	}
	var result struct {
		OrderID string `json:"order_id"`
	}
	if err := json.Unmarshal(first.Body.Bytes(), &result); err != nil || result.OrderID == "" {
		t.Fatal("missing order", err)
	}
	for i := 1; i < 12; i++ {
		w := <-responses
		var other struct {
			OrderID string `json:"order_id"`
		}
		if w.Code != http.StatusAccepted || json.Unmarshal(w.Body.Bytes(), &other) != nil || other.OrderID != result.OrderID {
			t.Fatalf("concurrent checkout: %d %s", w.Code, w.Body.String())
		}
	}
	// A new device or a lost client key must recover the same pending order.
	recovered := request(checkout, "", map[string]string{"Idempotency-Key": "another-request-key-123456"})
	var recoveredOrder struct {
		OrderID string `json:"order_id"`
	}
	if recovered.Code != http.StatusAccepted || json.Unmarshal(recovered.Body.Bytes(), &recoveredOrder) != nil || recoveredOrder.OrderID != result.OrderID {
		t.Fatalf("pending order recovery: %d %s", recovered.Code, recovered.Body.String())
	}
	offline.Store(false)
	// Disabling new purchases must still allow status recovery and settlement.
	cfg.PaymentEnabled = false
	handler = NewHTTP(db, cfg)
	status := request("/products/teb-soozani/billing/payment-status", fmt.Sprintf(`{"order_id":%q}`, result.OrderID), map[string]string{"Content-Type": "application/json"})
	if status.Code != 200 && status.Code != 202 {
		t.Fatalf("recovery: %d %s", status.Code, status.Body.String())
	}
	mu.Lock()
	var payment gatewayPayment
	for id, p := range payments {
		p.Status = "PAID"
		payments[id] = p
		payment = p
	}
	mu.Unlock()
	if payment.ID == "" {
		t.Fatal("gateway create was not recovered")
	}
	body, _ := json.Marshal(map[string]any{"id": payment.ID + ".PAID", "type": "payment.paid", "client": "mana", "paymentId": payment.ID, "reference": payment.Reference, "amount": payment.Amount, "currency": "IRR", "status": "PAID"})
	timestamp := fmt.Sprint(time.Now().Unix())
	mac := hmac.New(sha256.New, []byte(secret))
	mac.Write([]byte(timestamp + "."))
	mac.Write(body)
	headers := map[string]string{"Content-Type": "application/json", "X-Payment-Timestamp": timestamp, "X-Payment-Signature": hex.EncodeToString(mac.Sum(nil))}
	for i := 0; i < 2; i++ {
		w := request("/products/teb-soozani/billing/gateway-webhook", string(body), headers)
		if w.Code != 200 {
			t.Fatalf("webhook %d: %d %s", i, w.Code, w.Body.String())
		}
	}
	offline.Store(true)
	duplicate := request("/products/teb-soozani/billing/gateway-webhook", string(body), headers)
	if duplicate.Code != http.StatusOK {
		t.Fatalf("processed webhook during gateway outage: %d %s", duplicate.Code, duplicate.Body.String())
	}
	newCheckout := request(checkout, "", map[string]string{"Idempotency-Key": "new-after-paid-key-123456"})
	if newCheckout.Code != http.StatusServiceUnavailable {
		t.Fatalf("disabled new checkout: %d %s", newCheckout.Code, newCheckout.Body.String())
	}
	var transactions, events int
	if err := db.QueryRow("SELECT count(*) FROM PaymentTransactions").Scan(&transactions); err != nil {
		t.Fatal(err)
	}
	if err := db.QueryRow("SELECT count(*) FROM ManaPaymentWebhookEvents").Scan(&events); err != nil {
		t.Fatal(err)
	}
	if transactions != 1 || events != 1 {
		t.Fatalf("duplicate settlement: transactions=%d events=%d", transactions, events)
	}
}

func TestConfirmedRetryReplacesOnlyPendingAttempt(t *testing.T) {
	db := openBillingTestDB(t)
	now := time.Now().UTC()
	stamp := now.Format("2006-01-02 15:04:05")
	token := "retry-test-token"
	if _, err := db.Exec(`INSERT INTO ApiTokens(tokenHash,phone,createdAt,expiresAt) VALUES(?,?,?,?)`, shared.TokenHash(token), "09120000000", stamp, now.Add(time.Hour).Format("2006-01-02 15:04:05")); err != nil {
		t.Fatal(err)
	}
	if _, err := db.Exec(`UPDATE AppPlan SET price=100,durationDays=30,enabled=1 WHERE id=1`); err != nil {
		t.Fatal(err)
	}
	oldID := "0123456789abcdef0123456789abcdef"
	gatewayID := "11111111111111111111111111111111"
	old := insertBillingTestOrder(t, db, oldID, "", "REQUIRES_RECONCILIATION", gatewayID, 30)
	gateway := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		p := gatewayPayment{ID: gatewayID, Reference: old.Reference, Amount: 100, Currency: "IRR", Status: "REQUIRES_RECONCILIATION", ProviderResultCode: "-1", RetryRequiresConfirmation: true}
		if r.Method == http.MethodPost {
			var body struct {
				Reference string `json:"reference"`
			}
			if json.NewDecoder(r.Body).Decode(&body) != nil {
				http.Error(w, "invalid", 400)
				return
			}
			p = gatewayPayment{ID: "22222222222222222222222222222222", Reference: body.Reference, Amount: 100, Currency: "IRR", Status: "PENDING"}
			w.WriteHeader(http.StatusCreated)
		} else if !strings.HasSuffix(r.URL.Path, gatewayID) {
			p = gatewayPayment{ID: "22222222222222222222222222222222", Reference: "", Amount: 100, Currency: "IRR", Status: "PENDING"}
		}
		_ = json.NewEncoder(w).Encode(p)
	}))
	defer gateway.Close()
	cfg := config.Config{Environment: "testing", PaymentEnabled: true, PaymentPriceUnit: "IRR", GatewayAPIURL: gateway.URL + "/pay/api/v1/payments", GatewayAPIKey: strings.Repeat("k", 32), GatewayCheckoutOrigin: "https://drshirmardi.com", GatewayWebhookSecret: strings.Repeat("w", 32), PaymentReturnURL: "https://api.mana-app.ir/products/teb-soozani/billing/return"}
	handler := NewHTTP(db, cfg)
	req := httptest.NewRequest(http.MethodPost, "/products/teb-soozani/billing/checkout", nil)
	req.Header.Set("Authorization", "Bearer "+token)
	req.Header.Set("Idempotency-Key", "retry-request-key-123456")
	req.Header.Set("X-Retry-Order-Id", oldID)
	rec := httptest.NewRecorder()
	handler.ServeHTTP(rec, req)
	var replacement string
	if err := db.QueryRow(`SELECT orderId FROM ManaPaymentOrders WHERE retryOfOrderId=?`, oldID).Scan(&replacement); err != nil || replacement == "" {
		t.Fatalf("confirmed retry did not create replacement: HTTP %d %s, %v", rec.Code, rec.Body.String(), err)
	}
}
