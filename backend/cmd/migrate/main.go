package main

import (
	"bytes"
	"compress/gzip"
	"context"
	"crypto/sha256"
	"database/sql"
	"encoding/hex"
	"encoding/json"
	"flag"
	"fmt"
	"io"
	"log"
	"mime"
	"net/http"
	"os"
	"path/filepath"
	"regexp"
	"sort"
	"strconv"
	"strings"
	"time"

	_ "github.com/go-sql-driver/mysql"
	"mana-app/backend/internal/config"
	"mana-app/backend/internal/database"
	contentapi "mana-app/backend/internal/api/content"
	medialib "mana-app/backend/internal/media"
)

var identifier = regexp.MustCompile(`^[A-Za-z0-9_]+$`)
var legacyMediaURL = regexp.MustCompile(`(?i)https?://[^/]+/(?:products/teb-soozani/media/serve|v1/media)/([a-f0-9]{32})`)
var migrationMediaURL = regexp.MustCompile(`(?i)https?://[^/]+/(?:products/teb-soozani/media/serve|v1/media)/([a-f0-9]{32})`)
var migrationMediaID = regexp.MustCompile(`^[a-f0-9]{32}$`)
var requiredMigrationTables = []string{
	"AuthOtpChallenges", "AuthRateLimits", "ApiTokens", "AppPlan", "AppEntitlements", "PaymentTransactions",
	"ManaPaymentOrders", "ManaPaymentRequests", "ManaPaymentWebhookEvents", "MediaAssets",
	"Method", "Category", "Pain", "Psychotype", "PsychoPains", "Diverjent", "DiverjentPains",
	"ShortcutExtra", "ShortcutPains", "Disharmony", "Treatment",
}
var requiredMigrationColumns = map[string][]string{
	"ApiTokens":                {"tokenHash", "phone", "createdAt", "expiresAt", "revokedAt"},
	"AppPlan":                  {"id", "price", "durationDays", "enabled"},
	"AppEntitlements":          {"phone", "startsAt", "expiresAt", "updatedAt"},
	"PaymentTransactions":      {"id", "provider", "providerTransactionId", "phone", "amount", "status", "createdAt", "verifiedAt"},
	"ManaPaymentOrders":        {"orderId", "reference", "phone", "planId", "requestKey", "amount", "currency", "durationDays", "status", "gatewayPaymentId", "gatewayStatus", "gatewayCreateBody", "retryOfOrderId", "retryRootOrderId", "duplicateReviewAt", "failureReason", "createdAt", "updatedAt", "verifiedAt"},
	"ManaPaymentRequests":      {"phone", "requestKey", "orderId"},
	"ManaPaymentWebhookEvents": {"eventId", "paymentId", "reference", "eventType", "receivedAt", "processedAt"},
	"MediaAssets":              {"id", "fileName", "mimeType", "createdAt"},
	"Method":                   {"id", "isPublish", "nameFa"},
	"Category":                 {"id", "isPublish", "nameFa"},
	"Pain":                     {"id", "catId", "isPublish", "titleFa"},
	"Psychotype":               {"id", "isPublish", "nameFa"},
	"PsychoPains":              {"id", "pId", "isPublish", "titleFa"},
	"Diverjent":                {"id", "name", "isPublish"},
	"DiverjentPains":           {"id", "diverjentId", "isPublish", "nameFa"},
	"ShortcutExtra":            {"id", "isPublish"},
	"ShortcutPains":            {"id", "sId", "isPublish", "nameFa"},
	"Disharmony":               {"id", "isPublish", "nameFa"},
	"Treatment":                {"id", "title", "imageUrls"},
}

type column struct {
	name          string
	dataType      string
	columnType    string
	nullable      string
	key           string
	defaultValue  sql.NullString
	extra         string
	autoIncrement bool
}

