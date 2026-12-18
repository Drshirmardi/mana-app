package content

import (
	"context"
	"database/sql"
	"encoding/json"
	"fmt"
	"mana-app/backend/internal/api/shared"
	medialib "mana-app/backend/internal/media"
	"net/url"
	"regexp"
	"strings"
)

type ContentQueryer interface {
	QueryContext(context.Context, string, ...any) (*sql.Rows, error)
}

var contentMediaURL = regexp.MustCompile(`(?i)https?://[^/]+/(?:products/teb-soozani/media/serve|v1/media)/([a-f0-9]{32})`)
var versionedMediaPath = regexp.MustCompile(`(?i)https?://[^/]+/v1/media/([a-f0-9]{32})`)

// legacyMediaURLs restores the URL forms expected by installed clients.
// Legacy uploads remain public while private media retains its authenticated route.
func (s *Handler) legacyMediaURLs(ctx context.Context, body []byte) ([]byte, error) {
	rows, err := s.db.QueryContext(ctx, `SELECT a.id,a.legacyFileName,
		EXISTS(SELECT 1 FROM MediaAssets p WHERE p.legacyFileName='' AND p.sha256<>'' AND p.sha256=a.sha256)
		FROM MediaAssets a WHERE a.legacyFileName<>''`)
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	urls := make(map[string]string)
	for rows.Next() {
		var id, filename string
		var private bool
		if err := rows.Scan(&id, &filename, &private); err != nil {
			return nil, err
		}
		if !private {
			urls[id] = "/products/teb-soozani/upload/" + url.PathEscape(filename)
		}
	}
	if err := rows.Err(); err != nil {
		return nil, err
	}
	base := strings.TrimRight(s.cfg.PublicAPIURL, "/")
	return versionedMediaPath.ReplaceAllFunc(body, func(match []byte) []byte {
		parts := versionedMediaPath.FindSubmatch(match)
		if legacyURL, ok := urls[strings.ToLower(string(parts[1]))]; ok {
			return []byte(base + legacyURL)
		}
		return []byte(base + "/products/teb-soozani/media/serve/" + string(parts[1]))
	}), nil
}

// BuildPublishedContent constructs the same catalog used by the admin publisher.
func BuildPublishedContent(ctx context.Context, db ContentQueryer, publicURL string) (map[string]any, error) {
	methods, err := publishedRows(ctx, db, "Method")
	if err != nil {
		return nil, err
	}
	for i := range methods {
		id := valueString(methods[i]["id"])
		switch id {
		case "1":
			methods[i]["tangCats"], err = buildTang(ctx, db)
		case "2":
			methods[i]["psychotypeCats"], err = buildPsychotypes(ctx, db)
		case "3":
			methods[i]["diverjentPains"], err = buildDiverjents(ctx, db)
		case "4":
			methods[i]["shortcutExtraPains"], err = buildShortcuts(ctx, db)
		case "5":
			methods[i]["disharmonyPains"], err = buildDisharmonies(ctx, db)
		}
		if err != nil {
			return nil, err
		}
	}
	root := map[string]any{"methods": methods}
	if encoded, err := json.Marshal(root); err != nil {
		return nil, err
	} else {
		encoded = contentMediaURL.ReplaceAll(encoded, []byte(strings.TrimRight(publicURL, "/")+"/v1/media/$1"))
		encoded, err = medialib.RewriteLegacyUploadURLs(encoded, publicURL)
		if err != nil {
			return nil, fmt.Errorf("could not normalize legacy media URLs: %w", err)
		}
		if json.Unmarshal(encoded, &root) != nil {
			return nil, fmt.Errorf("could not normalize published content")
		}
	}
	StripLegacyPurchaseFields(root)
	return root, nil
}

func publishedRows(ctx context.Context, db ContentQueryer, table string) ([]map[string]any, error) {
	if !shared.AllowedContentTable(table) {
		return nil, fmt.Errorf("unsupported content table")
	}
	rows, err := db.QueryContext(ctx, "SELECT * FROM `"+table+"` WHERE `isPublish`=1 ORDER BY `id`")
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	columns, err := rows.Columns()
	if err != nil {
		return nil, err
	}
	result := make([]map[string]any, 0)
	for rows.Next() {
		values := make([]any, len(columns))
		dest := make([]any, len(values))
		for i := range values {
			dest[i] = &values[i]
		}
		if err = rows.Scan(dest...); err != nil {
			return nil, err
		}
		row := make(map[string]any, len(columns))
		for i, name := range columns {
			if data, ok := values[i].([]byte); ok {
				row[name] = string(data)
			} else if values[i] != nil {
				row[name] = fmt.Sprint(values[i])
			} else {
				row[name] = nil
			}
		}
		result = append(result, row)
	}
	return result, rows.Err()
}

func buildTang(ctx context.Context, db ContentQueryer) ([]map[string]any, error) {
	categories, err := publishedRows(ctx, db, "Category")
	if err != nil {
		return nil, err
	}
	pains, err := publishedRows(ctx, db, "Pain")
	if err != nil {
		return nil, err
	}
	for _, category := range categories {
		items := make([]map[string]any, 0)
		for _, pain := range pains {
			if valueString(pain["catId"]) == valueString(category["id"]) {
				pain["treatment"] = decodeTreatmentList(pain["treatment"])
				items = append(items, pain)
			}
		}
		category["tangPains"] = items
	}
	return categories, nil
}

