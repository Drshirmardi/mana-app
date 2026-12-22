package admin

import (
	"context"
	"database/sql"
	"encoding/json"
	"fmt"
	"mana-app/backend/internal/api/shared"
	medialib "mana-app/backend/internal/media"
	"net/http"
	"regexp"
	"sort"
	"strconv"
	"strings"
)

var adminTableNames = shared.AdminTableNames()
var publishableTableNames = []string{"Method", "Category", "Pain", "Psychotype", "PsychoPains", "Diverjent", "DiverjentPains", "ShortcutExtra", "ShortcutPains", "Disharmony"}

type adminColumn struct {
	Name          string `json:"name"`
	Type          string `json:"type"`
	NotNull       bool   `json:"not_null"`
	Default       any    `json:"default"`
	PrimaryKey    int    `json:"primary_key_order"`
	AutoIncrement bool   `json:"auto_increment"`
}

func allowedContentTable(table string) bool {
	for _, candidate := range adminTableNames {
		if candidate == table {
			return true
		}
	}
	return false
}

func (s *Handler) adminTableList(w http.ResponseWriter, r *http.Request) {
	items := make([]map[string]any, 0, len(adminTableNames))
	for _, table := range adminTableNames {
		columns, err := s.adminColumns(r.Context(), table)
		if err != nil {
			shared.WriteError(w, 503, "admin records unavailable")
			return
		}
		items = append(items, map[string]any{"table": table, "columns": columns})
	}
	shared.WriteJSON(w, 200, items)
}

func (s *Handler) adminRecordList(w http.ResponseWriter, r *http.Request) {
	table := r.PathValue("table")
	columns, err := s.adminColumns(r.Context(), table)
	if err != nil {
		shared.WriteError(w, 404, "table not found")
		return
	}
	limit := 100
	if raw := r.URL.Query().Get("limit"); raw != "" {
		if n, parseErr := strconv.Atoi(raw); parseErr == nil && n > 0 && n <= 500 {
			limit = n
		}
	}
	offset := 0
	if raw := r.URL.Query().Get("offset"); raw != "" {
		if n, parseErr := strconv.Atoi(raw); parseErr == nil && n >= 0 && n <= 1000000 {
			offset = n
		}
	}
	pk := primaryColumn(columns)
	query := "SELECT * FROM `" + table + "`"
	if pk != "" {
		query += " ORDER BY `" + pk + "`"
	}
	query += " LIMIT ? OFFSET ?"
	rows, err := s.db.QueryContext(r.Context(), query, limit, offset)
	if err != nil {
		shared.WriteError(w, 503, "admin records unavailable")
		return
	}
	defer rows.Close()
	result, err := scanAdminRows(rows)
	if err != nil {
		shared.WriteError(w, 503, "admin records unavailable")
		return
	}
	s.normalizeAdminMedia(result)
	shared.WriteJSON(w, 200, map[string]any{"table": table, "columns": columns, "rows": result, "limit": limit, "offset": offset})
}

func (s *Handler) adminRecordGet(w http.ResponseWriter, r *http.Request) {
	table, id := r.PathValue("table"), r.PathValue("id")
	columns, err := s.adminColumns(r.Context(), table)
	if err != nil {
		shared.WriteError(w, 404, "record not found")
		return
	}
	pk := primaryColumn(columns)
	if pk == "" {
		shared.WriteError(w, 409, "table has no single primary key")
		return
	}
	rows, err := s.db.QueryContext(r.Context(), "SELECT * FROM `"+table+"` WHERE `"+pk+"`=? LIMIT 1", id)
	if err != nil {
		shared.WriteError(w, 503, "admin records unavailable")
		return
	}
	defer rows.Close()
	items, err := scanAdminRows(rows)
	if err != nil {
		shared.WriteError(w, 503, "admin records unavailable")
		return
	}
	if len(items) == 0 {
		shared.WriteError(w, 404, "record not found")
		return
	}
	s.normalizeAdminMedia(items)
	shared.WriteJSON(w, 200, items[0])
}