func main() {
	replace := flag.Bool("replace", false, "replace imported SQLite tables; use only during an approved migration window")
	checkOnly := flag.Bool("check", false, "validate the MySQL source, published snapshot, and media without writing to SQLite")
	flag.Parse()
	cfg, err := config.Load()
	if err != nil {
		log.Fatal(err)
	}
	dsn := os.Getenv("MANA_MYSQL_DSN")
	if dsn == "" {
		log.Fatal("MANA_MYSQL_DSN is required")
	}
	ctx, cancel := context.WithTimeout(context.Background(), 30*time.Minute)
	defer cancel()
	source, err := sql.Open("mysql", dsn)
	if err != nil {
		log.Fatal(err)
	}
	defer source.Close()
	source.SetMaxOpenConns(2)
	source.SetConnMaxLifetime(3 * time.Minute)
	if err = source.PingContext(ctx); err != nil {
		log.Fatal(err)
	}
	snapshotPath := cfg.ContentSnapshotPath
	if snapshotPath == "" {
		snapshotPath = filepath.Join(cfg.MediaSourceDir, "content-cache", "published.json")
	}
	if cfg.LegacyUploadDir == "" {
		cfg.LegacyUploadDir = filepath.Join(cfg.MediaSourceDir, "upload")
	}
	if err = preflightMigration(ctx, source, cfg.MediaSourceDir, cfg.LegacyUploadDir, snapshotPath); err != nil {
		log.Fatal(err)
	}
	if *checkOnly {
		fmt.Println("Migration preflight passed. No SQLite data was changed.")
		return
	}
	databaseFile := filepath.Join(cfg.DataDir, "database", "mana.sqlite")
	if _, statErr := os.Stat(databaseFile); statErr == nil && !*replace {
		log.Fatal("SQLite database already exists; rerun with --replace only during an approved migration window")
	} else if statErr != nil && !os.IsNotExist(statErr) {
		log.Fatal(statErr)
	}
	target, err := database.Open(ctx, cfg.DataDir)
	if err != nil {
		log.Fatal(err)
	}
	defer target.Close()
	target.SetMaxOpenConns(1)
	if _, err = target.ExecContext(ctx, `PRAGMA foreign_keys=OFF`); err != nil {
		log.Fatal(err)
	}
	if err = migrateAll(ctx, source, target); err != nil {
		log.Fatal(err)
	}
	if _, err = target.ExecContext(ctx, `PRAGMA foreign_keys=ON`); err != nil {
		log.Fatal(err)
	}
	if err = verifyForeignKeys(ctx, target); err != nil {
		log.Fatal(err)
	}
	if cfg.MediaSourceDir == "" {
		log.Fatal("MANA_MEDIA_SOURCE_DIR must point to the current private media directory")
	}
	if err = migrateMedia(ctx, target, cfg.MediaSourceDir, filepath.Join(cfg.DataDir, "media")); err != nil {
		log.Fatal(err)
	}
	if err = migrateLegacyUploads(ctx, target, cfg.LegacyUploadDir, filepath.Join(cfg.DataDir, "media")); err != nil {
		log.Fatal(err)
	}
	if err = importContentSnapshot(ctx, target, snapshotPath, cfg.PublicAPIURL, filepath.Join(cfg.DataDir, "media")); err != nil {
		log.Fatal(err)
	}
	if err = contentapi.EnsureContentArtifacts(ctx, target, cfg.DataDir); err != nil {
		log.Fatal(err)
	}
	fmt.Println("Database migration completed. Review the reported table and row counts before switching traffic.")
}

func preflightMigration(ctx context.Context, source *sql.DB, mediaDir, legacyUploadDir, snapshotPath string) error {
	if strings.TrimSpace(mediaDir) == "" {
		return fmt.Errorf("MANA_MEDIA_SOURCE_DIR must point to the current private media directory")
	}
	info, err := os.Stat(mediaDir)
	if err != nil || !info.IsDir() {
		return fmt.Errorf("media source directory is unavailable: %s", mediaDir)
	}
	legacyUploads, err := readLegacyUploads(legacyUploadDir)
	if err != nil {
		return fmt.Errorf("legacy public uploads are unavailable: %w", err)
	}
	counts := make(map[string]int64, len(requiredMigrationTables))
	for _, table := range requiredMigrationTables {
		var count int64
		if err = source.QueryRowContext(ctx, "SELECT COUNT(*) FROM `"+table+"`").Scan(&count); err != nil {
			return fmt.Errorf("required source table %s is unavailable: %w", table, err)
		}
		counts[table] = count
	}
	for table, required := range requiredMigrationColumns {
		available := make(map[string]bool)
		rows, queryErr := source.QueryContext(ctx, `SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=?`, table)
		if queryErr != nil {
			return queryErr
		}
		for rows.Next() {
			var columnName string
			if queryErr = rows.Scan(&columnName); queryErr != nil {
				rows.Close()
				return queryErr
			}
			available[columnName] = true
		}
		if queryErr = rows.Err(); queryErr != nil {
			rows.Close()
			return queryErr
		}
		if queryErr = rows.Close(); queryErr != nil {
			return queryErr
		}
		for _, requiredColumn := range required {
			if !available[requiredColumn] {
				return fmt.Errorf("required source column %s.%s is missing; apply the latest PHP migrations first", table, requiredColumn)
			}
		}
	}
	for _, table := range []string{"Method", "AppPlan", "Treatment"} {
		if counts[table] == 0 {
			return fmt.Errorf("required source table %s has no rows", table)
		}
	}

	assets := make(map[string]string, counts["MediaAssets"])
	rows, err := source.QueryContext(ctx, `SELECT id,fileName,mimeType FROM MediaAssets ORDER BY id`)
	if err != nil {
		return err
	}
	for rows.Next() {
		var id, name, mimeType string
		if err = rows.Scan(&id, &name, &mimeType); err != nil {
			rows.Close()
			return err
		}
		if !migrationMediaID.MatchString(id) || filepath.Base(name) != name || (mimeType != "image/jpeg" && mimeType != "image/png") {
			rows.Close()
			return fmt.Errorf("invalid source media metadata for %s", id)
		}
		path := filepath.Join(mediaDir, name)
		file, openErr := os.Open(path)
		if openErr != nil {
			rows.Close()
			return fmt.Errorf("source media file for %s is unavailable: %w", id, openErr)
		}
		fileInfo, statErr := file.Stat()
		if statErr != nil || !fileInfo.Mode().IsRegular() || fileInfo.Size() == 0 {
			_ = file.Close()
			rows.Close()
			if statErr != nil {
				return fmt.Errorf("source media file for %s is unavailable: %w", id, statErr)
			}
			return fmt.Errorf("source media file for %s is not a non-empty regular file", id)
		}
		prefix := make([]byte, 512)
		n, readErr := file.Read(prefix)
		closeErr := file.Close()
		if readErr != nil && readErr != io.EOF {
			rows.Close()
			return fmt.Errorf("source media file for %s is unreadable: %w", id, readErr)
		}
		if closeErr != nil {
			rows.Close()
			return fmt.Errorf("source media file for %s could not be closed: %w", id, closeErr)
		}
		if http.DetectContentType(prefix[:n]) != mimeType {
			rows.Close()
			return fmt.Errorf("source media file for %s does not match registered MIME type %s", id, mimeType)
		}
		assets[id] = name
	}
	if err = rows.Err(); err != nil {
		rows.Close()
		return err
	}
	if err = rows.Close(); err != nil {
		return err
	}
	legacyByID := make(map[string]legacyUpload, len(legacyUploads))
	for _, upload := range legacyUploads {
		if _, exists := assets[upload.id]; exists {
			return fmt.Errorf("legacy upload ID conflicts with registered media: %s", upload.id)
		}
		if previous, exists := legacyByID[upload.id]; exists && previous.sourceName != upload.sourceName {
			return fmt.Errorf("legacy upload ID collision: %s", upload.id)
		}
		legacyByID[upload.id] = upload
	}

	file, err := os.Open(snapshotPath)
	if err != nil {
		return fmt.Errorf("published content snapshot is required at %s: %w", snapshotPath, err)
	}
	defer file.Close()
	snapshot, err := io.ReadAll(io.LimitReader(file, 20<<20+1))
	if err != nil || len(snapshot) > 20<<20 {
		return fmt.Errorf("published content snapshot is unreadable or larger than 20 MiB")
	}
	var envelope struct {
		Content json.RawMessage `json:"content"`
	}
	if json.Unmarshal(snapshot, &envelope) != nil || len(envelope.Content) == 0 {
		return fmt.Errorf("published content snapshot has an invalid envelope")
	}
	var content struct {
		Methods []json.RawMessage `json:"methods"`
	}
	if json.Unmarshal(envelope.Content, &content) != nil || len(content.Methods) == 0 {
		return fmt.Errorf("published content snapshot has no methods")
	}
	canonical, err := canonicalSnapshotContent(envelope.Content)
	if err != nil {
		return err
	}
	legacyReferences, err := medialib.LegacyUploadReferences(canonical)
	if err != nil {
		return fmt.Errorf("published content contains an invalid legacy upload URL: %w", err)
	}
	for filename := range legacyReferences {
		if _, ok := legacyUploads[filename]; !ok {
			return fmt.Errorf("published content references legacy upload %s, but the file is missing", filename)
		}
	}
	for _, match := range migrationMediaURL.FindAllSubmatch(canonical, -1) {
		id := string(match[1])
		name, found := assets[id]
		if !found {
			if _, ok := legacyByID[id]; ok {
				continue
			}
			return fmt.Errorf("published content references media %s missing from MediaAssets", id)
		}
		if _, err = os.Stat(filepath.Join(mediaDir, name)); err != nil {
			return fmt.Errorf("published content media %s is unavailable: %w", id, err)
		}
	}
	fmt.Printf("Preflight: %d required tables, %d registered media assets, %d legacy uploads, %d published methods\n", len(counts), len(assets), len(legacyUploads), len(content.Methods))
	return nil
}

