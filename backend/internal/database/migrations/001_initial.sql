PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS AuthOtpChallenges (
  phone TEXT PRIMARY KEY NOT NULL,
  codeHash TEXT NOT NULL,
  createdAt TEXT NOT NULL,
  expiresAt TEXT NOT NULL,
  attempts INTEGER NOT NULL DEFAULT 0,
  lastSentAt TEXT NOT NULL,
  dailyWindowStartedAt TEXT NOT NULL,
  dailySendCount INTEGER NOT NULL DEFAULT 1
);
CREATE TABLE IF NOT EXISTS AuthRateLimits (
  rateKey TEXT PRIMARY KEY NOT NULL,
  windowStartedAt TEXT NOT NULL,
  requestCount INTEGER NOT NULL
);
CREATE TABLE IF NOT EXISTS ApiTokens (
  tokenHash TEXT PRIMARY KEY NOT NULL,
  phone TEXT NOT NULL,
  createdAt TEXT NOT NULL,
  expiresAt TEXT NOT NULL,
  revokedAt TEXT
);
CREATE INDEX IF NOT EXISTS ApiTokens_phone ON ApiTokens(phone);
CREATE INDEX IF NOT EXISTS ApiTokens_expiresAt ON ApiTokens(expiresAt);
CREATE TABLE IF NOT EXISTS AppPlan (
  id INTEGER PRIMARY KEY CHECK(id = 1),
  price INTEGER NOT NULL DEFAULT 0,
  durationDays INTEGER NOT NULL DEFAULT 365,
  enabled INTEGER NOT NULL DEFAULT 1
);
INSERT OR IGNORE INTO AppPlan(id, price, durationDays, enabled) VALUES(1, 0, 365, 1);
CREATE TABLE IF NOT EXISTS AppEntitlements (
  phone TEXT PRIMARY KEY NOT NULL,
  startsAt TEXT NOT NULL,
  expiresAt TEXT NOT NULL,
  updatedAt TEXT NOT NULL
);
CREATE INDEX IF NOT EXISTS AppEntitlements_expiresAt ON AppEntitlements(expiresAt);
CREATE TABLE IF NOT EXISTS PaymentTransactions (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  provider TEXT NOT NULL,
  providerTransactionId TEXT NOT NULL,
  phone TEXT NOT NULL,
  amount INTEGER NOT NULL,
  status TEXT NOT NULL,
  createdAt TEXT NOT NULL,
  verifiedAt TEXT,
  UNIQUE(provider, providerTransactionId)
);
CREATE INDEX IF NOT EXISTS PaymentTransactions_phone ON PaymentTransactions(phone);
CREATE TABLE IF NOT EXISTS ManaPaymentOrders (
  orderId TEXT PRIMARY KEY NOT NULL,
  reference TEXT NOT NULL UNIQUE,
  phone TEXT NOT NULL,
  planId INTEGER NOT NULL,
  requestKey TEXT NOT NULL,
  amount INTEGER NOT NULL,
  currency TEXT NOT NULL DEFAULT 'IRR',
  durationDays INTEGER NOT NULL,
  status TEXT NOT NULL DEFAULT 'CREATING',
  gatewayPaymentId TEXT UNIQUE,
  gatewayStatus TEXT,
  gatewayCreateBody BLOB,
  retryOfOrderId TEXT UNIQUE,
  retryRootOrderId TEXT,
  duplicateReviewAt TEXT,
  failureReason TEXT,
  createdAt TEXT NOT NULL,
  updatedAt TEXT NOT NULL,
  verifiedAt TEXT
);
CREATE INDEX IF NOT EXISTS ManaPaymentOrders_phone_status ON ManaPaymentOrders(phone, status);
CREATE INDEX IF NOT EXISTS ManaPaymentOrders_createdAt ON ManaPaymentOrders(createdAt);
CREATE TABLE IF NOT EXISTS ManaPaymentRequests (
  phone TEXT NOT NULL,
  requestKey TEXT NOT NULL,
  orderId TEXT NOT NULL REFERENCES ManaPaymentOrders(orderId),
  PRIMARY KEY(phone, requestKey)
);
CREATE TABLE IF NOT EXISTS ManaPaymentWebhookEvents (
  eventId TEXT PRIMARY KEY NOT NULL,
  paymentId TEXT NOT NULL,
  reference TEXT NOT NULL,
  eventType TEXT NOT NULL,
  receivedAt TEXT NOT NULL,
  processedAt TEXT
);
CREATE INDEX IF NOT EXISTS ManaPaymentWebhookEvents_paymentId ON ManaPaymentWebhookEvents(paymentId);
CREATE INDEX IF NOT EXISTS ManaPaymentWebhookEvents_reference ON ManaPaymentWebhookEvents(reference);
CREATE TABLE IF NOT EXISTS MediaAssets (
  id TEXT PRIMARY KEY NOT NULL,
  fileName TEXT NOT NULL,
  mimeType TEXT NOT NULL,
  sha256 TEXT NOT NULL DEFAULT '',
  size INTEGER NOT NULL DEFAULT 0,
  createdAt TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS ManaPublicIcons (
  mediaId TEXT PRIMARY KEY NOT NULL REFERENCES MediaAssets(id)
);
CREATE TABLE IF NOT EXISTS ManaContent (
  singleton INTEGER PRIMARY KEY CHECK(singleton = 1),
  version TEXT NOT NULL,
  contentJson BLOB NOT NULL,
  contentGzip BLOB NOT NULL DEFAULT X'',
  publishedAt TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS AdminUsers (
  username TEXT PRIMARY KEY NOT NULL,
  passwordHash TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS ManaContentPublishEvents (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  version TEXT,
  status TEXT NOT NULL,
  message TEXT NOT NULL DEFAULT '',
  createdAt TEXT NOT NULL
);