func buildPsychotypes(ctx context.Context, db ContentQueryer) ([]map[string]any, error) {
	types, err := publishedRows(ctx, db, "Psychotype")
	if err != nil {
		return nil, err
	}
	pains, err := publishedRows(ctx, db, "PsychoPains")
	if err != nil {
		return nil, err
	}
	for _, psycho := range types {
		for _, field := range []string{"subjectiveFa", "subjectiveEn", "objectiveFa", "objectiveEn"} {
			psycho[field] = decodeJSONValue(psycho[field], []any{})
		}
		items := make([]map[string]any, 0)
		for _, pain := range pains {
			if valueString(pain["pId"]) != valueString(psycho["id"]) {
				continue
			}
			for _, field := range []string{"signsFa", "signsEn"} {
				pain[field] = decodeJSONValue(pain[field], []any{})
			}
			pain["treatment"] = decodeTreatmentList(pain["treatment"])
			items = append(items, pain)
		}
		psycho["psychoPains"] = items
	}
	return types, nil
}

func buildDiverjents(ctx context.Context, db ContentQueryer) ([]map[string]any, error) {
	pains, err := publishedRows(ctx, db, "DiverjentPains")
	if err != nil {
		return nil, err
	}
	details, err := publishedRows(ctx, db, "Diverjent")
	if err != nil {
		return nil, err
	}
	byName := make(map[string]map[string]any, len(details))
	for _, detail := range details {
		name := valueString(detail["name"])
		if _, exists := byName[name]; !exists {
			byName[name] = detail
		}
	}
	for _, pain := range pains {
		if detail := byName[valueString(pain["diverjentId"])]; detail != nil {
			for _, field := range []string{"accessPoint", "focusPoint", "returnPoint"} {
				detail[field] = decodeTreatmentList(detail[field])
			}
			pain["diverjentDetails"] = detail
		} else {
			pain["diverjentDetails"] = nil
		}
	}
	return pains, nil
}

func buildShortcuts(ctx context.Context, db ContentQueryer) ([]map[string]any, error) {
	pains, err := publishedRows(ctx, db, "ShortcutPains")
	if err != nil {
		return nil, err
	}
	details, err := publishedRows(ctx, db, "ShortcutExtra")
	if err != nil {
		return nil, err
	}
	byID := make(map[string]map[string]any, len(details))
	for _, detail := range details {
		byID[valueString(detail["id"])] = detail
	}
	for _, pain := range pains {
		detail := byID[valueString(pain["sId"])]
		if detail == nil {
			pain["shortcutDetails"] = nil
			continue
		}
		for _, field := range []string{"masterPoint", "copplePoint", "activing"} {
			point, ok := decodeJSONValue(detail[field], nil).(map[string]any)
			if !ok {
				detail[field] = nil
				continue
			}
			point["imageUrls"] = decodeStringArray(point["imageUrls"])
			detail[field] = point
		}
		detail["attachmentPoint"] = decodeTreatmentList(detail["attachmentPoint"])
		pain["shortcutDetails"] = detail
	}
	return pains, nil
}

func buildDisharmonies(ctx context.Context, db ContentQueryer) ([]map[string]any, error) {
	rows, err := publishedRows(ctx, db, "Disharmony")
	if err != nil {
		return nil, err
	}
	for _, row := range rows {
		for _, field := range []string{"publicSignsFa", "publicSignsEn", "specificSignsFa", "specificSignsEn"} {
			row[field] = decodeJSONValue(row[field], []any{})
		}
		row["treatment"] = decodeTreatmentList(row["treatment"])
	}
	return rows, nil
}

func decodeTreatmentList(value any) []any {
	items, ok := decodeJSONValue(value, []any{}).([]any)
	if !ok {
		return []any{}
	}
	for _, raw := range items {
		if item, ok := raw.(map[string]any); ok {
			item["imageUrls"] = decodeStringArray(item["imageUrls"])
		}
	}
	return items
}

func decodeStringArray(value any) []string {
	if items, ok := value.([]string); ok {
		return items
	}
	decoded := decodeJSONValue(value, []any{})
	items, ok := decoded.([]any)
	if !ok {
		return []string{}
	}
	result := make([]string, 0, len(items))
	for _, item := range items {
		if text, ok := item.(string); ok {
			result = append(result, text)
		}
	}
	return result
}

func decodeJSONValue(value any, fallback any) any {
	if value == nil {
		return fallback
	}
	text, ok := value.(string)
	if !ok {
		return value
	}
	var result any
	if json.Unmarshal([]byte(text), &result) != nil {
		return fallback
	}
	return result
}

func StripLegacyPurchaseFields(value any) {
	switch node := value.(type) {
	case []any:
		for _, child := range node {
			StripLegacyPurchaseFields(child)
		}
	case map[string]any:
		delete(node, "sku")
		delete(node, "price")
		for _, child := range node {
			StripLegacyPurchaseFields(child)
		}
	}
}

func valueString(value any) string {
	if value == nil {
		return ""
	}
	return fmt.Sprint(value)
}