// PHP's JSON encoder escapes slashes. Decode before inspecting URLs so the
// media checks and rewrites also cover snapshots exported by PHP.
func canonicalSnapshotContent(raw []byte) ([]byte, error) {
	var content any
	if err := json.Unmarshal(raw, &content); err != nil {
		return nil, fmt.Errorf("published content snapshot JSON is invalid: %w", err)
	}
	return json.Marshal(content)
}

func verifyForeignKeys(ctx context.Context, db *sql.DB) error {
	rows, err := db.QueryContext(ctx, `PRAGMA foreign_key_check`)
	if err != nil {
		return err
	}
	defer rows.Close()
	if rows.Next() {
		var table string
		var rowID any
		var parent string
		var constraint int
		if err = rows.Scan(&table, &rowID, &parent, &constraint); err != nil {
			return err
		}
		return fmt.Errorf("foreign key validation failed in %s (row %v, parent %s)", table, rowID, parent)
	}
	return rows.Err()
}

type legacyUpload struct {
	sourceName string
	id         string
	mimeType   string
	extension  string
	sha256     string
	size       int64
}

func readLegacyUploads(directory string) (map[string]legacyUpload, error) {
	if strings.TrimSpace(directory) == "" {
		return nil, fmt.Errorf("MANA_LEGACY_UPLOAD_DIR must point to products/teb-soozani/upload")
	}
	entries, err := os.ReadDir(directory)
	if err != nil {
		return nil, err
	}
	assets := make(map[string]legacyUpload, len(entries))
	for _, entry := range entries {
		if entry.IsDir() || strings.HasPrefix(entry.Name(), ".") {
			continue
		}
		path := filepath.Join(directory, entry.Name())
		info, statErr := entry.Info()
		if statErr != nil {
			return nil, statErr
		}
		if !info.Mode().IsRegular() || info.Size() == 0 {
			return nil, fmt.Errorf("legacy upload %s is not a non-empty regular file", entry.Name())
		}
		file, openErr := os.Open(path)
		if openErr != nil {
			return nil, openErr
		}
		prefix := make([]byte, 512)
		n, readErr := file.Read(prefix)
		if readErr != nil && readErr != io.EOF {
			file.Close()
			return nil, readErr
		}
		mimeType := http.DetectContentType(prefix[:n])
		extension := map[string]string{"image/jpeg": ".jpg", "image/png": ".png", "image/gif": ".gif", "image/webp": ".webp"}[mimeType]
		if extension == "" {
			file.Close()
			return nil, fmt.Errorf("unsupported legacy upload %s (%s)", entry.Name(), mimeType)
		}
		if _, seekErr := file.Seek(0, io.SeekStart); seekErr != nil {
			file.Close()
			return nil, seekErr
		}
		hasher := sha256.New()
		size, copyErr := io.Copy(hasher, file)
		closeErr := file.Close()
		if copyErr != nil {
			return nil, copyErr
		}
		if closeErr != nil {
			return nil, closeErr
		}
		assets[entry.Name()] = legacyUpload{sourceName: entry.Name(), id: medialib.LegacyUploadID(entry.Name()), mimeType: mimeType, extension: extension, sha256: hex.EncodeToString(hasher.Sum(nil)), size: size}
	}
	if len(assets) == 0 {
		return nil, fmt.Errorf("legacy upload directory contains no images")
	}
	return assets, nil
}

