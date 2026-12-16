package httpapi

import "testing"

func TestDecodeStringArrayPreservesAlreadyDecodedImages(t *testing.T) {
	images := decodeStringArray(`["first.jpg","second.jpg"]`)
	for i := 0; i < 3; i++ {
		images = decodeStringArray(images)
	}
	if len(images) != 2 || images[0] != "first.jpg" || images[1] != "second.jpg" {
		t.Fatalf("shared parent lost images after repeated decoding: %#v", images)
	}
}
