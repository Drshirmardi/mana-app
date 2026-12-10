CREATE TABLE IF NOT EXISTS `AuthOtpChallenges` (
  `phone` varchar(10) NOT NULL,
  `codeHash` char(64) NOT NULL,
  `createdAt` datetime NOT NULL,
  `expiresAt` datetime NOT NULL,
  `attempts` tinyint unsigned NOT NULL DEFAULT 0,
  `lastSentAt` datetime NOT NULL,
  `dailyWindowStartedAt` datetime NOT NULL,
  `dailySendCount` tinyint unsigned NOT NULL DEFAULT 1,
  PRIMARY KEY (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `AuthRateLimits` (
  `rateKey` char(64) NOT NULL,
  `windowStartedAt` datetime NOT NULL,
  `requestCount` smallint unsigned NOT NULL,
  PRIMARY KEY (`rateKey`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `ApiTokens` (
  `tokenHash` char(64) NOT NULL,
  `phone` varchar(10) NOT NULL,
  `createdAt` datetime NOT NULL,
  `expiresAt` datetime NOT NULL,
  `revokedAt` datetime DEFAULT NULL,
  PRIMARY KEY (`tokenHash`),
  KEY `ApiTokens_phone` (`phone`),
  KEY `ApiTokens_expiresAt` (`expiresAt`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `AppPlan` (
  `id` tinyint unsigned NOT NULL,
  `price` bigint unsigned NOT NULL DEFAULT 0,
  `durationDays` smallint unsigned NOT NULL DEFAULT 365,
  `enabled` tinyint(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO `AppPlan` (`id`, `price`, `durationDays`, `enabled`) VALUES (1, 0, 365, 1);

CREATE TABLE IF NOT EXISTS `AppEntitlements` (
  `phone` varchar(10) NOT NULL,
  `startsAt` datetime NOT NULL,
  `expiresAt` datetime NOT NULL,
  `updatedAt` datetime NOT NULL,
  PRIMARY KEY (`phone`),
  KEY `AppEntitlements_expiresAt` (`expiresAt`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `PaymentTransactions` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `provider` varchar(32) NOT NULL,
  `providerTransactionId` varchar(191) NOT NULL,
  `phone` varchar(10) NOT NULL,
  `amount` bigint unsigned NOT NULL,
  `status` varchar(24) NOT NULL,
  `createdAt` datetime NOT NULL,
  `verifiedAt` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `PaymentTransactions_providerTxn` (`provider`, `providerTransactionId`),
  KEY `PaymentTransactions_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `MediaAssets` (
  `id` char(32) NOT NULL,
  `fileName` varchar(80) NOT NULL,
  `mimeType` varchar(32) NOT NULL,
  `createdAt` datetime NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