func migrateLegacyUploads(ctx context.Context, db *sql.DB, sourceDir, destinationDir string) error {
	assets, err := readLegacyUploads(sourceDir)
	if err != nil {
		return err
	}
	for _, asset := range assets {
		name := asset.id + asset.extension
		destination := filepath.Join(destinationDir, name)
		if err = copyVerifiedFile(filepath.Join(sourceDir, asset.sourceName), destination, asset.sha256); err != nil {
			return fmt.Errorf("copy legacy upload %s: %w", asset.sourceName, err)
		}
		_, err = db.ExecContext(ctx, `INSERT OR IGNORE INTO MediaAssets(id,fileName,mimeType,sha256,size,createdAt,legacyFileName) VALUES(?,?,?,?,?,?,?)`, asset.id, name, asset.mimeType, asset.sha256, asset.size, time.Now().UTC().Format("2006-01-02 15:04:05"), asset.sourceName)
		if err != nil {
			return err
		}
		var registeredName string
		if err = db.QueryRowContext(ctx, `SELECT fileName FROM MediaAssets WHERE id=?`, asset.id).Scan(&registeredName); err != nil {
			return err
		}
		if registeredName != name {
			return fmt.Errorf("legacy media ID collision for %s", asset.sourceName)
		}
	}
	fmt.Printf("Legacy upload images copied %d\n", len(assets))
	return nil
}

