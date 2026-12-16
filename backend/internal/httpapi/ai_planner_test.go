package httpapi

import (
	"context"
	"net/http"
	"net/http/httptest"
	"reflect"
	"strings"
	"testing"

	"mana-app/backend/internal/config"
)

func TestParseAIPlanCleansAndValidatesOutput(t *testing.T) {
	raw := "```json\n{\"kind\":\"mixed\",\"queries\":[\"  میگرن، مزمن! \",\"میگرن مزمن\"],\"methods\":[1,1,5],\"catalog\":[0,2],\"image_queries\":[\"تصویر میگرن\"]}\n```"
	plan, ok := parseAIPlan(raw)
	if !ok {
		t.Fatal("valid fenced planner response was rejected")
	}
	if plan.Queries[0] != "میگرن مزمن" || len(plan.Queries) != 1 || !reflect.DeepEqual(plan.Methods, []int{1, 5}) || !reflect.DeepEqual(plan.Catalog, []int{0, 2}) {
		t.Fatalf("planner response was not normalized: %#v", plan)
	}
}

func TestAIPlannerSeparatesProviderErrorsFromInvalidPlans(t *testing.T) {
	server := &Server{cfg: config.Config{AIAPIKey: "test-key", AIModel: "test-model"}}
	provider := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		w.Header().Set("Content-Type", "application/json")
		_, _ = w.Write([]byte(`{"choices":[{"message":{"content":"not json"}}]}`))
	}))
	defer provider.Close()
	if _, valid, err := server.planAIQuestion(context.Background(), provider.URL, "سؤال", nil); err != nil || valid {
		t.Fatalf("malformed planner content should degrade without a provider error: valid=%v err=%v", valid, err)
	}
	provider.Close()
	failureProvider := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, _ *http.Request) {
		http.Error(w, "provider failure", http.StatusBadGateway)
	}))
	defer failureProvider.Close()
	if _, _, err := server.planAIQuestion(context.Background(), failureProvider.URL, "سؤال", nil); err == nil {
		t.Fatal("non-2xx planner response must be reported as a provider error")
	}
}

func TestAIStreamErrorsFollowReadyEvent(t *testing.T) {
	response := httptest.NewRecorder()
	startAIStream(response)
	writeAIStreamError(response, "AI service is temporarily unavailable")
	if response.Code != http.StatusOK {
		t.Fatalf("stream error status = %d, want HTTP 200 after stream begins", response.Code)
	}
	body := response.Body.String()
	ready := strings.Index(body, "event: ready")
	errorEvent := strings.Index(body, "event: error")
	if ready < 0 || errorEvent <= ready {
		t.Fatalf("expected ready before error event, got %q", body)
	}
}

func TestAIStreamRejectsProviderErrorAfterText(t *testing.T) {
	stream := `data: {"choices":[{"delta":{"content":"partial"},"finish_reason":"stop"}]}
data: {"error":{"message":"provider failure"}}
data: [DONE]
`
	response := httptest.NewRecorder()
	startAIStream(response)
	(&Server{}).streamAIResponse(response, strings.NewReader(stream), nil)
	body := response.Body.String()
	if !strings.Contains(body, "event: error") || strings.Contains(body, "event: done") || strings.Contains(body, "event: sources") {
		t.Fatalf("provider error must not complete the stream: %s", body)
	}
}

func TestParseAIPlanRejectsInvalidAndUnsafeOutput(t *testing.T) {
	invalid := []string{
		`{"kind":"search","queries":null,"methods":[],"catalog":[],"image_queries":[]}`,
		`{"kind":"search","queries":["میگرن"],"methods":[6],"catalog":[],"image_queries":[]}`,
		`{"kind":"search","queries":[],"methods":[],"catalog":[],"image_queries":[]}`,
		`{"kind":"other","queries":[],"methods":[],"catalog":[],"image_queries":[]}`,
	}
	for _, raw := range invalid {
		if _, ok := parseAIPlan(raw); ok {
			t.Errorf("invalid planner result accepted: %s", raw)
		}
	}
	plan, ok := parseAIPlan(`{"kind":"safety","queries":["سوزن زدن"],"methods":[1],"catalog":[0],"image_queries":["نقطه"]}`)
	if !ok || len(plan.Queries) != 0 || len(plan.Catalog) != 0 || len(plan.ImageQueries) != 0 {
		t.Fatalf("unsafe plan retained content-search instructions: %#v, ok=%v", plan, ok)
	}
}
