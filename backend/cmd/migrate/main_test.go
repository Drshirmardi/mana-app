package main

import (
	"bytes"
	"context"
	"crypto/sha256"
	"database/sql"
	"encoding/base64"
	"encoding/hex"
	"encoding/json"
	"fmt"
	"os"
	"path/filepath"
	"reflect"
	"sort"
	"testing"
	"time"

	"mana-app/backend/internal/database"
	contentapi "mana-app/backend/internal/api/content"
	medialib "mana-app/backend/internal/media"
)

// The full rehearsal requires original media and never writes to MySQL.
func TestMySQLFullMigrationRehearsal(t *testing.T) {
	dsn := os.Getenv("MANA_REHEARSAL_MYSQL_DSN")
	snapshot := os.Getenv("MANA_REHEARSAL_PHP_SNAPSHOT")
	uploads := os.Getenv("MANA_REHEARSAL_UPLOAD_DIR")
	private := os.Getenv("MANA_REHEARSAL_PRIVATE_MEDIA_DIR")
	if dsn == "" || snapshot == "" || uploads == "" || private == "" {
		t.Skip("full rehearsal requires a disposable MySQL source, PHP snapshot and original media directories")
	}
	ctx, cancel := context.WithTimeout(context.Background(), 5*time.Minute)
	defer cancel()
	source, err := sql.Open("mysql", dsn)
	if err != nil {
		t.Fatal(err)
	}
	defer source.Close()
	root := t.TempDir()
	content, err := os.ReadFile(snapshot)
	if err != nil {
		t.Fatal(err)
	}
	envelope, err := json.Marshal(map[string]any{"content": json.RawMessage(content)})
	if err != nil {
		t.Fatal(err)
	}
	snapshotPath := filepath.Join(root, "published.json")
	if err = os.WriteFile(snapshotPath, envelope, 0600); err != nil {
		t.Fatal(err)
	}
	if err = preflightMigration(ctx, source, private, uploads, snapshotPath); err != nil {
		t.Fatal(err)
	}
	dataDir := filepath.Join(root, "data")
	target, err := database.Open(ctx, dataDir)
	if err != nil {
		t.Fatal(err)
	}
	defer target.Close()
	target.SetMaxOpenConns(1)
	if _, err = target.ExecContext(ctx, `PRAGMA foreign_keys=OFF`); err != nil {
		t.Fatal(err)
	}
	if err = migrateAll(ctx, source, target); err != nil {
		t.Fatal(err)
	}
	if _, err = target.ExecContext(ctx, `PRAGMA foreign_keys=ON`); err != nil {
		t.Fatal(err)
	}
	if err = verifyForeignKeys(ctx, target); err != nil {
		t.Fatal(err)
	}
	mediaDir := filepath.Join(dataDir, "media")
	if err = migrateMedia(ctx, target, private, mediaDir); err != nil {
		t.Fatal(err)
	}
	// Verify every imported private image against its original bytes.
	rows, err := target.QueryContext(ctx, `SELECT fileName,sha256,size FROM MediaAssets`)
	if err != nil {
		t.Fatal(err)
	}
	type asset struct {
		name, hash string
		size       int64
	}
	var assets []asset
	for rows.Next() {
		var a asset
		if err = rows.Scan(&a.name, &a.hash, &a.size); err != nil {
			rows.Close()
			t.Fatal(err)
		}
		assets = append(assets, a)
	}
	if err = rows.Err(); err != nil {
		rows.Close()
		t.Fatal(err)
	}
	rows.Close()
	for _, a := range assets {
		if filepath.Base(a.name) != a.name {
			t.Fatal("unsafe media filename")
		}
		original, readErr := os.ReadFile(filepath.Join(private, a.name))
		if readErr != nil {
			t.Fatal(readErr)
		}
		imported, readErr := os.ReadFile(filepath.Join(mediaDir, a.name))
		if readErr != nil {
			t.Fatal(readErr)
		}
		hash := sha256.Sum256(original)
		if int64(len(original)) != a.size || hex.EncodeToString(hash[:]) != a.hash || !bytes.Equal(original, imported) {
			t.Fatalf("original media mismatch: %s", a.name)
		}
	}
	if err = migrateLegacyUploads(ctx, target, uploads, mediaDir); err != nil {
		t.Fatal(err)
	}
	rows, err = target.QueryContext(ctx, `SELECT legacyFileName,fileName,sha256,size FROM MediaAssets WHERE legacyFileName<>''`)
	if err != nil {
		t.Fatal(err)
	}
	type upload struct {
		source, destination, hash string
		size                      int64
	}
	var legacy []upload
	for rows.Next() {
		var item upload
		if err = rows.Scan(&item.source, &item.destination, &item.hash, &item.size); err != nil {
			rows.Close()
			t.Fatal(err)
		}
		legacy = append(legacy, item)
	}
	if err = rows.Err(); err != nil {
		rows.Close()
		t.Fatal(err)
	}
	rows.Close()
	for _, item := range legacy {
		if filepath.Base(item.source) != item.source || filepath.Base(item.destination) != item.destination {
			t.Fatal("unsafe legacy upload filename")
		}
		original, readErr := os.ReadFile(filepath.Join(uploads, item.source))
		if readErr != nil {
			t.Fatal(readErr)
		}
		imported, readErr := os.ReadFile(filepath.Join(mediaDir, item.destination))
		if readErr != nil {
			t.Fatal(readErr)
		}
		hash := sha256.Sum256(original)
		if int64(len(original)) != item.size || hex.EncodeToString(hash[:]) != item.hash || !bytes.Equal(original, imported) {
			t.Fatalf("legacy upload mismatch: %s", item.source)
		}
	}
	if err = importContentSnapshot(ctx, target, snapshotPath, "https://api.mana-app.ir", mediaDir); err != nil {
		t.Fatal(err)
	}
	if err = contentapi.EnsureContentArtifacts(ctx, target, dataDir); err != nil {
		t.Fatal(err)
	}
}

