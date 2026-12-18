package content

import (
	"bytes"
	"compress/gzip"
	"context"
	"crypto/sha256"
	"database/sql"
	"encoding/hex"
	"encoding/json"
	"strings"
)

// RebasePublishedMedia updates stored media URLs when the deployment URL changes.
func RebasePublishedMedia(ctx context.Context, db *sql.DB, publicURL string) error {
	var original []byte
	if err := db.QueryRowContext(ctx, `SELECT contentJson FROM ManaContent WHERE singleton=1`).Scan(&original); err != nil {
		if err == sql.ErrNoRows {
			return nil
		}
		return err
	}
	base := strings.TrimRight(publicURL, "/")
	rebased := contentMediaURL.ReplaceAllFunc(original, func(match []byte) []byte {
		parts := contentMediaURL.FindSubmatch(match)
		return []byte(base + "/v1/media/" + string(parts[1]))
	})
	if bytes.Equal(original, rebased) {
		return nil
	}
	var versionContent any
	if err := json.Unmarshal(rebased, &versionContent); err != nil {
		return err
	}
	if root, ok := versionContent.(map[string]any); ok {
		if methods, ok := root["methods"].([]any); ok {
			for _, item := range methods {
				if method, ok := item.(map[string]any); ok {
					delete(method, "date")
				}
			}
		}
	}
	canonical, err := json.Marshal(versionContent)
	if err != nil {
		return err
	}
	hash := sha256.Sum256(canonical)
	var compressed bytes.Buffer
	writer := gzip.NewWriter(&compressed)
	if _, err = writer.Write(rebased); err != nil {
		return err
	}
	if err = writer.Close(); err != nil {
		return err
	}
	_, err = db.ExecContext(ctx, `UPDATE ManaContent SET version=?,contentJson=?,contentGzip=?,manifestVersion='',manifestJson=X'' WHERE singleton=1`, hex.EncodeToString(hash[:]), rebased, compressed.Bytes())
	return err
}
