package billing

import (
	"bytes"
	"context"
	"crypto/hmac"
	"crypto/sha256"
	"database/sql"
	"encoding/hex"
	"encoding/json"
	"errors"
	"html/template"
	"io"
	"mana-app/backend/internal/config"
	"mana-app/backend/internal/api/auth"
	"mana-app/backend/internal/api/shared"
	"net/http"
	"net/url"
	"regexp"
	"strconv"
	"strings"
	"time"
)

type Handler struct {
	db   *sql.DB
	cfg  config.Config
	auth *auth.Handler
}

func planRial(price int64, unit string) any {
	if amount, ok := paymentAmount(price, unit); ok {
		return amount
	}
	return nil
}

func New(db *sql.DB, cfg config.Config) *Handler {
	return &Handler{db: db, cfg: cfg, auth: auth.New(db, cfg)}
}

func NewHTTP(db *sql.DB, cfg config.Config) http.Handler {
	mux := http.NewServeMux()
	New(db, cfg).RegisterRoutes(mux)
	return mux
}

func (s *Handler) RegisterRoutes(mux *http.ServeMux) {
	mux.HandleFunc("GET /products/teb-soozani/billing/access", s.access)
	mux.HandleFunc("POST /products/teb-soozani/billing/checkout", s.checkout)
	mux.HandleFunc("POST /products/teb-soozani/billing/payment-status", s.paymentStatus)
	mux.HandleFunc("POST /products/teb-soozani/billing/gateway-webhook", s.gatewayWebhook)
	mux.HandleFunc("GET /products/teb-soozani/billing/return", s.paymentReturn)
	mux.HandleFunc("GET /v1/access", s.access)
	mux.HandleFunc("GET /products/teb-soozani/data/getConf", s.legacyPlan)
	mux.HandleFunc("POST /products/teb-soozani/data/getConf", s.legacyPlan)
}

func (s *Handler) legacyPlan(w http.ResponseWriter, r *http.Request) {
	var price, duration, enabled int64
	if err := s.db.QueryRowContext(r.Context(), `SELECT price,durationDays,enabled FROM AppPlan WHERE id=1`).Scan(&price, &duration, &enabled); err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	amount, payable := paymentAmount(price, s.cfg.PaymentPriceUnit)
	var amountRial any
	if payable {
		amountRial = amount
	}
	// mysqli returns numeric columns as strings in this legacy endpoint. Keep
	// that wire shape for installed clients that deserialize these fields as
	// strings, while the newer /billing/access endpoint uses typed values.
	shared.WriteJSON(w, 200, []map[string]any{{"price": strconv.FormatInt(price, 10), "durationDays": strconv.FormatInt(duration, 10), "enabled": strconv.FormatInt(enabled, 10), "priceUnit": strings.ToUpper(s.cfg.PaymentPriceUnit), "priceIrr": amountRial, "currency": "IRR", "checkoutEnabled": enabled == 1 && duration >= 1 && duration <= 3650 && payable && s.paymentReady()}})
}

func (s *Handler) access(w http.ResponseWriter, r *http.Request) {
	phone, ok := s.auth.Authorize(w, r)
	if !ok {
		return
	}
	var starts, expires string
	err := s.db.QueryRowContext(r.Context(), `SELECT startsAt,expiresAt FROM AppEntitlements WHERE phone=? AND startsAt<=strftime('%Y-%m-%d %H:%M:%S','now') AND expiresAt>strftime('%Y-%m-%d %H:%M:%S','now')`, phone).Scan(&starts, &expires)
	active := err == nil
	var price, duration, enabled int64
	if err = s.db.QueryRowContext(r.Context(), `SELECT price,durationDays,enabled FROM AppPlan WHERE id=1`).Scan(&price, &duration, &enabled); err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	_, payable := paymentAmount(price, s.cfg.PaymentPriceUnit)
	checkoutEnabled := enabled == 1 && duration >= 1 && duration <= 3650 && payable && s.paymentReady()
	var version, manifestVersion string
	_ = s.db.QueryRowContext(r.Context(), `SELECT version,manifestVersion FROM ManaContent WHERE singleton=1`).Scan(&version, &manifestVersion)
	var expiresToken string
	_ = s.db.QueryRowContext(r.Context(), `SELECT expiresAt FROM ApiTokens WHERE phone=? AND tokenHash=?`, phone, shared.TokenHash(shared.Bearer(r))).Scan(&expiresToken)
	shared.WriteJSON(w, 200, map[string]any{"status": "success", "active": active, "starts_at": shared.Nullable(active, starts), "expires_at": shared.Nullable(active, expires), "server_now": time.Now().UTC().Format("2006-01-02 15:04:05"), "token_expires_at": expiresToken, "content_version": version, "manifest_version": manifestVersion, "plan": map[string]any{"price": strconv.FormatInt(price, 10), "price_unit": s.cfg.PaymentPriceUnit, "price_irr": planRial(price, s.cfg.PaymentPriceUnit), "currency": "IRR", "duration_days": duration, "enabled": enabled == 1, "checkout_enabled": checkoutEnabled}})
}

var paymentIDPattern = regexp.MustCompile(`^[a-f0-9]{32}$`)
var paymentReferencePattern = regexp.MustCompile(`^mana-plan-[a-f0-9]{32}$`)
var requestKeyPattern = regexp.MustCompile(`^[A-Za-z0-9._:-]{16,128}$`)
var checkoutTokenPattern = regexp.MustCompile(`^/pay/checkout/[a-f0-9]{64}$`)

type gatewayPayment struct {
	ID                        string `json:"paymentId"`
	Reference                 string `json:"reference"`
	Amount                    int64  `json:"amount"`
	Currency                  string `json:"currency"`
	Status                    string `json:"status"`
	CheckoutURL               string `json:"checkoutUrl"`
	CheckoutReady             bool   `json:"checkoutReady"`
	ProviderResultCode        string `json:"providerResultCode"`
	FailureReason             string `json:"failureReason"`
	CancellationPending       bool   `json:"cancellationPending"`
	RetryRequiresConfirmation bool   `json:"retryRequiresConfirmation"`
}

