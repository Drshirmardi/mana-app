-- The legacy image manager stores reusable guidance images in Treatment.
-- Keeping this table lets the Go panel edit those rows after a clean install.
CREATE TABLE IF NOT EXISTS Treatment (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  title TEXT NOT NULL DEFAULT '',
  imageUrls TEXT NOT NULL DEFAULT '[]'
);
