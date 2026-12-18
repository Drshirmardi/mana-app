package ai

import (
	"context"
	"encoding/json"
	"fmt"
	"net/http"
	"net/http/httptest"
	"strings"
	"testing"
	"time"

	"mana-app/backend/internal/config"
	"mana-app/backend/internal/database"

	"mana-app/backend/internal/api/auth"
	"mana-app/backend/internal/api/shared"
)

func TestAIRateLimitUsesMigratedPHPWindow(t *testing.T) {
	ctx := context.Background()
	db, err := database.Open(ctx, t.TempDir())
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	phone := "9120000000"
	stamp := time.Now().UTC().Format("2006-01-02 15:04:05")
	if _, err := db.ExecContext(ctx, `INSERT INTO AuthRateLimits(rateKey,windowStartedAt,requestCount) VALUES(?,?,12)`, shared.TokenHash("ai-chat:"+phone), stamp); err != nil {
		t.Fatal(err)
	}
	if New(db, config.Config{}, auth.New(db, config.Config{})).TakeAIRateLimit(ctx, phone) {
		t.Fatal("migrated PHP rate-limit window was ignored")
	}
}

func TestAIChatProviderContractAndStream(t *testing.T) {
	type providerRequest struct {
		Messages []aiMessage `json:"messages"`
		Stream   bool        `json:"stream"`
	}
	requests := make(chan providerRequest, 4)
	upstream := httptest.NewTLSServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		var body providerRequest
		if err := json.NewDecoder(r.Body).Decode(&body); err != nil {
			t.Errorf("decode provider request: %v", err)
			http.Error(w, "invalid", 400)
			return
		}
		requests <- body
		if len(body.Messages) > 0 && strings.HasPrefix(body.Messages[0].Content, "You are the search-query planner") {
			_ = json.NewEncoder(w).Encode(map[string]any{"choices": []any{map[string]any{
				"message": map[string]string{"content": `{"kind":"chat","queries":[],"methods":[],"catalog":[],"image_queries":[]}`},
			}}})
		} else if body.Stream {
			w.Header().Set("Content-Type", "text/event-stream")
			_, _ = fmt.Fprint(w, "data: {\"choices\":[{\"delta\":{\"content\":\"پاسخ\"}}]}\n\ndata: [DONE]\n\n")
		} else {
			_ = json.NewEncoder(w).Encode(map[string]any{"choices": []any{map[string]any{
				"message": map[string]string{"content": "پاسخ"},
			}}})
		}
	}))
	defer upstream.Close()
	transport := http.DefaultTransport
	http.DefaultTransport = upstream.Client().Transport
	defer func() { http.DefaultTransport = transport }()

	db, err := database.Open(context.Background(), t.TempDir())
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	now := time.Now().UTC()
	stamp := now.Format("2006-01-02 15:04:05")
	token := "ai-contract-token"
	if _, err = db.Exec(`INSERT INTO ApiTokens(tokenHash,phone,createdAt,expiresAt) VALUES(?,?,?,?)`, shared.TokenHash(token), "09120000000", stamp, now.Add(time.Hour).Format("2006-01-02 15:04:05")); err != nil {
		t.Fatal(err)
	}
	if _, err = db.Exec(`INSERT INTO ManaContent(singleton,version,contentJson,publishedAt) VALUES(1,'v1',?,?)`, []byte(`{"methods":[]}`), stamp); err != nil {
		t.Fatal(err)
	}
	handler := NewHTTP(db, config.Config{AIAPIURL: upstream.URL, AIAPIKey: "test-key", AIModel: "test-model"})
	for _, stream := range []bool{false, true} {
		payload := fmt.Sprintf(`{"message":"سلام","history":[{"role":"assistant","content":"سابقه"},{"role":"system","content":"نامعتبر"}],"stream":%t}`, stream)
		req := httptest.NewRequest(http.MethodPost, "/products/teb-soozani/ai/chat.php", strings.NewReader(payload))
		req.Header.Set("Authorization", "Bearer "+token)
		rec := httptest.NewRecorder()
		handler.ServeHTTP(rec, req)
		if rec.Code != 200 || !strings.Contains(rec.Body.String(), "پاسخ") {
			t.Fatalf("stream=%v status=%d body=%s", stream, rec.Code, rec.Body.String())
		}
		if stream && (!strings.Contains(rec.Body.String(), "event: ready") || !strings.Contains(rec.Body.String(), "event: sources") || !strings.Contains(rec.Body.String(), "event: done")) {
			t.Fatalf("missing SSE events: %s", rec.Body.String())
		}
		<-requests // planner request
		answer := <-requests
		if len(answer.Messages) != 2 || answer.Messages[0].Role != "system" || answer.Messages[1].Role != "user" {
			t.Fatalf("unexpected answer roles: %#v", answer.Messages)
		}
		var content struct {
			History []aiMessage `json:"history"`
		}
		if err := json.Unmarshal([]byte(answer.Messages[1].Content), &content); err != nil || len(content.History) != 1 || content.History[0].Content != "سابقه" {
			t.Fatalf("history must remain bounded user data: %#v, %v", content.History, err)
		}
	}
}