// Set MANA_REHEARSAL_MYSQL_DSN to a disposable, read-only MySQL source to
// exercise the complete table import and its row checks against real data.
func TestMySQLTableMigrationRehearsal(t *testing.T) {
	dsn := os.Getenv("MANA_REHEARSAL_MYSQL_DSN")
	if dsn == "" {
		t.Skip("no MySQL rehearsal source configured")
	}
	ctx, cancel := context.WithTimeout(context.Background(), 5*time.Minute)
	defer cancel()
	source, err := sql.Open("mysql", dsn)
	if err != nil {
		t.Fatal(err)
	}
	defer source.Close()
	target, err := database.Open(ctx, t.TempDir())
	if err != nil {
		t.Fatal(err)
	}
	defer target.Close()
	target.SetMaxOpenConns(1)
	if _, err = target.ExecContext(ctx, `PRAGMA foreign_keys=OFF`); err != nil {
		t.Fatal(err)
	}
	if err = migrateAll(ctx, source, target); err != nil {
		t.Fatal(err)
	}
	if _, err = target.ExecContext(ctx, `PRAGMA foreign_keys=ON`); err != nil {
		t.Fatal(err)
	}
	if err = verifyForeignKeys(ctx, target); err != nil {
		t.Fatal(err)
	}
	if path := os.Getenv("MANA_REHEARSAL_PHP_SNAPSHOT"); path != "" {
		checkLegacySnapshot(t, ctx, target, path)
	}
}

func checkLegacySnapshot(t *testing.T, ctx context.Context, db *sql.DB, path string) {
	t.Helper()
	const origin = "https://api.mana-app.ir"
	reference, err := os.ReadFile(path)
	if err != nil {
		t.Fatal(err)
	}
	reference, err = canonicalSnapshotContent(reference)
	if err != nil {
		t.Fatal(err)
	}
	reference = legacyMediaURL.ReplaceAll(reference, []byte(origin+"/v1/media/$1"))
	reference, err = medialib.RewriteLegacyUploadURLs(reference, origin)
	if err != nil {
		t.Fatal(err)
	}
	content, err := contentapi.BuildPublishedContent(ctx, db, origin)
	if err != nil {
		t.Fatal(err)
	}
	actual, err := json.Marshal(content)
	if err != nil {
		t.Fatal(err)
	}
	var expectedValue, actualValue any
	if err = json.Unmarshal(reference, &expectedValue); err != nil {
		t.Fatal(err)
	}
	if err = json.Unmarshal(actual, &actualValue); err != nil {
		t.Fatal(err)
	}
	if difference := snapshotDifference(expectedValue, actualValue, "content"); difference != "" {
		t.Fatalf("PHP and Go published content differ at %s", difference)
	}
}

