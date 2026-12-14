-- ============================================
-- 营地物品租借模块
-- 1) camp_item  每个营地可租借的物品（帐篷、厚外套等）
-- 2) order_item 订单中的租借物品明细
-- 3) order.item_total 订单物品租借小计
-- ============================================

CREATE TABLE IF NOT EXISTS camp_item (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  camp_id     INT NOT NULL COMMENT '所属营地 camp.id',
  name        VARCHAR(100) NOT NULL COMMENT '物品名称',
  description VARCHAR(500) NULL COMMENT '物品说明',
  image       VARCHAR(500) NULL COMMENT '图片地址',
  price       DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '每日租金',
  stock       INT NOT NULL DEFAULT 10 COMMENT '可租数量',
  status      TINYINT NOT NULL DEFAULT 1 COMMENT '1上架 0下架',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_camp (camp_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='营地租借物品';

CREATE TABLE IF NOT EXISTS order_item (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  order_id    INT NOT NULL COMMENT '订单 order.id',
  item_id     INT NOT NULL COMMENT '物品 camp_item.id',
  item_name   VARCHAR(100) NOT NULL COMMENT '下单时物品名称快照',
  item_price  DECIMAL(10,2) NOT NULL COMMENT '下单时单价快照',
  quantity    INT NOT NULL DEFAULT 1 COMMENT '租借数量',
  days        INT NOT NULL DEFAULT 1 COMMENT '租借天数',
  subtotal    DECIMAL(10,2) NOT NULL COMMENT '小计 = 单价 * 数量 * 天数',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单租借物品明细';

-- 幂等添加 order.item_total
SET @col := (SELECT COUNT(*) FROM information_schema.columns
             WHERE table_schema = DATABASE() AND table_name = 'order' AND column_name = 'item_total');
SET @ddl := IF(@col = 0,
  'ALTER TABLE `order` ADD COLUMN item_total DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT ''物品租借小计'' AFTER total_price',
  'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ---------- 初始化示例数据（仅当表为空时插入） ----------
INSERT INTO camp_item (camp_id, name, description, price, stock, status)
SELECT * FROM (
  SELECT 1 AS cid, '双人帐篷' AS n, '防风防雨，含地布与营钉，适合 2 人过夜' AS d, 45.00 AS p, 20 AS s, 1 AS st
  UNION ALL SELECT 1, '登山杖', '铝合金可伸缩，一对装', 15.00, 30, 1
  UNION ALL SELECT 1, '加厚防潮垫', '隔湿保暖，单人尺寸', 10.00, 40, 1
  UNION ALL SELECT 1, '冲锋衣外套', '防风防水，S-XXL 可选', 35.00, 15, 1
  UNION ALL SELECT 2, '双人帐篷', '水岸防风款，含防雨罩', 45.00, 18, 1
  UNION ALL SELECT 2, '皮划艇', '双人充气艇，含船桨与救生衣', 120.00, 6, 1
  UNION ALL SELECT 2, '救生衣', '成人款，尺码可选', 12.00, 40, 1
  UNION ALL SELECT 2, '便携烧烤架', '含烤网与炭夹', 30.00, 12, 1
  UNION ALL SELECT 3, '双人帐篷', '森林防虫款，含纱网内帐', 45.00, 22, 1
  UNION ALL SELECT 3, '保暖睡袋', '可抵御 5℃ 低温', 25.00, 20, 1
  UNION ALL SELECT 3, '露营灯', '充电式，续航 12 小时', 8.00, 50, 1
  UNION ALL SELECT 3, '户外吊床', '含绑带，承重 150kg', 18.00, 15, 1
  UNION ALL SELECT 4, '双人帐篷', '草原大风款，加粗营杆', 48.00, 20, 1
  UNION ALL SELECT 4, '天幕', '4×4m 遮阳天幕，含支撑杆', 55.00, 10, 1
  UNION ALL SELECT 4, '折叠桌椅套装', '一桌四椅，铝合金轻量', 40.00, 12, 1
  UNION ALL SELECT 4, '加厚毛毯', '夜间保暖，双人尺寸', 20.00, 18, 1
  UNION ALL SELECT 5, '双人帐篷', '观星款，顶部可开窗', 50.00, 15, 1
  UNION ALL SELECT 5, '天文望远镜', '入门级，含三脚架', 80.00, 5, 1
  UNION ALL SELECT 5, '极寒睡袋', '可抵御 -5℃ 低温', 35.00, 20, 1
  UNION ALL SELECT 5, '大容量移动电源', '50000mAh，支持快充', 25.00, 10, 1
  UNION ALL SELECT 6, '双人帐篷', '武功山防风防雨款', 50.00, 20, 1
  UNION ALL SELECT 6, '厚羽绒服', '高海拔保暖必备，L-XXL', 40.00, 15, 1
  UNION ALL SELECT 6, '登山杖', '一对装，含雪托', 15.00, 30, 1
  UNION ALL SELECT 6, '加厚防潮垫', '隔湿保暖', 10.00, 35, 1
  UNION ALL SELECT 7, '双人帐篷', '三清山云雾防潮款', 50.00, 18, 1
  UNION ALL SELECT 7, '冲锋衣外套', '防风防水，含抓绒内胆', 38.00, 20, 1
  UNION ALL SELECT 7, '登山杖', '一对装', 15.00, 25, 1
  UNION ALL SELECT 7, '头灯', '夜爬必备，含电池', 8.00, 40, 1
  UNION ALL SELECT 8, '双人帐篷', '望仙谷崖边防潮款', 52.00, 16, 1
  UNION ALL SELECT 8, '保暖外套', '夜间防寒', 32.00, 20, 1
  UNION ALL SELECT 8, '露营灯', '充电式氛围灯', 8.00, 45, 1
  UNION ALL SELECT 8, '防滑鞋套', '湿滑栈道专用', 6.00, 50, 1
) t
WHERE NOT EXISTS (SELECT 1 FROM camp_item LIMIT 1);