// Present stored image references using this deployment's media URLs. The
// underlying content is left untouched until an administrator saves it.
func (s *Handler) normalizeAdminMedia(rows []map[string]any) {
	base := strings.TrimRight(s.cfg.PublicAPIURL, "/")
	if base == "" {
		return
	}
	for _, row := range rows {
		for _, field := range []string{"icon", "image", "imageUrls", "imagesUrl", "treatment", "accessPoint", "focusPoint", "returnPoint", "masterPoint", "copplePoint", "activing", "attachmentPoint"} {
			value, ok := row[field].(string)
			if !ok {
				continue
			}
			data := anyMediaURL.ReplaceAll([]byte(value), []byte(base+"/v1/media/$1"))
			if rewritten, err := medialib.RewriteLegacyUploadURLs(data, base); err == nil {
				data = rewritten
			}
			row[field] = string(data)
		}
	}
}

func (s *Handler) adminRecordCreate(w http.ResponseWriter, r *http.Request) {
	table := r.PathValue("table")
	columns, err := s.adminColumns(r.Context(), table)
	if err != nil {
		shared.WriteError(w, 404, "table not found")
		return
	}
	values, err := decodeAdminRecord(w, r)
	if err != nil {
		shared.WriteError(w, 400, "invalid record")
		return
	}
	if isContentTable(table) && hasColumn(columns, "isPublish") {
		values["isPublish"] = 0
	}
	if err = validateAdminFields(columns, values, true); err != nil {
		shared.WriteError(w, 400, "invalid record fields")
		return
	}
	names := sortedKeys(values)
	if len(names) == 0 {
		shared.WriteError(w, 400, "record must contain fields")
		return
	}
	placeholders := make([]string, len(names))
	args := make([]any, len(names))
	for i, name := range names {
		placeholders[i] = "?"
		args[i] = values[name]
	}
	query := "INSERT INTO `" + table + "` (" + quoteAdminColumns(names) + ") VALUES (" + strings.Join(placeholders, ",") + ")"
	result, err := s.db.ExecContext(r.Context(), query, args...)
	if err != nil {
		shared.WriteError(w, 409, "record could not be created")
		return
	}
	var id any
	if pk := primaryColumn(columns); pk != "" {
		id = values[pk]
	}
	if id == nil {
		lastID, _ := result.LastInsertId()
		id = lastID
	}
	shared.WriteJSON(w, 201, map[string]any{"status": "success", "id": id})
}

func (s *Handler) adminRecordUpdate(w http.ResponseWriter, r *http.Request) {
	table, id := r.PathValue("table"), r.PathValue("id")
	columns, err := s.adminColumns(r.Context(), table)
	if err != nil {
		shared.WriteError(w, 404, "table not found")
		return
	}
	pk := primaryColumn(columns)
	if pk == "" {
		shared.WriteError(w, 409, "table has no single primary key")
		return
	}
	values, err := decodeAdminRecord(w, r)
	if err != nil {
		shared.WriteError(w, 400, "invalid record")
		return
	}
	delete(values, pk)
	if isContentTable(table) && hasColumn(columns, "isPublish") {
		values["isPublish"] = 0
	}
	if err = validateAdminFields(columns, values, false); err != nil {
		shared.WriteError(w, 400, "invalid record fields")
		return
	}
	names := sortedKeys(values)
	if len(names) == 0 {
		shared.WriteError(w, 400, "record must contain fields")
		return
	}
	sets := make([]string, len(names))
	args := make([]any, len(names)+1)
	for i, name := range names {
		sets[i] = "`" + name + "`=?"
		args[i] = values[name]
	}
	args[len(names)] = id
	result, err := s.db.ExecContext(r.Context(), "UPDATE `"+table+"` SET "+strings.Join(sets, ",")+" WHERE `"+pk+"`=?", args...)
	if err != nil {
		shared.WriteError(w, 409, "record could not be updated")
		return
	}
	changed, _ := result.RowsAffected()
	if changed == 0 {
		shared.WriteError(w, 404, "record not found")
		return
	}
	shared.WriteJSON(w, 200, map[string]string{"status": "success"})
}

