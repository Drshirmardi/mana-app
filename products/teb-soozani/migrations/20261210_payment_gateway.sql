CREATE TABLE IF NOT EXISTS `ManaPaymentOrders` (
  `orderId` char(32) NOT NULL,
  `reference` varchar(128) NOT NULL,
  `phone` varchar(10) NOT NULL,
  `planId` tinyint unsigned NOT NULL,
  `requestKey` char(64) NOT NULL,
  `amount` bigint unsigned NOT NULL,
  `currency` char(3) NOT NULL DEFAULT 'IRR',
  `durationDays` smallint unsigned NOT NULL,
  `status` varchar(32) NOT NULL DEFAULT 'CREATING',
  `gatewayPaymentId` varchar(191) DEFAULT NULL,
  `gatewayStatus` varchar(32) DEFAULT NULL,
  `createdAt` datetime NOT NULL,
  `updatedAt` datetime NOT NULL,
  `verifiedAt` datetime DEFAULT NULL,
  PRIMARY KEY (`orderId`),
  UNIQUE KEY `ManaPaymentOrders_reference` (`reference`),
  UNIQUE KEY `ManaPaymentOrders_phone_request` (`phone`, `requestKey`),
  UNIQUE KEY `ManaPaymentOrders_gatewayPaymentId` (`gatewayPaymentId`),
  KEY `ManaPaymentOrders_phone_status` (`phone`, `status`),
  KEY `ManaPaymentOrders_createdAt` (`createdAt`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `ManaPaymentWebhookEvents` (
  `eventId` varchar(191) NOT NULL,
  `paymentId` varchar(191) NOT NULL,
  `reference` varchar(128) NOT NULL,
  `eventType` varchar(64) NOT NULL,
  `receivedAt` datetime NOT NULL,
  `processedAt` datetime DEFAULT NULL,
  PRIMARY KEY (`eventId`),
  KEY `ManaPaymentWebhookEvents_paymentId` (`paymentId`),
  KEY `ManaPaymentWebhookEvents_reference` (`reference`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
