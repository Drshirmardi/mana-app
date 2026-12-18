package ai

import (
	"encoding/json"
	"reflect"
	"strings"
	"testing"
	"unicode/utf8"

	"mana-app/backend/internal/api/shared"
)

func TestAIContextRespectsEntitlementAndReturnsRequestedGallery(t *testing.T) {
	content := map[string]any{"methods": []any{map[string]any{
		"id": "1", "nameFa": "روش تانگ", "isPremium": 0,
		"tangCats": []any{
			map[string]any{"nameFa": "سردرد", "tangPains": []any{
				map[string]any{"titleFa": "میگرن", "descriptionFa": "توضیح رایگان درباره سردرد", "imagesUrl": []any{"https://api.mana-app.ir/v1/media/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"}},
				map[string]any{"titleFa": "درد مزمن", "isPremium": 1, "descriptionFa": "محتوای اختصاصی", "imagesUrl": []any{"https://api.mana-app.ir/v1/media/bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"}},
			}},
		},
	}}}
	encoded, _ := json.Marshal(content)
	var freeContent any
	_ = json.Unmarshal(encoded, &freeContent)
	freeContent = shared.RedactContent(freeContent, false)
	plan := aiPlan{Kind: "mixed", Queries: []string{"میگرن", "درد مزمن"}, ImageQueries: []string{"میگرن"}}
	freeRecords, _, freeGalleries, freeImageStatus := retrieveAIContext(freeContent, false, plan)
	if len(freeRecords) == 0 {
		t.Fatal("expected the published free migraine record")
	}
	for _, record := range aiSourceSummaries(freeRecords) {
		if summary, _ := record["summary"].(string); strings.Contains(summary, "محتوای اختصاصی") {
			t.Fatal("premium text was included for a free user")
		}
	}
	if len(freeGalleries) != 0 {
		t.Fatal("premium gallery was included for a free user")
	}
	if len(freeImageStatus) != 1 || freeImageStatus[0]["status"] != "subscription_required" {
		t.Fatal("requested image without entitlement must explain the subscription requirement")
	}

	encoded, _ = json.Marshal(content)
	var paidContent any
	_ = json.Unmarshal(encoded, &paidContent)
	shared.UnlockContent(paidContent)
	paidRecords, _, paidGalleries, paidImageStatus := retrieveAIContext(paidContent, true, plan)
	var foundFreeGallery, foundPremiumText bool
	for _, record := range append(aiSourceSummaries(paidRecords), paidGalleries...) {
		if images, ok := record["images"].([]string); ok && len(images) > 0 {
			foundFreeGallery = true
		}
		if summary, _ := record["summary"].(string); strings.Contains(summary, "محتوای اختصاصی") {
			foundPremiumText = true
		}
	}
	if !foundFreeGallery || !foundPremiumText || len(paidImageStatus) != 1 || paidImageStatus[0]["status"] != "available" {
		t.Fatalf("paid context missing available content or image status: records=%#v status=%#v", paidRecords, paidImageStatus)
	}
}

func TestAIContextRanksEachQueryAndReportsAmbiguousImageChoices(t *testing.T) {
	content := map[string]any{"methods": []any{map[string]any{
		"id": "1", "nameFa": "روش تانگ", "isPremium": 0,
		"tangCats": []any{
			map[string]any{"nameFa": "دسته یک", "tangPains": []any{
				map[string]any{"titleFa": "درد زانو", "descriptionFa": "درمان آموزشی", "imagesUrl": []any{"https://api.mana-app.ir/v1/media/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"}},
				map[string]any{"titleFa": "میگرن", "descriptionFa": "سردرد یک طرفه", "imagesUrl": []any{"https://api.mana-app.ir/v1/media/cccccccccccccccccccccccccccccccc"}},
			}},
			map[string]any{"nameFa": "دسته دو", "tangPains": []any{
				map[string]any{"titleFa": "درد زانو", "descriptionFa": "راهنمای آموزشی", "imagesUrl": []any{"https://api.mana-app.ir/v1/media/bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"}},
			}},
		},
	}}}
	plan := aiPlan{Kind: "mixed", Queries: []string{"درد زانو", "میگرن"}, ImageQueries: []string{"درد زانو"}}
	records, _, galleries, statuses := retrieveAIContext(content, true, plan)
	if len(records) < 2 || records[0]["title"] != "درد زانو" {
		t.Fatalf("query-specific ranking did not prioritize the first requested topic: %#v", records)
	}
	if len(galleries) != 0 || len(statuses) != 1 || statuses[0]["status"] != "ambiguous" {
		t.Fatalf("ambiguous image candidates should ask the user to choose: galleries=%#v statuses=%#v", galleries, statuses)
	}
}

