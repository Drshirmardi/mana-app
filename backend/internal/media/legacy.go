package media

import (
	"crypto/sha256"
	"encoding/hex"
	"net/url"
	"path/filepath"
	"regexp"
	"strings"
)

var legacyUploadURL = regexp.MustCompile(`(?i)https?://[^/]+/products/teb-soozani/upload/([^?"'<>\\\x00-\x1f]+)`)

// LegacyUploadID keeps old upload URLs stable while serving the file from the
// new media endpoint. The original filename is unique within the legacy upload
// directory and remains stable across migration reruns.
func LegacyUploadID(filename string) string {
	hash := sha256.Sum256([]byte("mana-legacy-upload:" + filename))
	return hex.EncodeToString(hash[:16])
}

func LegacyUploadReferences(data []byte) (map[string]string, error) {
	result := make(map[string]string)
	for _, match := range legacyUploadURL.FindAllSubmatch(data, -1) {
		filename := legacyFilename(match[1])
		if filename == "" || filepath.Base(filename) != filename || strings.ContainsAny(filename, `/\\`) {
			return nil, filepath.ErrBadPattern
		}
		result[filename] = LegacyUploadID(filename)
	}
	return result, nil
}

func RewriteLegacyUploadURLs(data []byte, publicURL string) ([]byte, error) {
	if _, err := LegacyUploadReferences(data); err != nil {
		return nil, err
	}
	return legacyUploadURL.ReplaceAllFunc(data, func(match []byte) []byte {
		parts := legacyUploadURL.FindSubmatch(match)
		filename := legacyFilename(parts[1])
		if filename == "" || filepath.Base(filename) != filename || strings.ContainsAny(filename, `/\\`) {
			return match
		}
		return []byte(strings.TrimRight(publicURL, "/") + "/v1/media/" + LegacyUploadID(filename))
	}), nil
}

func legacyFilename(raw []byte) string {
	rawName := strings.TrimRight(string(raw), " \t\r\n")
	filename, err := url.PathUnescape(rawName)
	if err != nil {
		return rawName
	}
	return filename
}
