ALTER TABLE `ManaPaymentOrders`
  ADD COLUMN `retryOfOrderId` char(32) DEFAULT NULL,
  ADD COLUMN `retryRootOrderId` char(32) DEFAULT NULL,
  ADD COLUMN `duplicateReviewAt` datetime DEFAULT NULL,
  ADD UNIQUE KEY `ManaPaymentOrders_retryOfOrderId` (`retryOfOrderId`),
  ADD KEY `ManaPaymentOrders_retryRootOrderId` (`retryRootOrderId`);
