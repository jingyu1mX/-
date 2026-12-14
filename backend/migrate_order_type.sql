-- ============================================
-- 订单类型：区分「营地预约」与「仅租物品」
-- 老数据默认按营地预约处理
-- ============================================

SET @col := (SELECT COUNT(*) FROM information_schema.columns
             WHERE table_schema = DATABASE() AND table_name = 'order' AND column_name = 'order_type');
SET @ddl := IF(@col = 0,
  'ALTER TABLE `order` ADD COLUMN order_type VARCHAR(20) NOT NULL DEFAULT ''营地预约'' COMMENT ''营地预约/物品租借'' AFTER total_price',
  'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