func TestAIContextReadsAllFivePublishedMethodShapes(t *testing.T) {
	content := map[string]any{"methods": []any{
		map[string]any{"id": "1", "nameFa": "تانگ", "tangCats": []any{map[string]any{"nameFa": "دسته تانگ", "tangPains": []any{map[string]any{"titleFa": "سردرد", "descriptionFa": "شرح سردرد"}}}}},
		map[string]any{"id": "2", "nameFa": "سایکوتایپ", "psychotypeCats": []any{map[string]any{"nameFa": "دسته روان", "psychoPains": []any{map[string]any{"titleFa": "اضطراب", "signsFa": "نشانه اضطراب"}}}}},
		map[string]any{"id": "3", "nameFa": "واگرا", "diverjentPains": []any{map[string]any{"nameFa": "خستگی", "diverjentDetails": map[string]any{"sourceFa": "شرح خستگی"}}}},
		map[string]any{"id": "4", "nameFa": "شورتکات", "shortcutExtraPains": []any{map[string]any{"nameFa": "بی‌خوابی", "shortcutDetails": map[string]any{"masterPoint": map[string]any{"nameFa": "نقطه اصلی"}}}}},
		map[string]any{"id": "5", "nameFa": "ناهماهنگی", "disharmonyPains": []any{map[string]any{"nameFa": "تهوع", "publicSignsFa": "نشانه‌ها"}}},
	}}
	plan := aiPlan{Kind: "search", Methods: []int{1, 2, 3, 4, 5}, Queries: []string{"سردرد", "اضطراب", "خستگی", "بی خوابی", "تهوع"}}
	records, _, _, _ := retrieveAIContext(content, true, plan)
	found := map[string]bool{}
	for _, record := range records {
		found[record["title"].(string)] = true
	}
	for _, title := range []string{"سردرد", "اضطراب", "خستگی", "بی‌خوابی", "تهوع"} {
		if !found[title] {
			t.Errorf("AI lookup did not include a published record from the five-method catalog: %q, got %#v", title, records)
		}
	}
}

func TestAIContextUsesOnlyPublishedDetailFields(t *testing.T) {
	content := map[string]any{"methods": []any{map[string]any{
		"id": "1", "tangCats": []any{map[string]any{"nameFa": "دسته", "tangPains": []any{
			map[string]any{"titleFa": "سردرد", "descriptionFa": "شرح فارسی", "descriptionEn": "English secret", "titleEn": "Unrelated"},
			map[string]any{"titleFa": "درد مزمن", "descriptionEn": "English only"},
		}}},
	}}}
	records, _, _, _ := retrieveAIContext(content, true, aiPlan{Kind: "search", Queries: []string{"سردرد", "درد مزمن"}})
	if len(records) != 1 || records[0]["title"] != "سردرد" {
		t.Fatalf("expected only the record with a published detail: %#v", records)
	}
	details := records[0]["details"].(map[string]string)
	if len(details) != 1 || details["description"] != "شرح فارسی" {
		t.Fatalf("unexpected projected details: %#v", details)
	}
}

func TestAIHistoryIsBoundedAndKeepsChronologicalOrder(t *testing.T) {
	history := []aiMessage{
		{Role: "user", Content: "قدیمی"},
		{Role: "system", Content: "این نقش حذف شود"},
		{Role: "assistant", Content: strings.Repeat("الف", 12000)},
		{Role: "user", Content: strings.Repeat("ب", 12000)},
		{Role: "assistant", Content: strings.Repeat("ج", 12000)},
	}
	result := sanitizeAIHistory(history)
	if len(result) != 3 {
		t.Fatalf("history length = %d, want the newest three messages within the text budget", len(result))
	}
	if result[0].Role != "assistant" || result[1].Role != "user" || result[len(result)-1].Role != "assistant" {
		t.Fatalf("history order or role filtering changed: %#v", result)
	}
	characters := 0
	for _, item := range result {
		characters += utf8.RuneCountInString(item.Content)
	}
	if characters > 32000 {
		t.Fatalf("history has %d characters, limit is 32000", characters)
	}
}

func TestAISearchTokensNormalizePersianPlurals(t *testing.T) {
	tokens := aiSearchTokens("درمان بیماری‌ها و دردهای مزمن")
	want := []string{"درمان", "بیماری", "درد", "مزمن"}
	if !reflect.DeepEqual(tokens, want) {
		t.Fatalf("tokens = %#v, want %#v", tokens, want)
	}
}

func TestAICatalogPreservesSectionsAndEntitlement(t *testing.T) {
	methods := []map[string]any{
		{"id": "1", "nameFa": "تانگ", "isPremium": "1", "tangCats": []any{map[string]any{"nameFa": "دسته محرمانه"}}},
		{"id": "2", "nameFa": "سایکوتایپ", "isPremium": "0", "psychotypeCats": []any{map[string]any{"nameFa": "دسته عمومی"}}},
	}
	free := aiCatalog(methods, false, []int{0, 1, 2})
	if len(free) != 3 || free[0]["section"] != 0 || !strings.Contains(free[0]["content"].(string), "تانگ") ||
		strings.Contains(free[1]["content"].(string), "دسته محرمانه") || !strings.Contains(free[2]["content"].(string), "دسته عمومی") {
		t.Fatalf("unexpected free catalog: %#v", free)
	}
	paid := aiCatalog(methods, true, []int{1})
	if !strings.Contains(paid[0]["content"].(string), "دسته محرمانه") {
		t.Fatalf("paid catalog missing categories: %#v", paid)
	}
}