func copyVerifiedFile(source, destination, expectedHash string) error {
	if err := os.MkdirAll(filepath.Dir(destination), 0700); err != nil {
		return err
	}
	input, err := os.Open(source)
	if err != nil {
		return err
	}
	defer input.Close()
	temporary, err := os.CreateTemp(filepath.Dir(destination), ".mana-upload-*")
	if err != nil {
		return err
	}
	defer os.Remove(temporary.Name())
	hasher := sha256.New()
	if _, err = io.Copy(io.MultiWriter(temporary, hasher), input); err != nil {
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
	if hex.EncodeToString(hasher.Sum(nil)) != expectedHash {
		return fmt.Errorf("source changed after preflight")
	}
	if existing, openErr := os.Open(destination); openErr == nil {
		existingHash := sha256.New()
		_, hashErr := io.Copy(existingHash, existing)
		closeErr := existing.Close()
		if hashErr != nil || closeErr != nil || hex.EncodeToString(existingHash.Sum(nil)) != expectedHash {
			return fmt.Errorf("destination differs from source")
		}
		return nil
	} else if !os.IsNotExist(openErr) {
		return openErr
	}
	return os.Rename(temporary.Name(), destination)
}

func importContentSnapshot(ctx context.Context, db *sql.DB, path, publicURL, mediaDir string) error {
	file, err := os.Open(path)
	if err != nil {
		return fmt.Errorf("published content snapshot is required at %s: %w", path, err)
	}
	defer file.Close()
	data, err := io.ReadAll(io.LimitReader(file, 20<<20+1))
	if err != nil || len(data) > 20<<20 {
		return fmt.Errorf("published content snapshot is unreadable or larger than 20 MiB")
	}
	var envelope struct {
		Content json.RawMessage `json:"content"`
	}
	if json.Unmarshal(data, &envelope) != nil || len(envelope.Content) == 0 {
		return fmt.Errorf("published content snapshot has an invalid envelope")
	}
	canonical, err := canonicalSnapshotContent(envelope.Content)
	if err != nil {
		return err
	}
	content := legacyMediaURL.ReplaceAll(canonical, []byte(strings.TrimRight(publicURL, "/")+"/v1/media/$1"))
	content, err = medialib.RewriteLegacyUploadURLs(content, publicURL)
	if err != nil {
		return fmt.Errorf("could not rewrite legacy upload URLs: %w", err)
	}
	var root map[string]any
	if json.Unmarshal(content, &root) != nil {
		return fmt.Errorf("published content snapshot JSON is invalid")
	}
	methods, ok := root["methods"].([]any)
	if !ok || len(methods) == 0 {
		return fmt.Errorf("published content snapshot has no methods")
	}
	for _, item := range methods {
		method, ok := item.(map[string]any)
		if !ok {
			continue
		}
		icon, ok := method["icon"].(string)
		if !ok {
			continue
		}
		match := regexp.MustCompile(`https://[^/]+/v1/media/([a-f0-9]{32})`).FindStringSubmatch(icon)
		if len(match) == 2 {
			if _, err = db.ExecContext(ctx, `INSERT OR IGNORE INTO ManaPublicIcons(mediaId) VALUES(?)`, match[1]); err != nil {
				return err
			}
		}
	}
	for _, match := range regexp.MustCompile(`https://[^/]+/v1/media/([a-f0-9]{32})`).FindAllSubmatch(content, -1) {
		id := string(match[1])
		var name string
		if err = db.QueryRowContext(ctx, `SELECT fileName FROM MediaAssets WHERE id=?`, id).Scan(&name); err != nil {
			return fmt.Errorf("snapshot media %s is missing from MediaAssets: %w", id, err)
		}
		if filepath.Base(name) != name {
			return fmt.Errorf("snapshot media %s has an unsafe filename", id)
		}
		if _, err = os.Stat(filepath.Join(mediaDir, name)); err != nil {
			return fmt.Errorf("snapshot media file %s is missing: %w", id, err)
		}
	}
	var versionContent any
	if json.Unmarshal(content, &versionContent) != nil {
		return fmt.Errorf("published content snapshot JSON is invalid")
	}
	stripPublishedDates(versionContent)
	versionJSON, err := json.Marshal(versionContent)
	if err != nil {
		return err
	}
	versionHash := sha256.Sum256(versionJSON)
	version := hex.EncodeToString(versionHash[:])
	var compressed bytes.Buffer
	writer := gzip.NewWriter(&compressed)
	if _, err = writer.Write(content); err != nil {
		writer.Close()
		return err
	}
	if err = writer.Close(); err != nil {
		return err
	}
	_, err = db.ExecContext(ctx, `INSERT INTO ManaContent(singleton,version,contentJson,contentGzip,publishedAt) VALUES(1,?,?,?,?) ON CONFLICT(singleton) DO UPDATE SET version=excluded.version,contentJson=excluded.contentJson,contentGzip=excluded.contentGzip,publishedAt=excluded.publishedAt`, version, content, compressed.Bytes(), time.Now().UTC().Format("2006-01-02 15:04:05"))
	if err != nil {
		return err
	}
	fmt.Printf("ManaContent version %s (%d methods)\n", version, len(methods))
	return nil
}

func unlockPremium(value any) {
	switch node := value.(type) {
	case []any:
		for _, child := range node {
			unlockPremium(child)
		}
	case map[string]any:
		if _, exists := node["isPremium"]; exists {
			node["isPremium"] = 0
		}
		for _, child := range node {
			unlockPremium(child)
		}
	}
}

func stripPublishedDates(value any) {
	root, ok := value.(map[string]any)
	if !ok {
		return
	}
	methods, ok := root["methods"].([]any)
	if !ok {
		return
	}
	for _, item := range methods {
		if method, ok := item.(map[string]any); ok {
			delete(method, "date")
		}
	}
}

func migrateAll(ctx context.Context, source, target *sql.DB) error {
	rows, err := source.QueryContext(ctx, `SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_TYPE='BASE TABLE' ORDER BY TABLE_NAME`)
	if err != nil {
		return err
	}
	var tables []string
	for rows.Next() {
		var name string
		if err = rows.Scan(&name); err != nil {
			rows.Close()
			return err
		}
		if !identifier.MatchString(name) {
			rows.Close()
			return fmt.Errorf("unsupported table name %q", name)
		}
		tables = append(tables, name)
	}
	if err = rows.Err(); err != nil {
		rows.Close()
		return err
	}
	if err = rows.Close(); err != nil {
		return err
	}
	for _, table := range tables {
		_, err := copyTable(ctx, source, target, table)
		if err != nil {
			return fmt.Errorf("migrate %s: %w", table, err)
		}
	}
	return nil
}

func migrateMedia(ctx context.Context, db *sql.DB, sourceDir, destinationDir string) error {
	if err := os.MkdirAll(destinationDir, 0700); err != nil {
		return err
	}
	rows, err := db.QueryContext(ctx, `SELECT id,fileName,mimeType FROM MediaAssets ORDER BY id`)
	if err != nil {
		return err
	}
	type mediaRecord struct {
		id, name, contentType string
	}
	assets := make([]mediaRecord, 0)
	for rows.Next() {
		var asset mediaRecord
		if err = rows.Scan(&asset.id, &asset.name, &asset.contentType); err != nil {
			_ = rows.Close()
			return err
		}
		assets = append(assets, asset)
	}
	if err = rows.Err(); err != nil {
		_ = rows.Close()
		return err
	}
	if err = rows.Close(); err != nil {
		return err
	}
	var copied int
	var missing []string
	for _, asset := range assets {
		if filepath.Base(asset.name) != asset.name || (asset.contentType != "image/jpeg" && asset.contentType != "image/png") {
			return fmt.Errorf("unsupported media record %s", asset.id)
		}
		sourcePath := filepath.Join(sourceDir, asset.name)
		destination := filepath.Join(destinationDir, asset.name)
		input, openErr := os.Open(sourcePath)
		if openErr != nil {
			if os.IsNotExist(openErr) {
				missing = append(missing, asset.id)
				continue
			}
			return openErr
		}
		temporary, createErr := os.CreateTemp(destinationDir, ".mana-media-*")
		if createErr != nil {
			input.Close()
			return createErr
		}
		hasher := sha256.New()
		written, copyErr := io.Copy(io.MultiWriter(temporary, hasher), input)
		closeInputErr := input.Close()
		closeTempErr := temporary.Close()
		if copyErr != nil {
			os.Remove(temporary.Name())
			return copyErr
		}
		if closeInputErr != nil {
			os.Remove(temporary.Name())
			return closeInputErr
		}
		if closeTempErr != nil {
			os.Remove(temporary.Name())
			return closeTempErr
		}
		if existing, statErr := os.Open(destination); statErr == nil {
			existingHash := sha256.New()
			_, hashErr := io.Copy(existingHash, existing)
			closeErr := existing.Close()
			if hashErr != nil || closeErr != nil || fmt.Sprintf("%x", existingHash.Sum(nil)) != fmt.Sprintf("%x", hasher.Sum(nil)) {
				os.Remove(temporary.Name())
				return fmt.Errorf("destination media differs from source for id %s", asset.id)
			}
			os.Remove(temporary.Name())
		} else if !os.IsNotExist(statErr) {
			os.Remove(temporary.Name())
			return statErr
		} else if err = os.Rename(temporary.Name(), destination); err != nil {
			os.Remove(temporary.Name())
			return err
		}
		hash := fmt.Sprintf("%x", hasher.Sum(nil))
		if _, err = db.ExecContext(ctx, `UPDATE MediaAssets SET sha256=?,size=? WHERE id=?`, hash, written, asset.id); err != nil {
			return err
		}
		if extension := filepath.Ext(asset.name); extension != "" && mime.TypeByExtension(extension) == "" {
			return fmt.Errorf("missing MIME mapping for %s", extension)
		}
		copied++
	}
	if err = rows.Err(); err != nil {
		return err
	}
	if len(missing) > 0 {
		return fmt.Errorf("%d media files are missing from the source directory. First missing media ID: %s", len(missing), missing[0])
	}
	fmt.Printf("MediaAssets copied %d\n", copied)
	return nil
}

func copyTable(ctx context.Context, source, target *sql.DB, table string) (int64, error) {
	var expected int64
	if err := source.QueryRowContext(ctx, "SELECT COUNT(*) FROM `"+table+"`").Scan(&expected); err != nil {
		return 0, err
	}
	columns, err := sourceColumns(ctx, source, table)
	if err != nil {
		return 0, err
	}
	if len(columns) == 0 {
		return 0, fmt.Errorf("table has no columns")
	}
	if err = ensureTable(ctx, target, table, columns); err != nil {
		return 0, err
	}
	if err = ensureIndexes(ctx, source, target, table); err != nil {
		return 0, err
	}
	selectSQL := "SELECT " + quotedColumns(columns) + " FROM `" + table + "`"
	sourceRows, err := source.QueryContext(ctx, selectSQL)
	if err != nil {
		return 0, err
	}
	defer sourceRows.Close()
	columnNames := make([]string, len(columns))
	for i, col := range columns {
		columnNames[i] = col.name
	}
	placeholders := make([]string, len(columns))
	for i := range placeholders {
		placeholders[i] = "?"
	}
	insertSQL := "INSERT INTO `" + table + "` (" + quoteList(columnNames) + ") VALUES (" + strings.Join(placeholders, ",") + ")"
	tx, err := target.BeginTx(ctx, nil)
	if err != nil {
		return 0, err
	}
	defer tx.Rollback()
	if _, err = tx.ExecContext(ctx, "DELETE FROM `"+table+"`"); err != nil && !strings.Contains(strings.ToLower(err.Error()), "no such table") {
		return 0, err
	}
	statement, err := tx.PrepareContext(ctx, insertSQL)
	if err != nil {
		return 0, err
	}
	defer statement.Close()
	values := make([]any, len(columns))
	dest := make([]any, len(columns))
	for i := range values {
		dest[i] = &values[i]
	}
	sourceRowHashes := make([]string, 0, expected)
	var count int64
	for sourceRows.Next() {
		if err = sourceRows.Scan(dest...); err != nil {
			return count, err
		}
		if err = normalizeBinaryValues(values, columns); err != nil {
			return count, err
		}
		rowHash, hashErr := migrationRowHash(columns, values)
		if hashErr != nil {
			return count, hashErr
		}
		sourceRowHashes = append(sourceRowHashes, rowHash)
		if _, err = statement.ExecContext(ctx, values...); err != nil {
			return count, err
		}
		count++
	}
	if err = sourceRows.Err(); err != nil {
		return count, err
	}
	if err = sourceRows.Close(); err != nil {
		return count, err
	}
	if err = statement.Close(); err != nil {
		return count, err
	}
	if err = tx.Commit(); err != nil {
		return count, err
	}
	var actual int64
	if err = target.QueryRowContext(ctx, "SELECT COUNT(*) FROM `"+table+"`").Scan(&actual); err != nil {
		return count, err
	}
	if count != expected || actual != expected {
		return count, fmt.Errorf("row-count mismatch: source=%d copied=%d destination=%d", expected, count, actual)
	}
	destinationRows, err := target.QueryContext(ctx, selectSQL)
	if err != nil {
		return count, err
	}
	destinationRowHashes := make([]string, 0, expected)
	destinationValues := make([]any, len(columns))
	destinationScan := make([]any, len(columns))
	for i := range destinationValues {
		destinationScan[i] = &destinationValues[i]
	}
	for destinationRows.Next() {
		if err = destinationRows.Scan(destinationScan...); err != nil {
			destinationRows.Close()
			return count, err
		}
		if err = normalizeBinaryValues(destinationValues, columns); err != nil {
			destinationRows.Close()
			return count, err
		}
		rowHash, hashErr := migrationRowHash(columns, destinationValues)
		if hashErr != nil {
			destinationRows.Close()
			return count, hashErr
		}
		destinationRowHashes = append(destinationRowHashes, rowHash)
	}
	if err = destinationRows.Err(); err != nil {
		destinationRows.Close()
		return count, err
	}
	if err = destinationRows.Close(); err != nil {
		return count, err
	}
	sourceChecksum := migrationRowSetChecksum(sourceRowHashes)
	destinationChecksum := migrationRowSetChecksum(destinationRowHashes)
	if sourceChecksum != destinationChecksum {
		return count, fmt.Errorf("row-value checksum mismatch: source=%s destination=%s", sourceChecksum, destinationChecksum)
	}
	fmt.Printf("%s %d sha256=%s\n", table, count, sourceChecksum)
	return count, nil
}

func migrationRowHash(columns []column, values []any) (string, error) {
	if len(columns) != len(values) {
		return "", fmt.Errorf("row has %d values for %d columns", len(values), len(columns))
	}
	hasher := sha256.New()
	for i, col := range columns {
		if _, err := fmt.Fprintf(hasher, "%d:", len(col.name)); err != nil {
			return "", err
		}
		if _, err := io.WriteString(hasher, col.name); err != nil {
			return "", err
		}
		if values[i] == nil {
			_, _ = hasher.Write([]byte{0})
			continue
		}
		_, _ = hasher.Write([]byte{1})
		value, err := migrationCanonicalValue(col, values[i])
		if err != nil {
			return "", fmt.Errorf("column %s: %w", col.name, err)
		}
		if _, err = fmt.Fprintf(hasher, "%d:", len(value)); err != nil {
			return "", err
		}
		if _, err = hasher.Write(value); err != nil {
			return "", err
		}
	}
	return hex.EncodeToString(hasher.Sum(nil)), nil
}

func migrationCanonicalValue(col column, value any) ([]byte, error) {
	dataType := strings.ToLower(col.dataType)
	if binaryMySQLType(dataType) {
		switch item := value.(type) {
		case []byte:
			return append([]byte(nil), item...), nil
		case string:
			return []byte(item), nil
		default:
			return nil, fmt.Errorf("expected binary value, got %T", value)
		}
	}
	text := fmt.Sprint(value)
	switch dataType {
	case "tinyint", "smallint", "mediumint", "int", "integer", "bigint", "bool", "boolean", "year":
		if strings.Contains(strings.ToLower(col.columnType), "unsigned") {
			parsed, err := strconv.ParseUint(text, 10, 64)
			if err != nil {
				return nil, fmt.Errorf("invalid unsigned integer %q: %w", text, err)
			}
			return []byte("u:" + strconv.FormatUint(parsed, 10)), nil
		}
		parsed, err := strconv.ParseInt(text, 10, 64)
		if err != nil {
			return nil, fmt.Errorf("invalid integer %q: %w", text, err)
		}
		return []byte("i:" + strconv.FormatInt(parsed, 10)), nil
	case "decimal", "numeric":
		return []byte("d:" + text), nil
	case "float", "double", "real":
		parsed, err := strconv.ParseFloat(text, 64)
		if err != nil {
			return nil, fmt.Errorf("invalid floating-point value %q: %w", text, err)
		}
		return []byte("f:" + strconv.FormatFloat(parsed, 'g', -1, 64)), nil
	default:
		return []byte("s:" + text), nil
	}
}

func binaryMySQLType(dataType string) bool {
	switch dataType {
	case "binary", "varbinary", "tinyblob", "blob", "mediumblob", "longblob", "bit":
		return true
	default:
		return false
	}
}

func migrationRowSetChecksum(rowHashes []string) string {
	sort.Strings(rowHashes)
	hasher := sha256.New()
	for _, rowHash := range rowHashes {
		_, _ = io.WriteString(hasher, rowHash)
	}
	return hex.EncodeToString(hasher.Sum(nil))
}

func sourceColumns(ctx context.Context, source *sql.DB, table string) ([]column, error) {
	rows, err := source.QueryContext(ctx, `SELECT COLUMN_NAME,DATA_TYPE,COLUMN_TYPE,IS_NULLABLE,COLUMN_KEY,COLUMN_DEFAULT,EXTRA FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=? ORDER BY ORDINAL_POSITION`, table)
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	var result []column
	for rows.Next() {
		var c column
		if err = rows.Scan(&c.name, &c.dataType, &c.columnType, &c.nullable, &c.key, &c.defaultValue, &c.extra); err != nil {
			return nil, err
		}
		if !identifier.MatchString(c.name) {
			return nil, fmt.Errorf("unsupported column name %q", c.name)
		}
		c.autoIncrement = strings.Contains(c.extra, "auto_increment")
		result = append(result, c)
	}
	return result, rows.Err()
}

func ensureTable(ctx context.Context, target *sql.DB, table string, sourceColumns []column) error {
	rows, err := target.QueryContext(ctx, "PRAGMA table_info(`"+table+"`)")
	if err != nil {
		return err
	}
	existing := map[string]bool{}
	for rows.Next() {
		var cid, notNull, pk int
		var name, kind string
		var defaultValue any
		if err = rows.Scan(&cid, &name, &kind, &notNull, &defaultValue, &pk); err != nil {
			rows.Close()
			return err
		}
		existing[name] = true
	}
	if err = rows.Err(); err != nil {
		rows.Close()
		return err
	}
	if err = rows.Close(); err != nil {
		return err
	}
	if len(existing) == 0 {
		parts := make([]string, len(sourceColumns))
		primary := make([]string, 0)
		for i, c := range sourceColumns {
			kind := sqliteType(c)
			nullable := ""
			if c.nullable == "NO" && !(c.autoIncrement && strings.EqualFold(kind, "INTEGER")) {
				nullable = " NOT NULL"
			}
			if c.key == "PRI" && c.autoIncrement && strings.EqualFold(kind, "INTEGER") {
				parts[i] = "`" + c.name + "` INTEGER PRIMARY KEY AUTOINCREMENT"
			} else {
				parts[i] = "`" + c.name + "` " + kind + nullable + sqliteDefault(c)
			}
			if c.key == "PRI" && !(c.autoIncrement && strings.EqualFold(kind, "INTEGER")) {
				primary = append(primary, "`"+c.name+"`")
			}
		}
		if len(primary) > 0 {
			parts = append(parts, "PRIMARY KEY ("+strings.Join(primary, ",")+")")
		}
		if _, err = target.ExecContext(ctx, "CREATE TABLE `"+table+"` ("+strings.Join(parts, ",")+")"); err != nil {
			return err
		}
		return nil
	}
	for _, c := range sourceColumns {
		if existing[c.name] {
			continue
		}
		definition := sqliteType(c)
		if c.nullable == "NO" && c.defaultValue.Valid {
			definition += " NOT NULL" + sqliteDefault(c)
		} else if c.nullable == "NO" {
			return fmt.Errorf("cannot add required source column %s to existing table %s without a default", c.name, table)
		} else if c.defaultValue.Valid {
			definition += sqliteDefault(c)
		}
		if _, err = target.ExecContext(ctx, "ALTER TABLE `"+table+"` ADD COLUMN `"+c.name+"` "+definition); err != nil {
			return err
		}
	}
	return nil
}

func sqliteDefault(c column) string {
	if !c.defaultValue.Valid {
		return ""
	}
	value := strings.TrimSpace(c.defaultValue.String)
	upper := strings.ToUpper(value)
	switch upper {
	case "CURRENT_TIMESTAMP", "CURRENT_TIMESTAMP()":
		if strings.EqualFold(c.dataType, "timestamp") || strings.EqualFold(c.dataType, "datetime") {
			return " DEFAULT CURRENT_TIMESTAMP"
		}
	case "CURRENT_DATE", "CURRENT_DATE()":
		if strings.EqualFold(c.dataType, "date") {
			return " DEFAULT (date('now'))"
		}
	case "CURRENT_TIME", "CURRENT_TIME()":
		if strings.EqualFold(c.dataType, "time") {
			return " DEFAULT (time('now'))"
		}
	case "NULL":
		return " DEFAULT NULL"
	}
	switch strings.ToLower(c.dataType) {
	case "tinyint", "smallint", "mediumint", "int", "integer", "bigint", "bit", "bool", "boolean", "year", "decimal", "numeric", "float", "double", "real":
		if _, err := strconv.ParseFloat(value, 64); err == nil {
			return " DEFAULT " + value
		}
	}
	return " DEFAULT '" + strings.ReplaceAll(value, "'", "''") + "'"
}

func ensureIndexes(ctx context.Context, source, target *sql.DB, table string) error {
	rows, err := source.QueryContext(ctx, `SELECT INDEX_NAME,NON_UNIQUE,SEQ_IN_INDEX,COLUMN_NAME FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=? AND INDEX_NAME<>'PRIMARY' ORDER BY INDEX_NAME,SEQ_IN_INDEX`, table)
	if err != nil {
		return err
	}
	defer rows.Close()
	type index struct {
		name    string
		unique  bool
		columns []string
	}
	var indexes []index
	for rows.Next() {
		var name, column string
		var nonUnique, sequence int
		if err = rows.Scan(&name, &nonUnique, &sequence, &column); err != nil {
			return err
		}
		if !identifier.MatchString(name) || !identifier.MatchString(column) {
			return fmt.Errorf("unsupported index metadata in %s", table)
		}
		if len(indexes) == 0 || indexes[len(indexes)-1].name != name {
			indexes = append(indexes, index{name: name, unique: nonUnique == 0})
		}
		indexes[len(indexes)-1].columns = append(indexes[len(indexes)-1].columns, column)
	}
	if err = rows.Err(); err != nil {
		return err
	}
	if err = rows.Close(); err != nil {
		return err
	}
	for _, idx := range indexes {
		unique := ""
		if idx.unique {
			unique = "UNIQUE "
		}
		sqlText := "CREATE " + unique + "INDEX IF NOT EXISTS `" + table + "_" + idx.name + "` ON `" + table + "` (" + quoteList(idx.columns) + ")"
		if _, err = target.ExecContext(ctx, sqlText); err != nil {
			return err
		}
	}
	return nil
}

func sqliteType(c column) string {
	switch strings.ToLower(c.dataType) {
	case "tinyint", "smallint", "mediumint", "int", "integer", "bigint", "bool", "boolean", "year":
		return "INTEGER"
	case "decimal", "numeric":
		// Keep MySQL's exact decimal representation instead of rounding it into
		// SQLite's binary floating-point REAL storage class.
		return "TEXT"
	case "float", "double", "real":
		return "REAL"
	case "binary", "varbinary", "tinyblob", "blob", "mediumblob", "longblob", "bit":
		return "BLOB"
	default:
		return "TEXT"
	}
}
func quotedColumns(columns []column) string {
	names := make([]string, len(columns))
	for i, c := range columns {
		names[i] = "`" + c.name + "`"
	}
	return strings.Join(names, ",")
}
func quoteList(names []string) string {
	quoted := make([]string, len(names))
	for i, name := range names {
		quoted[i] = "`" + name + "`"
	}
	return strings.Join(quoted, ",")
}
func normalizeBinaryValues(values []any, columns []column) error {
	for i, value := range values {
		bytes, ok := value.([]byte)
		if !ok {
			continue
		}
		switch strings.ToLower(columns[i].dataType) {
		case "binary", "varbinary", "tinyblob", "blob", "mediumblob", "longblob", "bit":
			values[i] = append([]byte(nil), bytes...)
		default:
			values[i] = string(bytes)
		}
	}
	return nil
}