func snapshotDifference(expected, actual any, path string) string {
	if reflect.DeepEqual(expected, actual) {
		return ""
	}
	switch e := expected.(type) {
	case map[string]any:
		a, ok := actual.(map[string]any)
		if !ok || len(e) != len(a) {
			return path + " (object shape)"
		}
		keys := make([]string, 0, len(e))
		for key := range e {
			keys = append(keys, key)
		}
		sort.Strings(keys)
		for _, key := range keys {
			value, ok := a[key]
			if !ok {
				return path + "." + key + " (missing)"
			}
			if diff := snapshotDifference(e[key], value, path+"."+key); diff != "" {
				return diff
			}
		}
	case []any:
		a, ok := actual.([]any)
		if !ok || len(e) != len(a) {
			return fmt.Sprintf("%s (array length %d, actual %T length %d)", path, len(e), actual, len(a))
		}
		for i := range e {
			if diff := snapshotDifference(e[i], a[i], fmt.Sprintf("%s[%d]", path, i)); diff != "" {
				return diff
			}
		}
	}
	return path + " (value or type)"
}

func TestMigrateLegacyUploadsRegistersAndCopiesImages(t *testing.T) {
	ctx := context.Background()
	dataDir := t.TempDir()
	sourceDir := filepath.Join(dataDir, "upload")
	destinationDir := filepath.Join(dataDir, "media")
	if err := os.MkdirAll(sourceDir, 0700); err != nil {
		t.Fatal(err)
	}
	image, err := base64.StdEncoding.DecodeString("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/p4sAAAAASUVORK5CYII=")
	if err != nil {
		t.Fatal(err)
	}
	if err = os.WriteFile(filepath.Join(sourceDir, "ST36.jpg"), image, 0600); err != nil {
		t.Fatal(err)
	}
	db, err := database.Open(ctx, filepath.Join(dataDir, "db"))
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	if err = migrateLegacyUploads(ctx, db, sourceDir, destinationDir); err != nil {
		t.Fatal(err)
	}
	id := ""
	if err = db.QueryRowContext(ctx, `SELECT id FROM MediaAssets WHERE fileName LIKE '%.png'`).Scan(&id); err != nil {
		t.Fatal(err)
	}
	if got, err := os.ReadFile(filepath.Join(destinationDir, id+".png")); err != nil || string(got) != string(image) {
		t.Fatalf("copied image mismatch: err=%v", err)
	}
}

func TestMigrateMediaUpdatesSQLiteAfterClosingRows(t *testing.T) {
	ctx := context.Background()
	root := t.TempDir()
	sourceDir := filepath.Join(root, "source")
	destinationDir := filepath.Join(root, "destination")
	if err := os.MkdirAll(sourceDir, 0700); err != nil {
		t.Fatal(err)
	}
	image, err := base64.StdEncoding.DecodeString("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/p4sAAAAASUVORK5CYII=")
	if err != nil {
		t.Fatal(err)
	}
	id := "0123456789abcdef0123456789abcdef"
	name := id + ".png"
	if err = os.WriteFile(filepath.Join(sourceDir, name), image, 0600); err != nil {
		t.Fatal(err)
	}
	db, err := database.Open(ctx, filepath.Join(root, "db"))
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	db.SetMaxOpenConns(1)
	if _, err = db.ExecContext(ctx, `INSERT INTO MediaAssets(id,fileName,mimeType,createdAt) VALUES(?,?,?,?)`, id, name, "image/png", time.Now().UTC().Format("2006-01-02 15:04:05")); err != nil {
		t.Fatal(err)
	}
	copyCtx, cancel := context.WithTimeout(ctx, 2*time.Second)
	defer cancel()
	if err = migrateMedia(copyCtx, db, sourceDir, destinationDir); err != nil {
		t.Fatalf("media migration with one SQLite connection failed: %v", err)
	}
	got, err := os.ReadFile(filepath.Join(destinationDir, name))
	if err != nil {
		t.Fatal(err)
	}
	hash := sha256.Sum256(image)
	var storedHash string
	var storedSize int64
	if err = db.QueryRowContext(ctx, `SELECT sha256,size FROM MediaAssets WHERE id=?`, id).Scan(&storedHash, &storedSize); err != nil {
		t.Fatal(err)
	}
	if string(got) != string(image) || storedHash != hex.EncodeToString(hash[:]) || storedSize != int64(len(image)) {
		t.Fatalf("migrated media metadata or file differs: hash=%s size=%d", storedHash, storedSize)
	}
}

