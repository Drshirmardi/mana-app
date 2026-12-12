ALTER TABLE `ManaPaymentOrders`
  ADD COLUMN `failureReason` varchar(32) DEFAULT NULL AFTER `gatewayStatus`;
