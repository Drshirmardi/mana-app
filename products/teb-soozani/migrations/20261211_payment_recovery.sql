ALTER TABLE `ManaPaymentOrders`
  ADD COLUMN `gatewayCreateBody` varbinary(8192) DEFAULT NULL;

CREATE TABLE IF NOT EXISTS `ManaPaymentRequests` (
  `phone` varchar(10) NOT NULL,
  `requestKey` char(64) NOT NULL,
  `orderId` char(32) NOT NULL,
  PRIMARY KEY (`phone`, `requestKey`),
  KEY `ManaPaymentRequests_orderId` (`orderId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `ManaPaymentRequests` (`phone`, `requestKey`, `orderId`)
SELECT `phone`, `requestKey`, `orderId` FROM `ManaPaymentOrders`
ON DUPLICATE KEY UPDATE `requestKey` = `ManaPaymentRequests`.`requestKey`;