func TestMigrationRowHashCanonicalizesDriverValues(t *testing.T) {
	columns := []column{
		{name: "id", dataType: "int", columnType: "int unsigned"},
		{name: "price", dataType: "decimal", columnType: "decimal(12,2)"},
		{name: "ratio", dataType: "double", columnType: "double"},
		{name: "payload", dataType: "varbinary", columnType: "varbinary(8)"},
		{name: "note", dataType: "text", columnType: "text"},
		{name: "optional", dataType: "varchar", columnType: "varchar(20)"},
	}
	source := []any{[]byte("0012"), []byte("10.00"), []byte("1.25"), []byte{0, 1, 255}, []byte("hello"), nil}
	if err := normalizeBinaryValues(source, columns); err != nil {
		t.Fatal(err)
	}
	destination := []any{int64(12), "10.00", float64(1.25), []byte{0, 1, 255}, "hello", nil}
	if err := normalizeBinaryValues(destination, columns); err != nil {
		t.Fatal(err)
	}
	sourceHash, err := migrationRowHash(columns, source)
	if err != nil {
		t.Fatal(err)
	}
	destinationHash, err := migrationRowHash(columns, destination)
	if err != nil {
		t.Fatal(err)
	}
	if sourceHash != destinationHash {
		t.Fatalf("equivalent driver values produced different row hashes: source=%s destination=%s", sourceHash, destinationHash)
	}
	if !reflect.DeepEqual(source[1], "10.00") {
		t.Fatalf("decimal precision was not preserved: %#v", source[1])
	}

	changed := append([]any(nil), destination...)
	changed[1] = "10.01"
	changedHash, err := migrationRowHash(columns, changed)
	if err != nil {
		t.Fatal(err)
	}
	if changedHash == destinationHash {
		t.Fatal("different decimal values produced the same row hash")
	}
}

func TestCanonicalSnapshotContentUnescapesPHPURLs(t *testing.T) {
	raw := []byte(`{"icon":"https:\/\/www.mana-app.ir\/products\/teb-soozani\/media\/serve\/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"}`)
	content, err := canonicalSnapshotContent(raw)
	if err != nil {
		t.Fatal(err)
	}
	if len(migrationMediaURL.FindAllSubmatch(content, -1)) != 1 {
		t.Fatalf("PHP-escaped media URL was not available for migration validation")
	}
}

func TestMigrationRowSetChecksumIgnoresOrderAndKeepsDuplicates(t *testing.T) {
	first := []string{"row-a", "row-b", "row-a"}
	second := []string{"row-a", "row-a", "row-b"}
	if migrationRowSetChecksum(first) != migrationRowSetChecksum(second) {
		t.Fatal("row-set checksum should ignore row ordering")
	}
	if migrationRowSetChecksum(first) == migrationRowSetChecksum([]string{"row-a", "row-b"}) {
		t.Fatal("row-set checksum should account for duplicate rows")
	}
}

func TestSQLiteTypePreservesExactDecimalsAndBinaryBits(t *testing.T) {
	if got := sqliteType(column{dataType: "decimal"}); got != "TEXT" {
		t.Fatalf("decimal mapped to %q, want TEXT", got)
	}
	if got := sqliteType(column{dataType: "bit"}); got != "BLOB" {
		t.Fatalf("bit mapped to %q, want BLOB", got)
	}
}

func TestAvailableLegacyUploadCorpus(t *testing.T) {
	directory := filepath.Join("..", "..", "..", "products", "teb-soozani", "upload")
	if info, err := os.Stat(directory); err != nil || !info.IsDir() {
		t.Skip("legacy PHP upload corpus is not present in this checkout")
	}
	assets, err := readLegacyUploads(directory)
	if err != nil {
		t.Fatal(err)
	}
	t.Logf("validated %d legacy upload images", len(assets))
}
