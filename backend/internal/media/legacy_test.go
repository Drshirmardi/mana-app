package media

import "testing"

func TestLegacyUploadReferencesAndRewrite(t *testing.T) {
	input := []byte(`{"images":["https://www.mana-app.ir/products/teb-soozani/upload/ST36.jpg","https://mana-app.ir/products/teb-soozani/upload/%D8%A2%D8%B2%D9%85%D8%A7%DB%8C%D8%B4%20%D8%B3%D8%B1%D8%AF%D8%B1%D8%AF.png?size=large","https://mana-app.ir/products/teb-soozani/upload/1010.01 Zheng Hui.jpg"]}`)
	references, err := LegacyUploadReferences(input)
	if err != nil {
		t.Fatal(err)
	}
	if len(references) != 3 {
		t.Fatalf("expected three upload references, got %d", len(references))
	}
	if references["ST36.jpg"] != LegacyUploadID("ST36.jpg") {
		t.Fatal("legacy upload ID is not deterministic")
	}
	got, err := RewriteLegacyUploadURLs(input, "https://api.mana-app.ir/")
	if err != nil {
		t.Fatal(err)
	}
	if string(got) != `{"images":["https://api.mana-app.ir/v1/media/`+LegacyUploadID("ST36.jpg")+`","https://api.mana-app.ir/v1/media/`+LegacyUploadID("آزمایش سردرد.png")+`?size=large","https://api.mana-app.ir/v1/media/`+LegacyUploadID("1010.01 Zheng Hui.jpg")+`"]}` {
		t.Fatalf("unexpected rewritten snapshot: %s", got)
	}
}

func TestLegacyUploadPathTraversalIsRejected(t *testing.T) {
	if _, err := LegacyUploadReferences([]byte(`https://mana-app.ir/products/teb-soozani/upload/%2e%2e%2Fsecret.jpg`)); err == nil {
		t.Fatal("expected encoded path traversal to be rejected")
	}
}
