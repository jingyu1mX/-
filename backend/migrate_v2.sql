USE camp_system;

-- user 表只加 role 和 email（avatar 已存在）
SET @sql = (SELECT IF(
  EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='camp_system' AND TABLE_NAME='user' AND COLUMN_NAME='role'),
  'SELECT 1',
  'ALTER TABLE user ADD COLUMN role ENUM(''user'',''merchant'') NOT NULL DEFAULT ''user'' COMMENT ''角色'' AFTER password'
));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = (SELECT IF(
  EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='camp_system' AND TABLE_NAME='user' AND COLUMN_NAME='email'),
  'SELECT 1',
  'ALTER TABLE user ADD COLUMN email VARCHAR(100) NULL AFTER avatar'
));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- camp 表加新字段
SET @sql = (SELECT IF(
  EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='camp_system' AND TABLE_NAME='camp' AND COLUMN_NAME='merchant_id'),
  'SELECT 1',
  'ALTER TABLE camp ADD COLUMN merchant_id INT NULL COMMENT ''所属商户(user.id)'''
));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = (SELECT IF(
  EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='camp_system' AND TABLE_NAME='camp' AND COLUMN_NAME='avg_rating'),
  'SELECT 1',
  'ALTER TABLE camp ADD COLUMN avg_rating DECIMAL(3,2) NOT NULL DEFAULT 0.00, ADD COLUMN favorite_count INT NOT NULL DEFAULT 0, ADD COLUMN comment_count INT NOT NULL DEFAULT 0, ADD COLUMN deleted TINYINT NOT NULL DEFAULT 0'
));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- order 表加逻辑删除
SET @sql = (SELECT IF(
  EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='camp_system' AND TABLE_NAME='order' AND COLUMN_NAME='deleted'),
  'SELECT 1',
  'ALTER TABLE `order` ADD COLUMN deleted TINYINT NOT NULL DEFAULT 0'
));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 新表
CREATE TABLE IF NOT EXISTS region (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(64) NOT NULL, parent_id INT DEFAULT 0, sort INT DEFAULT 0,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP, update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS favorite (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL, camp_id INT NOT NULL,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_camp (user_id, camp_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS comment (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL, camp_id INT NOT NULL, order_id INT NOT NULL,
  rating TINYINT NOT NULL, content VARCHAR(1000) NOT NULL, status TINYINT NOT NULL DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP, update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_camp (camp_id), KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS merchant_apply (
  id INT AUTO_INCREMENT PRIMARY KEY, user_id INT NOT NULL,
  camp_name VARCHAR(100) NOT NULL, contact_name VARCHAR(50) NOT NULL, contact_phone VARCHAR(20) NOT NULL,
  region_id INT NULL, license_no VARCHAR(64) NULL, license_img VARCHAR(500) NULL, reason VARCHAR(500) NULL,
  status TINYINT NOT NULL DEFAULT 0, reject_reason VARCHAR(500) NULL,
  audit_user_id INT NULL, audit_time DATETIME NULL,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP, update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- region 种子
INSERT INTO region (id, name, parent_id, sort) VALUES
(1, '北京·密云', 0, 1), (2, '北京·怀柔', 0, 2), (3, '江苏·南京', 0, 3),
(4, '内蒙古·呼伦贝尔', 0, 4), (5, '甘肃·敦煌', 0, 5)
ON DUPLICATE KEY UPDATE name=VALUES(name);

SELECT 'Migration done' AS result;
