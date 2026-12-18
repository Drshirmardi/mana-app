package content

import (
	"context"
	"crypto/sha256"
	"database/sql"
	"encoding/hex"
	"encoding/json"
	"fmt"
	"io"
	"os"
	"path/filepath"
	"strings"
)

type contentArtifactQueryer interface {
	QueryContext(context.Context, string, ...any) (*sql.Rows, error)
	QueryRowContext(context.Context, string, ...any) *sql.Row
	ExecContext(context.Context, string, ...any) (sql.Result, error)
}

type contentManifest struct {
	Version string          `json:"version"`
	Content contentFileInfo `json:"content"`
	Images  []manifestImage `json:"images"`
}

type contentFileInfo struct {
	Version string `json:"version"`
	URL     string `json:"url"`
	SHA256  string `json:"sha256"`
	Size    int64  `json:"size"`
}

type manifestImage struct {
	ID       string `json:"id"`
	SHA256   string `json:"sha256"`
	Size     int64  `json:"size"`
	Type     string `json:"type"`
	fileName string `json:"-"`
}

func buildContentManifest(ctx context.Context, db contentArtifactQueryer, contentVersion string, contentJSON, compressed []byte) (contentManifest, []byte, error) {
	referenced := make(map[string]bool)
	for _, match := range contentMediaURL.FindAllSubmatch(contentJSON, -1) {
		referenced[string(match[1])] = true
	}
	rows, err := db.QueryContext(ctx, `SELECT id,sha256,size,mimeType,fileName FROM MediaAssets ORDER BY id`)
	if err != nil {
		return contentManifest{}, nil, err
	}
	defer rows.Close()
	images := make([]manifestImage, 0, len(referenced))
	for rows.Next() {
		var image manifestImage
		if err = rows.Scan(&image.ID, &image.SHA256, &image.Size, &image.Type, &image.fileName); err != nil {
			return contentManifest{}, nil, err
		}
		if referenced[image.ID] {
			images = append(images, image)
		}
	}
	if err = rows.Err(); err != nil {
		return contentManifest{}, nil, err
	}
	if len(images) != len(referenced) {
		found := make(map[string]bool, len(images))
		for _, image := range images {
			found[image.ID] = true
		}
		for id := range referenced {
			if !found[id] {
				return contentManifest{}, nil, fmt.Errorf("published content references unavailable media %s", id)
			}
		}
	}
	contentHash := sha256.Sum256(compressed)
	hash := sha256.New()
	_, _ = io.WriteString(hash, "mana-content-manifest-v1\n"+contentVersion+"\n"+hex.EncodeToString(contentHash[:])+"\n")
	for _, image := range images {
		_, _ = fmt.Fprintf(hash, "%s\t%s\t%d\t%s\n", image.ID, image.SHA256, image.Size, image.Type)
	}
	manifest := contentManifest{
		Version: hex.EncodeToString(hash.Sum(nil)),
		Content: contentFileInfo{
			Version: contentVersion,
			URL:     "/v1/content/download?version=" + contentVersion,
			SHA256:  hex.EncodeToString(contentHash[:]),
			Size:    int64(len(compressed)),
		},
		Images: images,
	}
	encoded, err := json.Marshal(manifest)
	return manifest, encoded, err
}

// EnsureContentArtifacts rebuilds the two small, operator-visible content
// artifacts from SQLite after startup, migration, or a successful publication.
// API responses continue to use SQLite as the source of truth.
func EnsureContentArtifacts(ctx context.Context, db *sql.DB, dataDir string) error {
	var contentJSON, compressed []byte
	var version string
	if err := db.QueryRowContext(ctx, `SELECT contentJson,contentGzip,version FROM ManaContent WHERE singleton=1`).Scan(&contentJSON, &compressed, &version); err != nil {
		if err == sql.ErrNoRows {
			return nil
		}
		return err
	}
	if len(compressed) == 0 {
		return fmt.Errorf("published content has no compressed snapshot")
	}
	return WriteContentArtifacts(ctx, db, dataDir, version, contentJSON, compressed)
}

func WriteContentArtifacts(ctx context.Context, db contentArtifactQueryer, dataDir, version string, contentJSON, compressed []byte) error {
	manifest, manifestJSON, err := buildContentManifest(ctx, db, version, contentJSON, compressed)
	if err != nil {
		return err
	}
	if err = validateManifestMedia(dataDir, manifest.Images); err != nil {
		return err
	}
	if _, err = db.ExecContext(ctx, `UPDATE ManaContent SET manifestVersion=?,manifestJson=? WHERE singleton=1`, manifest.Version, manifestJSON); err != nil {
		return err
	}
	directory := filepath.Join(dataDir, "content")
	if err = os.MkdirAll(directory, 0700); err != nil {
		return err
	}
	if err = writeContentArtifact(filepath.Join(directory, "content.json.gz"), compressed); err != nil {
		return err
	}
	return writeContentArtifact(filepath.Join(directory, "manifest.json"), manifestJSON)
}

func validateManifestMedia(dataDir string, images []manifestImage) error {
	for _, image := range images {
		if image.fileName == "" || filepath.Base(image.fileName) != image.fileName || strings.ContainsAny(image.fileName, `/\\`) {
			return fmt.Errorf("published content has an unsafe filename for media %s", image.ID)
		}
		info, err := os.Stat(filepath.Join(dataDir, "media", image.fileName))
		if err != nil {
			return fmt.Errorf("published media %s is unavailable: %w", image.ID, err)
		}
		if !info.Mode().IsRegular() || info.Size() != image.Size {
			return fmt.Errorf("published media %s failed file validation", image.ID)
		}
		file, err := os.Open(filepath.Join(dataDir, "media", image.fileName))
		if err != nil {
			return fmt.Errorf("open published media %s: %w", image.ID, err)
		}
		digest := sha256.New()
		_, readErr := io.Copy(digest, file)
		closeErr := file.Close()
		if readErr != nil || closeErr != nil || hex.EncodeToString(digest.Sum(nil)) != image.SHA256 {
			return fmt.Errorf("published media %s failed checksum validation", image.ID)
		}
	}
	return nil
}

func writeContentArtifact(path string, data []byte) error {
	if err := os.MkdirAll(filepath.Dir(path), 0700); err != nil {
		return err
	}
	temporary, err := os.CreateTemp(filepath.Dir(path), ".mana-content-*")
	if err != nil {
		return err
	}
	defer os.Remove(temporary.Name())
	if _, err = temporary.Write(data); err != nil {
		temporary.Close()
		return err
	}
	if err = temporary.Sync(); err != nil {
		temporary.Close()
		return err
	}
	if err = temporary.Close(); err != nil {
		return err
	}
	return os.Rename(temporary.Name(), path)
}