type paymentOrder struct {
	ID, Reference, Phone, RequestKey, Currency, Status          string
	Amount, DurationDays                                        int64
	GatewayID, GatewayStatus, RetryOf, RetryRoot, FailureReason string
	DuplicateReview                                             string
}

func (s *Handler) checkout(w http.ResponseWriter, r *http.Request) {
	phone, ok := s.auth.Authorize(w, r)
	if !ok {
		return
	}
	requestKey := strings.TrimSpace(r.Header.Get("Idempotency-Key"))
	if !requestKeyPattern.MatchString(requestKey) {
		shared.WriteError(w, 400, "invalid checkout request")
		return
	}
	if !s.paymentConfigured() {
		shared.WriteError(w, 503, "purchases are temporarily unavailable")
		return
	}
	keyHash := shared.TokenHash(requestKey)
	var existing paymentOrder
	err := s.db.QueryRowContext(r.Context(), `SELECT o.orderId,o.reference,o.phone,o.requestKey,o.currency,o.status,o.amount,o.durationDays,COALESCE(o.gatewayPaymentId,''),COALESCE(o.gatewayStatus,''),COALESCE(o.retryOfOrderId,''),COALESCE(o.retryRootOrderId,''),COALESCE(o.failureReason,''),COALESCE(o.duplicateReviewAt,'') FROM ManaPaymentRequests q JOIN ManaPaymentOrders o ON o.orderId=q.orderId WHERE q.phone=? AND q.requestKey=?`, phone, keyHash).Scan(&existing.ID, &existing.Reference, &existing.Phone, &existing.RequestKey, &existing.Currency, &existing.Status, &existing.Amount, &existing.DurationDays, &existing.GatewayID, &existing.GatewayStatus, &existing.RetryOf, &existing.RetryRoot, &existing.FailureReason, &existing.DuplicateReview)
	if err == nil {
		s.respondOrder(w, r, existing)
		return
	}
	if err != sql.ErrNoRows {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	var retryOrderID string
	if retry := strings.TrimSpace(r.Header.Get("X-Retry-Order-Id")); retry != "" {
		if !paymentIDPattern.MatchString(retry) {
			shared.WriteError(w, 400, "invalid retry order")
			return
		}
		retryOrderID = retry
	}
	retryEligible := false
	if retryOrderID != "" {
		previous, err := s.loadOrder(r.Context(), retryOrderID, phone)
		if errors.Is(err, sql.ErrNoRows) {
			shared.WriteError(w, 404, "payment not found")
			return
		}
		if err != nil {
			shared.WriteError(w, 503, "service unavailable")
			return
		}
		if previous.Status == "REQUIRES_RECONCILIATION" && previous.GatewayID != "" {
			verified, status, verifyErr := s.gatewayRequest(r.Context(), http.MethodGet, previous.GatewayID, nil)
			if verifyErr == nil && status == http.StatusOK && s.validGatewayPayment(verified, previous) {
				if s.storeGatewayResult(r.Context(), previous, verified) == nil {
					retryEligible = verified.Status == "REQUIRES_RECONCILIATION" && verified.ProviderResultCode == "-1" && !verified.CheckoutReady && verified.RetryRequiresConfirmation && localPaymentStatus(verified.Status, previous.Status) == "REQUIRES_RECONCILIATION"
				}
			}
		}
	}
	tx, err := s.db.BeginTx(r.Context(), nil)
	if err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	defer tx.Rollback()
	// Another checkout may have committed the same key after the initial
	// lookup. Resolve it again under the write transaction before inserting.
	concurrent, lookupErr := scanOrder(tx.QueryRowContext(r.Context(), `SELECT o.orderId,o.reference,o.phone,o.requestKey,o.currency,o.status,o.amount,o.durationDays,COALESCE(o.gatewayPaymentId,''),COALESCE(o.gatewayStatus,''),COALESCE(o.retryOfOrderId,''),COALESCE(o.retryRootOrderId,''),COALESCE(o.failureReason,''),COALESCE(o.duplicateReviewAt,'') FROM ManaPaymentRequests q JOIN ManaPaymentOrders o ON o.orderId=q.orderId WHERE q.phone=? AND q.requestKey=?`, phone, keyHash))
	if lookupErr == nil {
		if err = tx.Commit(); err != nil {
			shared.WriteError(w, 503, "service unavailable")
			return
		}
		s.respondOrder(w, r, concurrent)
		return
	}
	if lookupErr != sql.ErrNoRows {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	var pending string
	_ = tx.QueryRowContext(r.Context(), `SELECT o.orderId FROM ManaPaymentOrders o WHERE o.phone=? AND o.status NOT IN ('PAID','FAILED') AND NOT EXISTS(SELECT 1 FROM ManaPaymentOrders n WHERE n.retryOfOrderId=o.orderId) AND NOT EXISTS(SELECT 1 FROM ManaPaymentOrders paid WHERE paid.phone=o.phone AND paid.status='PAID' AND (paid.orderId=COALESCE(o.retryRootOrderId,o.orderId) OR paid.retryRootOrderId=COALESCE(o.retryRootOrderId,o.orderId))) ORDER BY o.createdAt DESC LIMIT 1`, phone).Scan(&pending)
	if pending != "" && retryOrderID == "" {
		var pendingOrder paymentOrder
		err = tx.QueryRowContext(r.Context(), `SELECT orderId,reference,phone,requestKey,currency,status,amount,durationDays,COALESCE(gatewayPaymentId,''),COALESCE(gatewayStatus,''),COALESCE(retryOfOrderId,''),COALESCE(retryRootOrderId,''),COALESCE(failureReason,''),COALESCE(duplicateReviewAt,'') FROM ManaPaymentOrders WHERE orderId=? AND phone=?`, pending, phone).Scan(&pendingOrder.ID, &pendingOrder.Reference, &pendingOrder.Phone, &pendingOrder.RequestKey, &pendingOrder.Currency, &pendingOrder.Status, &pendingOrder.Amount, &pendingOrder.DurationDays, &pendingOrder.GatewayID, &pendingOrder.GatewayStatus, &pendingOrder.RetryOf, &pendingOrder.RetryRoot, &pendingOrder.FailureReason, &pendingOrder.DuplicateReview)
		if err != nil {
			shared.WriteError(w, 503, "service unavailable")
			return
		}
		if _, err = tx.ExecContext(r.Context(), `INSERT INTO ManaPaymentRequests(phone,requestKey,orderId) VALUES(?,?,?)`, phone, keyHash, pendingOrder.ID); err != nil {
			shared.WriteError(w, 503, "service unavailable")
			return
		}
		if err = tx.Commit(); err != nil {
			shared.WriteError(w, 503, "service unavailable")
			return
		}
		s.respondOrder(w, r, pendingOrder)
		return
	}
	root := ""
	if retryOrderID != "" {
		var previous paymentOrder
		err = tx.QueryRowContext(r.Context(), `SELECT orderId,reference,phone,requestKey,currency,status,amount,durationDays,COALESCE(gatewayPaymentId,''),COALESCE(gatewayStatus,''),COALESCE(retryOfOrderId,''),COALESCE(retryRootOrderId,''),COALESCE(failureReason,''),COALESCE(duplicateReviewAt,'') FROM ManaPaymentOrders WHERE orderId=? AND phone=?`, retryOrderID, phone).Scan(&previous.ID, &previous.Reference, &previous.Phone, &previous.RequestKey, &previous.Currency, &previous.Status, &previous.Amount, &previous.DurationDays, &previous.GatewayID, &previous.GatewayStatus, &previous.RetryOf, &previous.RetryRoot, &previous.FailureReason, &previous.DuplicateReview)
		if err != nil {
			shared.WriteError(w, 404, "payment not found")
			return
		}
		var replacement paymentOrder
		err = tx.QueryRowContext(r.Context(), `SELECT orderId,reference,phone,requestKey,currency,status,amount,durationDays,COALESCE(gatewayPaymentId,''),COALESCE(gatewayStatus,''),COALESCE(retryOfOrderId,''),COALESCE(retryRootOrderId,''),COALESCE(failureReason,''),COALESCE(duplicateReviewAt,'') FROM ManaPaymentOrders WHERE retryOfOrderId=? AND phone=?`, retryOrderID, phone).Scan(&replacement.ID, &replacement.Reference, &replacement.Phone, &replacement.RequestKey, &replacement.Currency, &replacement.Status, &replacement.Amount, &replacement.DurationDays, &replacement.GatewayID, &replacement.GatewayStatus, &replacement.RetryOf, &replacement.RetryRoot, &replacement.FailureReason, &replacement.DuplicateReview)
		if err == nil {
			if _, err = tx.ExecContext(r.Context(), `INSERT INTO ManaPaymentRequests(phone,requestKey,orderId) VALUES(?,?,?)`, phone, keyHash, replacement.ID); err != nil {
				shared.WriteError(w, 503, "service unavailable")
				return
			}
			if err = tx.Commit(); err != nil {
				shared.WriteError(w, 503, "service unavailable")
				return
			}
			s.respondOrder(w, r, replacement)
			return
		}
		if err != sql.ErrNoRows {
			shared.WriteError(w, 503, "service unavailable")
			return
		}
		// A retry may replace only the currently pending attempt. If another
		// attempt is pending, reuse it unless the requested order has settled.
		if pending != "" && pending != previous.ID && previous.Status != "PAID" && previous.Status != "FAILED" {
			pendingOrder, lookupErr := scanOrder(tx.QueryRowContext(r.Context(), `SELECT orderId,reference,phone,requestKey,currency,status,amount,durationDays,COALESCE(gatewayPaymentId,''),COALESCE(gatewayStatus,''),COALESCE(retryOfOrderId,''),COALESCE(retryRootOrderId,''),COALESCE(failureReason,''),COALESCE(duplicateReviewAt,'') FROM ManaPaymentOrders WHERE orderId=? AND phone=?`, pending, phone))
			if lookupErr != nil {
				shared.WriteError(w, 503, "service unavailable")
				return
			}
			if _, err = tx.ExecContext(r.Context(), `INSERT INTO ManaPaymentRequests(phone,requestKey,orderId) VALUES(?,?,?)`, phone, keyHash, pendingOrder.ID); err != nil {
				shared.WriteError(w, 503, "service unavailable")
				return
			}
			if err = tx.Commit(); err != nil {
				shared.WriteError(w, 503, "service unavailable")
				return
			}
			s.respondOrder(w, r, pendingOrder)
			return
		}
		if previous.Status != "REQUIRES_RECONCILIATION" || previous.GatewayID == "" || !retryEligible {
			if _, err = tx.ExecContext(r.Context(), `INSERT INTO ManaPaymentRequests(phone,requestKey,orderId) VALUES(?,?,?)`, phone, keyHash, previous.ID); err != nil {
				shared.WriteError(w, 503, "service unavailable")
				return
			}
			if err = tx.Commit(); err != nil {
				shared.WriteError(w, 503, "service unavailable")
				return
			}
			s.respondOrder(w, r, previous)
			return
		}
		root = previous.RetryRoot
		if root == "" {
			root = previous.ID
		}
		var fulfilled int
		if err = tx.QueryRowContext(r.Context(), `SELECT EXISTS(SELECT 1 FROM ManaPaymentOrders WHERE phone=? AND status='PAID' AND orderId<>? AND (orderId=? OR retryRootOrderId=?))`, phone, previous.ID, root, root).Scan(&fulfilled); err != nil {
			shared.WriteError(w, 503, "service unavailable")
			return
		}
		if fulfilled != 0 {
			if _, err = tx.ExecContext(r.Context(), `INSERT INTO ManaPaymentRequests(phone,requestKey,orderId) VALUES(?,?,?)`, phone, keyHash, previous.ID); err != nil {
				shared.WriteError(w, 503, "service unavailable")
				return
			}
			if err = tx.Commit(); err != nil {
				shared.WriteError(w, 503, "service unavailable")
				return
			}
			s.respondOrder(w, r, previous)
			return
		}
	}
	var price, duration, enabled int64
	if !s.cfg.PaymentEnabled {
		shared.WriteError(w, 503, "purchases are temporarily unavailable")
		return
	}
	if err = tx.QueryRowContext(r.Context(), `SELECT price,durationDays,enabled FROM AppPlan WHERE id=1`).Scan(&price, &duration, &enabled); err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	amount, ok := paymentAmount(price, s.cfg.PaymentPriceUnit)
	if !ok || enabled != 1 || duration < 1 || duration > 3650 {
		shared.WriteError(w, 409, "plan is unavailable")
		return
	}
	id := shared.RandomHex(16)
	reference := "mana-plan-" + shared.RandomHex(16)
	now := time.Now().UTC().Format("2006-01-02 15:04:05")
	createBody, _ := json.Marshal(map[string]any{"reference": reference, "amount": amount, "description": "اشتراک برنامهٔ مانا", "returnUrl": strings.TrimRight(s.cfg.PaymentReturnURL, "/") + "?reference=" + url.QueryEscape(reference)})
	_, err = tx.ExecContext(r.Context(), `INSERT INTO ManaPaymentOrders(orderId,reference,phone,planId,requestKey,amount,currency,durationDays,status,gatewayCreateBody,retryOfOrderId,retryRootOrderId,createdAt,updatedAt) VALUES(?,?,?,1,?,?,'IRR',?,'CREATING',?,?,?,?,?)`, id, reference, phone, keyHash, amount, duration, createBody, shared.NullIfEmpty(retryOrderID), shared.NullIfEmpty(root), now, now)
	if err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	if _, err = tx.ExecContext(r.Context(), `INSERT INTO ManaPaymentRequests(phone,requestKey,orderId) VALUES(?,?,?)`, phone, keyHash, id); err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	if err = tx.Commit(); err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	order := paymentOrder{ID: id, Reference: reference, Phone: phone, RequestKey: keyHash, Currency: "IRR", Status: "CREATING", Amount: amount, DurationDays: duration, RetryOf: retryOrderID, RetryRoot: root}
	result, status, err := s.gatewayRequest(r.Context(), http.MethodPost, "", createBody)
	if status == http.StatusConflict || (err == nil && gatewaySuccessStatus(http.MethodPost, status) && !s.validGatewayPayment(result, order)) {
		_, _ = s.db.ExecContext(r.Context(), `UPDATE ManaPaymentOrders SET status='REQUIRES_RECONCILIATION',updatedAt=? WHERE orderId=?`, now, id)
		order.Status = "REQUIRES_RECONCILIATION"
		s.respondOrder(w, r, order)
		return
	}
	if err != nil || !gatewaySuccessStatus(http.MethodPost, status) {
		// Keep the durable create request in CREATING so a status check can retry
		// the same idempotent gateway request after a transient network failure.
		s.writeOrderResponseCode(w, http.StatusAccepted, order, nil)
		return
	}
	if err = s.storeGatewayResult(r.Context(), order, result); err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	order.GatewayID = result.ID
	order.GatewayStatus = result.Status
	order.Status = localPaymentStatus(result.Status, order.Status)
	s.writeOrderResponse(w, order, result)
}

func (s *Handler) paymentStatus(w http.ResponseWriter, r *http.Request) {
	phone, ok := s.auth.Authorize(w, r)
	if !ok {
		return
	}
	var request struct {
		OrderID string `json:"order_id"`
	}
	if json.NewDecoder(http.MaxBytesReader(w, r.Body, 4096)).Decode(&request) != nil || !paymentIDPattern.MatchString(request.OrderID) {
		shared.WriteError(w, 400, "invalid payment order")
		return
	}
	order, err := s.loadOrder(r.Context(), request.OrderID, phone)
	if errors.Is(err, sql.ErrNoRows) {
		shared.WriteError(w, 404, "payment not found")
		return
	}
	if err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	code, body := s.orderResponse(r, order)
	var starts, expires string
	activeErr := s.db.QueryRowContext(r.Context(), `SELECT startsAt,expiresAt FROM AppEntitlements WHERE phone=? AND startsAt<=strftime('%Y-%m-%d %H:%M:%S','now') AND expiresAt>strftime('%Y-%m-%d %H:%M:%S','now')`, phone).Scan(&starts, &expires)
	if activeErr != nil && activeErr != sql.ErrNoRows {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	active := activeErr == nil
	body["active"] = active
	body["starts_at"] = shared.Nullable(active, starts)
	body["expires_at"] = shared.Nullable(active, expires)
	body["server_now"] = time.Now().UTC().Format("2006-01-02 15:04:05")
	_, hasCheckoutURL := body["checkout_url"]
	body["checkout_ready"] = hasCheckoutURL && s.paymentReady()
	w.Header().Set("Cache-Control", "no-store")
	shared.WriteJSON(w, code, body)
}

func (s *Handler) respondOrder(w http.ResponseWriter, r *http.Request, order paymentOrder) {
	code, body := s.orderResponse(r, order)
	w.Header().Set("Cache-Control", "no-store")
	shared.WriteJSON(w, code, body)
}

func (s *Handler) orderResponse(r *http.Request, order paymentOrder) (int, map[string]any) {
	code := http.StatusOK
	var payment *gatewayPayment
	if order.Status != "PAID" && order.Status != "FAILED" {
		code = http.StatusAccepted
		var result gatewayPayment
		var status int
		var err error
		if order.GatewayID != "" {
			result, status, err = s.gatewayRequest(r.Context(), http.MethodGet, order.GatewayID, nil)
		} else if order.GatewayID == "" && order.Status != "REQUIRES_RECONCILIATION" {
			var create []byte
			_ = s.db.QueryRowContext(r.Context(), `SELECT gatewayCreateBody FROM ManaPaymentOrders WHERE orderId=?`, order.ID).Scan(&create)
			if len(create) > 0 && s.paymentConfigured() {
				result, status, err = s.gatewayRequest(r.Context(), http.MethodPost, "", create)
			} else if len(create) == 0 {
				order.Status = "REQUIRES_RECONCILIATION"
				_, _ = s.db.ExecContext(r.Context(), `UPDATE ManaPaymentOrders SET status='REQUIRES_RECONCILIATION',updatedAt=? WHERE orderId=? AND status NOT IN ('PAID','FAILED')`, time.Now().UTC().Format("2006-01-02 15:04:05"), order.ID)
			}
		}
		gatewayMethod := http.MethodGet
		if order.GatewayID == "" {
			gatewayMethod = http.MethodPost
		}
		if err == nil && gatewaySuccessStatus(gatewayMethod, status) && s.validGatewayPayment(result, order) {
			if s.storeGatewayResult(r.Context(), order, result) == nil {
				order.Status = localPaymentStatus(result.Status, order.Status)
				order.GatewayID = result.ID
				order.GatewayStatus = result.Status
				payment = &result
				if order.Status != "REQUIRES_RECONCILIATION" {
					code = http.StatusOK
				}
			}
		} else if status == http.StatusConflict || (err == nil && gatewaySuccessStatus(gatewayMethod, status) && !s.validGatewayPayment(result, order)) {
			_, _ = s.db.ExecContext(r.Context(), `UPDATE ManaPaymentOrders SET status='REQUIRES_RECONCILIATION',updatedAt=? WHERE orderId=? AND status NOT IN ('PAID','FAILED')`, time.Now().UTC().Format("2006-01-02 15:04:05"), order.ID)
			order.Status = "REQUIRES_RECONCILIATION"
		}
	}
	return code, s.orderResponseBody(order, payment)
}

func (s *Handler) writeOrderResponse(w http.ResponseWriter, order paymentOrder, payment gatewayPayment) {
	code := http.StatusOK
	if order.Status != "PAID" && order.Status != "FAILED" {
		code = http.StatusAccepted
	}
	s.writeOrderResponseCode(w, code, order, &payment)
}
func (s *Handler) writeOrderResponseCode(w http.ResponseWriter, code int, order paymentOrder, payment *gatewayPayment) {
	w.Header().Set("Cache-Control", "no-store")
	shared.WriteJSON(w, code, s.orderResponseBody(order, payment))
}

func (s *Handler) orderResponseBody(order paymentOrder, payment *gatewayPayment) map[string]any {
	link := ""
	retry := false
	cancellation := false
	reason := any(nil)
	if payment != nil {
		retry = payment.Status == "REQUIRES_RECONCILIATION" && payment.ProviderResultCode == "-1" && !payment.CheckoutReady && payment.RetryRequiresConfirmation && order.Status == "REQUIRES_RECONCILIATION"
		cancellation = payment.CancellationPending
		if s.cfg.PaymentEnabled && payment.CheckoutReady && order.Status != "PAID" && order.Status != "FAILED" && validCheckoutURL(payment.CheckoutURL, order.GatewayID, s.cfg.GatewayCheckoutOrigin) {
			link = payment.CheckoutURL
		}
	}
	if order.Status == "FAILED" && order.FailureReason != "" {
		reason = order.FailureReason
	}
	fulfilled := false
	root := order.RetryRoot
	if root == "" {
		root = order.ID
	}
	_ = s.db.QueryRow(`SELECT EXISTS(SELECT 1 FROM ManaPaymentOrders WHERE phone=? AND status='PAID' AND (orderId=? OR retryRootOrderId=?))`, order.Phone, root, root).Scan(&fulfilled)
	if order.Status == "PAID" {
		_ = s.db.QueryRow(`SELECT COALESCE(duplicateReviewAt,'') FROM ManaPaymentOrders WHERE orderId=?`, order.ID).Scan(&order.DuplicateReview)
	}
	body := map[string]any{"status": "success", "order_id": order.ID, "payment_status": order.Status, "failure_reason": reason, "cancellation_pending": cancellation, "retry_requires_confirmation": retry, "checkout_intent_fulfilled": fulfilled, "duplicate_payment_review": order.DuplicateReview != ""}
	if link != "" {
		body["checkout_url"] = link
	}
	return body
}

func (s *Handler) gatewayWebhook(w http.ResponseWriter, r *http.Request) {
	if !s.paymentConfigured() {
		shared.WriteError(w, 503, "payment verification unavailable")
		return
	}
	if r.Method != http.MethodPost || !strings.HasPrefix(strings.ToLower(r.Header.Get("Content-Type")), "application/json") {
		shared.WriteError(w, 415, "expected JSON")
		return
	}
	body, err := io.ReadAll(http.MaxBytesReader(w, r.Body, 16385))
	if err != nil || len(body) > 16384 {
		shared.WriteError(w, 400, "invalid webhook")
		return
	}
	timestamp := r.Header.Get("X-Payment-Timestamp")
	signature := strings.TrimPrefix(r.Header.Get("X-Payment-Signature"), "sha256=")
	if len(timestamp) != 10 || !validWebhookSignature(timestamp, signature, body, s.cfg.GatewayWebhookSecret) {
		shared.WriteError(w, 401, "invalid webhook signature")
		return
	}
	var event struct {
		ID        string `json:"id"`
		Type      string `json:"type"`
		Client    string `json:"client"`
		PaymentID string `json:"paymentId"`
		Reference string `json:"reference"`
		Amount    int64  `json:"amount"`
		Currency  string `json:"currency"`
		Status    string `json:"status"`
	}
	if json.Unmarshal(body, &event) != nil || event.Client != "mana" || !paymentIDPattern.MatchString(event.PaymentID) || !paymentReferencePattern.MatchString(event.Reference) || event.Amount <= 0 || event.Amount > 9007199254740991 || event.ID != event.PaymentID+"."+event.Status || event.Currency != "IRR" || !((event.Type == "payment.paid" && event.Status == "PAID") || (event.Type == "payment.failed" && event.Status == "FAILED")) {
		shared.WriteError(w, 400, "invalid webhook")
		return
	}
	var processed int
	if err = s.db.QueryRowContext(r.Context(), `SELECT EXISTS(SELECT 1 FROM ManaPaymentWebhookEvents WHERE eventId=? AND paymentId=? AND reference=? AND eventType=? AND processedAt IS NOT NULL)`, event.ID, event.PaymentID, event.Reference, event.Type).Scan(&processed); err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	if processed != 0 {
		w.WriteHeader(http.StatusOK)
		return
	}
	if _, err = s.db.ExecContext(r.Context(), `INSERT INTO ManaPaymentWebhookEvents(eventId,paymentId,reference,eventType,receivedAt) VALUES(?,?,?,?,?) ON CONFLICT(eventId) DO NOTHING`, event.ID, event.PaymentID, event.Reference, event.Type, time.Now().UTC().Format("2006-01-02 15:04:05")); err != nil {
		shared.WriteError(w, 503, "service unavailable")
		return
	}
	payment, status, err := s.gatewayRequest(r.Context(), http.MethodGet, event.PaymentID, nil)
	if err != nil || status != 200 || payment.ID != event.PaymentID || payment.Reference != event.Reference || payment.Amount != event.Amount || payment.Currency != "IRR" || payment.Status != event.Status {
		shared.WriteError(w, 503, "payment verification unavailable")
		return
	}
	order, err := s.loadOrderByReference(r.Context(), event.Reference)
	if err != nil || !s.validGatewayPayment(payment, order) {
		shared.WriteError(w, 503, "payment verification unavailable")
		return
	}
	if err = s.storeGatewayResult(r.Context(), order, payment); err != nil {
		shared.WriteError(w, 503, "payment settlement failed")
		return
	}
	_, _ = s.db.ExecContext(r.Context(), `UPDATE ManaPaymentWebhookEvents SET processedAt=? WHERE eventId=?`, time.Now().UTC().Format("2006-01-02 15:04:05"), event.ID)
	w.WriteHeader(http.StatusOK)
}

func (s *Handler) paymentReturn(w http.ResponseWriter, r *http.Request) {
	appURL := url.URL{Scheme: "https", Host: "www.mana-app.ir", Path: "/products/teb-soozani/billing/return"}
	if reference := strings.TrimSpace(r.URL.Query().Get("reference")); reference != "" && len(reference) <= 100 {
		query := url.Values{}
		query.Set("reference", reference)
		appURL.RawQuery = query.Encode()
	}
	fallback := appURL
	fallbackQuery := fallback.Query()
	fallbackQuery.Set("web_fallback", "1")
	fallback.RawQuery = fallbackQuery.Encode()
	intent := "intent://" + strings.TrimPrefix(appURL.String(), "https://") + "#Intent;scheme=https;package=ir.persiscode.subscribebazaar;S.browser_fallback_url=" + url.QueryEscape(fallback.String()) + ";end"
	w.Header().Set("Content-Type", "text/html; charset=utf-8")
	w.Header().Set("Cache-Control", "no-store")
	w.Header().Set("X-Content-Type-Options", "nosniff")
	_ = paymentReturnTemplate.Execute(w, struct {
		Intent, AppLink template.URL
		AutoOpen        bool
	}{template.URL(intent), template.URL(appURL.String()), r.URL.Query().Get("web_fallback") != "1"})
}

var paymentReturnTemplate = template.Must(template.New("payment-return").Parse(`<!doctype html><html lang="fa" dir="rtl"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>وضعیت پرداخت مانا</title><body style="font-family:Tahoma,sans-serif"><main><h1>بازگشت از پرداخت</h1><p>برای مشاهدهٔ نتیجه، وضعیت پرداخت را در برنامهٔ مانا بررسی کنید. فعال‌شدن اشتراک فقط پس از تأیید سرور انجام می‌شود.</p><p><a href="{{.Intent}}">بازگشت به برنامهٔ مانا</a></p><noscript><p><a href="{{.AppLink}}">ادامه در صفحهٔ مانا</a></p></noscript></main>{{if .AutoOpen}}<script>window.setTimeout(function(){window.location.href={{js .Intent}};},250);</script>{{end}}</body></html>`))

func (s *Handler) paymentReady() bool {
	return s.cfg.PaymentEnabled && s.paymentConfigured()
}

func (s *Handler) paymentConfigured() bool {
	if !validGatewaySecret(s.cfg.GatewayAPIKey) || !validGatewaySecret(s.cfg.GatewayWebhookSecret) || s.cfg.GatewayAPIKey == s.cfg.GatewayWebhookSecret {
		return false
	}
	api, err := url.Parse(s.cfg.GatewayAPIURL)
	if err != nil || api.Host == "" || api.User != nil || api.RawQuery != "" || api.Fragment != "" || strings.TrimRight(api.Path, "/") != "/pay/api/v1/payments" {
		return false
	}
	testingHTTP := s.cfg.Environment == "testing" && api.Scheme == "http" && isLoopbackHost(api.Hostname())
	if !s.cfg.AllowsGatewayURL(api) && !testingHTTP {
		return false
	}
	origin, err := url.Parse(s.cfg.GatewayCheckoutOrigin)
	if err != nil || origin.Host == "" || origin.User != nil || origin.RawQuery != "" || origin.Fragment != "" || (origin.Path != "" && origin.Path != "/") {
		return false
	}
	testingOriginHTTP := s.cfg.Environment == "testing" && origin.Scheme == "http" && isLoopbackHost(origin.Hostname())
	if origin.Scheme != "https" && !testingOriginHTTP {
		return false
	}
	returnURL, err := url.Parse(s.cfg.PaymentReturnURL)
	return err == nil && returnURL.Scheme == "https" && returnURL.Host != "" && returnURL.User == nil && returnURL.Path == "/products/teb-soozani/billing/return" && returnURL.RawQuery == "" && returnURL.Fragment == ""
}

func validGatewaySecret(value string) bool {
	if len(value) < 32 || len(value) > 256 {
		return false
	}
	for _, char := range value {
		if char < '!' || char > '~' {
			return false
		}
	}
	return !strings.HasPrefix(value, "REPLACE_WITH_")
}
func paymentAmount(price int64, unit string) (int64, bool) {
	if price <= 0 || price > 999_999_999_999_999 {
		return 0, false
	}
	if unit == "TOMAN" {
		if price > 900_719_925_474_099 {
			return 0, false
		}
		price *= 10
	} else if unit != "IRR" {
		return 0, false
	}
	if price > 9_007_199_254_740_991 {
		return 0, false
	}
	return price, true
}
func validCheckoutURL(raw, _ string, origin string) bool {
	u, err := url.Parse(raw)
	base, baseErr := url.Parse(origin)
	if err != nil || baseErr != nil || u.Host == "" || base.Host == "" || u.User != nil || base.User != nil || u.RawQuery != "" || u.Fragment != "" {
		return false
	}
	if !strings.EqualFold(u.Hostname(), base.Hostname()) || effectivePort(u) != effectivePort(base) || u.Scheme != base.Scheme {
		return false
	}
	if u.Scheme != "https" && !(u.Scheme == "http" && isLoopbackHost(u.Hostname())) {
		return false
	}
	return checkoutTokenPattern.MatchString(u.Path)
}

func gatewaySuccessStatus(method string, status int) bool {
	return status == http.StatusOK || (method == http.MethodPost && status == http.StatusCreated)
}

func effectivePort(u *url.URL) string {
	if port := u.Port(); port != "" {
		return port
	}
	if u.Scheme == "https" {
		return "443"
	}
	if u.Scheme == "http" {
		return "80"
	}
	return ""
}

func isLoopbackHost(host string) bool {
	return strings.EqualFold(host, "localhost") || host == "127.0.0.1" || host == "::1"
}
func validWebhookSignature(timestamp, signature string, body []byte, secret string) bool {
	if len(secret) < 32 || len(signature) != 64 {
		return false
	}
	unix, err := strconv.ParseInt(timestamp, 10, 64)
	delta := time.Now().Unix() - unix
	if err != nil || delta > 300 || delta < -300 {
		return false
	}
	mac := hmac.New(sha256.New, []byte(secret))
	_, _ = mac.Write([]byte(timestamp + "."))
	_, _ = mac.Write(body)
	expected, err := hex.DecodeString(signature)
	return err == nil && hmac.Equal(mac.Sum(nil), expected)
}

func (s *Handler) gatewayRequest(ctx context.Context, method, id string, body []byte) (gatewayPayment, int, error) {
	base, err := url.Parse(s.cfg.GatewayAPIURL)
	if err != nil {
		return gatewayPayment{}, 0, err
	}
	if !s.cfg.AllowsGatewayURL(base) && !(s.cfg.Environment == "testing" && base.Scheme == "http" && isLoopbackHost(base.Hostname())) {
		return gatewayPayment{}, 0, errors.New("gateway transport is not permitted")
	}
	base.Path = strings.TrimRight(base.Path, "/")
	if method == http.MethodGet {
		if !paymentIDPattern.MatchString(id) {
			return gatewayPayment{}, 0, errors.New("invalid gateway payment ID")
		}
		base.Path += "/" + id
	}
	var reader io.Reader
	if body != nil {
		reader = bytes.NewReader(body)
	}
	req, err := http.NewRequestWithContext(ctx, method, base.String(), reader)
	if err != nil {
		return gatewayPayment{}, 0, err
	}
	req.Header.Set("Authorization", "Bearer "+s.cfg.GatewayAPIKey)
	req.Header.Set("Accept", "application/json")
	req.Header.Set("Content-Type", "application/json")
	client := http.Client{Timeout: 15 * time.Second, CheckRedirect: func(*http.Request, []*http.Request) error { return http.ErrUseLastResponse }}
	resp, err := client.Do(req)
	if err != nil {
		return gatewayPayment{}, 0, err
	}
	defer resp.Body.Close()
	var result gatewayPayment
	if err = json.NewDecoder(io.LimitReader(resp.Body, 32769)).Decode(&result); err != nil {
		return result, resp.StatusCode, err
	}
	return result, resp.StatusCode, nil
}
func (s *Handler) validGatewayPayment(p gatewayPayment, o paymentOrder) bool {
	return paymentIDPattern.MatchString(p.ID) && p.Reference == o.Reference && p.Amount == o.Amount && p.Currency == "IRR" && shared.Contains([]string{"PENDING", "STARTING", "REDIRECT_READY", "REQUIRES_RECONCILIATION", "PAID", "FAILED"}, p.Status)
}
func localPaymentStatus(gateway, old string) string {
	if gateway == "PAID" || gateway == "FAILED" {
		return gateway
	}
	if old == "REQUIRES_RECONCILIATION" || gateway == "REQUIRES_RECONCILIATION" {
		return "REQUIRES_RECONCILIATION"
	}
	return "PENDING"
}

func (s *Handler) loadOrder(ctx context.Context, id, phone string) (paymentOrder, error) {
	return scanOrder(s.db.QueryRowContext(ctx, `SELECT orderId,reference,phone,requestKey,currency,status,amount,durationDays,COALESCE(gatewayPaymentId,''),COALESCE(gatewayStatus,''),COALESCE(retryOfOrderId,''),COALESCE(retryRootOrderId,''),COALESCE(failureReason,''),COALESCE(duplicateReviewAt,'') FROM ManaPaymentOrders WHERE orderId=? AND phone=?`, id, phone))
}
func (s *Handler) loadOrderByReference(ctx context.Context, reference string) (paymentOrder, error) {
	return scanOrder(s.db.QueryRowContext(ctx, `SELECT orderId,reference,phone,requestKey,currency,status,amount,durationDays,COALESCE(gatewayPaymentId,''),COALESCE(gatewayStatus,''),COALESCE(retryOfOrderId,''),COALESCE(retryRootOrderId,''),COALESCE(failureReason,''),COALESCE(duplicateReviewAt,'') FROM ManaPaymentOrders WHERE reference=?`, reference))
}
func scanOrder(row *sql.Row) (o paymentOrder, err error) {
	err = row.Scan(&o.ID, &o.Reference, &o.Phone, &o.RequestKey, &o.Currency, &o.Status, &o.Amount, &o.DurationDays, &o.GatewayID, &o.GatewayStatus, &o.RetryOf, &o.RetryRoot, &o.FailureReason, &o.DuplicateReview)
	return
}

func (s *Handler) storeGatewayResult(ctx context.Context, order paymentOrder, p gatewayPayment) error {
	tx, err := s.db.BeginTx(ctx, nil)
	if err != nil {
		return err
	}
	defer tx.Rollback()
	now := time.Now().UTC().Format("2006-01-02 15:04:05")
	var current string
	err = tx.QueryRowContext(ctx, `SELECT status FROM ManaPaymentOrders WHERE orderId=?`, order.ID).Scan(&current)
	if err != nil {
		return err
	}
	if current == "PAID" || current == "FAILED" {
		return tx.Commit()
	}
	if p.Status != "PAID" {
		reason := ""
		if p.FailureReason == "USER_CANCELLED" || p.FailureReason == "PAYMENT_EXPIRED" {
			reason = p.FailureReason
		}
		_, err = tx.ExecContext(ctx, `UPDATE ManaPaymentOrders SET gatewayPaymentId=?,gatewayStatus=?,status=?,failureReason=?,updatedAt=?,verifiedAt=CASE WHEN ? IN ('PAID','FAILED') THEN ? ELSE verifiedAt END WHERE orderId=?`, p.ID, p.Status, localPaymentStatus(p.Status, current), shared.NullIfEmpty(reason), now, p.Status, now, order.ID)
		if err != nil {
			return err
		}
		return tx.Commit()
	}
	var prior int
	err = tx.QueryRowContext(ctx, `SELECT EXISTS(SELECT 1 FROM ManaPaymentOrders WHERE phone=? AND status='PAID' AND orderId<>? AND (orderId=COALESCE(NULLIF(?,''),?) OR retryRootOrderId=COALESCE(NULLIF(?,''),?)))`, order.Phone, order.ID, order.RetryRoot, order.ID, order.RetryRoot, order.ID).Scan(&prior)
	if err != nil {
		return err
	}
	if prior == 0 {
		var starts, expires string
		err = tx.QueryRowContext(ctx, `SELECT startsAt,expiresAt FROM AppEntitlements WHERE phone=?`, order.Phone).Scan(&starts, &expires)
		today := time.Now().UTC()
		startAt := today
		endAt := today
		if err == nil {
			parsed, parseErr := time.Parse("2006-01-02 15:04:05", expires)
			if parseErr == nil && parsed.After(today) {
				if existingStart, startErr := time.Parse("2006-01-02 15:04:05", starts); startErr == nil {
					startAt = existingStart
				}
				endAt = parsed
			}
		}
		endAt = endAt.Add(time.Duration(order.DurationDays) * 24 * time.Hour)
		startValue := startAt.Format("2006-01-02 15:04:05")
		endValue := endAt.Format("2006-01-02 15:04:05")
		_, err = tx.ExecContext(ctx, `INSERT INTO AppEntitlements(phone,startsAt,expiresAt,updatedAt) VALUES(?,?,?,?) ON CONFLICT(phone) DO UPDATE SET startsAt=excluded.startsAt,expiresAt=excluded.expiresAt,updatedAt=excluded.updatedAt`, order.Phone, startValue, endValue, now)
		if err != nil {
			return err
		}
	}
	_, err = tx.ExecContext(ctx, `INSERT INTO PaymentTransactions(provider,providerTransactionId,phone,amount,status,createdAt,verifiedAt) VALUES('payment_gateway',?,?,?,?,?,?)`, p.ID, order.Phone, order.Amount, "PAID", now, now)
	if err != nil {
		return err
	}
	var dup any
	if prior == 1 {
		dup = now
	}
	_, err = tx.ExecContext(ctx, `UPDATE ManaPaymentOrders SET gatewayPaymentId=?,gatewayStatus='PAID',status='PAID',updatedAt=?,verifiedAt=?,duplicateReviewAt=? WHERE orderId=?`, p.ID, now, now, dup, order.ID)
	if err != nil {
		return err
	}
	return tx.Commit()
}

var _ = io.EOF