func (s *Handler) adminRecordDelete(w http.ResponseWriter, r *http.Request) {
	table, id := r.PathValue("table"), r.PathValue("id")
	columns, err := s.adminColumns(r.Context(), table)
	if err != nil {
		shared.WriteError(w, 404, "table not found")
		return
	}
	pk := primaryColumn(columns)
	if pk == "" {
		shared.WriteError(w, 409, "table has no single primary key")
		return
	}
	result, err := s.db.ExecContext(r.Context(), "DELETE FROM `"+table+"` WHERE `"+pk+"`=?", id)
	if err != nil {
		shared.WriteError(w, 409, "record could not be deleted")
		return
	}
	changed, _ := result.RowsAffected()
	if changed == 0 {
		shared.WriteError(w, 404, "record not found")
		return
	}
	shared.WriteJSON(w, 200, map[string]string{"status": "success"})
}

func (s *Handler) adminColumns(ctx context.Context, table string) ([]adminColumn, error) {
	if !allowedContentTable(table) {
		return nil, fmt.Errorf("unsupported table")
	}
	rows, err := s.db.QueryContext(ctx, "PRAGMA table_info(`"+table+"`)")
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	columns := make([]adminColumn, 0)
	for rows.Next() {
		var cid, notNull, primary int
		var name, kind string
		var defaultValue any
		if err = rows.Scan(&cid, &name, &kind, &notNull, &defaultValue, &primary); err != nil {
			return nil, err
		}
		if !regexp.MustCompile(`^[A-Za-z0-9_]+$`).MatchString(name) {
			return nil, fmt.Errorf("unsupported column")
		}
		columns = append(columns, adminColumn{Name: name, Type: kind, NotNull: notNull == 1, Default: defaultValue, PrimaryKey: primary, AutoIncrement: primary > 0 && strings.Contains(strings.ToUpper(kind), "INT")})
	}
	return columns, rows.Err()
}

func decodeAdminRecord(w http.ResponseWriter, r *http.Request) (map[string]any, error) {
	r.Body = http.MaxBytesReader(w, r.Body, 1<<20)
	decoder := json.NewDecoder(r.Body)
	decoder.UseNumber()
	values := map[string]any{}
	err := decoder.Decode(&values)
	if err != nil {
		return nil, err
	}
	for key, value := range values {
		values[key] = normalizeAdminValue(value)
	}
	return values, nil
}

func normalizeAdminValue(value any) any {
	switch item := value.(type) {
	case map[string]any, []any:
		encoded, _ := json.Marshal(item)
		return string(encoded)
	case json.Number:
		if integer, err := item.Int64(); err == nil {
			return integer
		}
		if decimal, err := item.Float64(); err == nil {
			return decimal
		}
		return item.String()
	default:
		return value
	}
}

func validateAdminFields(columns []adminColumn, values map[string]any, inserting bool) error {
	allowed := make(map[string]bool, len(columns))
	for _, column := range columns {
		allowed[column.Name] = true
	}
	for name := range values {
		if !allowed[name] {
			return fmt.Errorf("unknown column")
		}
	}
	if inserting {
		for _, column := range columns {
			if column.NotNull && !column.AutoIncrement && column.Default == nil {
				if _, ok := values[column.Name]; !ok {
					return fmt.Errorf("required column missing")
				}
			}
		}
	}
	return nil
}

func scanAdminRows(rows *sql.Rows) ([]map[string]any, error) {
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
		item := make(map[string]any, len(columns))
		for i, name := range columns {
			if data, ok := values[i].([]byte); ok {
				item[name] = string(data)
			} else {
				item[name] = values[i]
			}
		}
		result = append(result, item)
	}
	return result, rows.Err()
}

func primaryColumn(columns []adminColumn) string {
	var name string
	count := 0
	for _, column := range columns {
		if column.PrimaryKey > 0 {
			name = column.Name
			count++
		}
	}
	if count != 1 {
		return ""
	}
	return name
}
func hasColumn(columns []adminColumn, name string) bool {
	for _, column := range columns {
		if column.Name == name {
			return true
		}
	}
	return false
}
func sortedKeys(values map[string]any) []string {
	keys := make([]string, 0, len(values))
	for key := range values {
		keys = append(keys, key)
	}
	sort.Strings(keys)
	return keys
}
func quoteAdminColumns(columns []string) string {
	quoted := make([]string, len(columns))
	for i, column := range columns {
		quoted[i] = "`" + column + "`"
	}
	return strings.Join(quoted, ",")
}
func isContentTable(table string) bool { return table != "Treatment" && allowedContentTable(table) }
