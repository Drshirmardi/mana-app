CREATE TABLE IF NOT EXISTS AdminSubscriptionChanges (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    phone TEXT NOT NULL,
    action TEXT NOT NULL,
    previousExpiresAt TEXT,
    newExpiresAt TEXT NOT NULL,
    reason TEXT NOT NULL,
    createdAt TEXT NOT NULL
);
CREATE INDEX IF NOT EXISTS AdminSubscriptionChanges_phone_id ON AdminSubscriptionChanges(phone, id DESC);
