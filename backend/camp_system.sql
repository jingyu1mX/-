-- 露营地在线预约管理系统数据库脚本
CREATE DATABASE IF NOT EXISTS camp_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE camp_system;

-- 1. 管理员表
CREATE TABLE IF NOT EXISTS admin (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '管理员ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '账号',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) COMMENT '联系电话',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- 2. 普通用户表
CREATE TABLE IF NOT EXISTS user (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '账号',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    name VARCHAR(50) COMMENT '姓名',
    gender VARCHAR(10) COMMENT '性别',
    phone VARCHAR(20) COMMENT '联系电话',
    avatar VARCHAR(255) COMMENT '头像',
    status TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='普通用户表';

-- 3. 营地分类表
CREATE TABLE IF NOT EXISTS category (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    icon VARCHAR(255) COMMENT '图标',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='营地分类表';

-- 4. 营地表
CREATE TABLE IF NOT EXISTS camp (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '营地ID',
    name VARCHAR(100) NOT NULL COMMENT '营地名称',
    category_id INT COMMENT '分类ID',
    region VARCHAR(50) COMMENT '所在地区',
    address VARCHAR(255) COMMENT '详细地址',
    longitude DECIMAL(10,6) COMMENT '经度',
    latitude DECIMAL(10,6) COMMENT '纬度',
    price DECIMAL(10,2) COMMENT '价格(每晚)',
    cover_image VARCHAR(255) COMMENT '封面图',
    images TEXT COMMENT '多图(逗号分隔URL)',
    intro TEXT COMMENT '营地介绍',
    facilities VARCHAR(500) COMMENT '配套设施(逗号分隔)',
    notices TEXT COMMENT '注意事项',
    price_desc TEXT COMMENT '价格说明',
    status TINYINT DEFAULT 1 COMMENT '状态 0下架 1上架',
    views INT DEFAULT 0 COMMENT '浏览量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (category_id) REFERENCES category(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='营地信息表';

-- 5. 轮播图表
CREATE TABLE IF NOT EXISTS banner (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '轮播图ID',
    title VARCHAR(100) COMMENT '标题',
    image VARCHAR(255) NOT NULL COMMENT '图片',
    link VARCHAR(255) COMMENT '跳转链接',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='轮播图表';

-- 6. 公告/须知表
CREATE TABLE IF NOT EXISTS notice (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '公告ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    type VARCHAR(20) DEFAULT '公告' COMMENT '类型: 公告/须知',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告须知表';

-- 7. 预约订单表
CREATE TABLE IF NOT EXISTS `order` (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
    user_id INT NOT NULL COMMENT '用户ID',
    camp_id INT NOT NULL COMMENT '营地ID',
    check_in_date DATE NOT NULL COMMENT '入住日期',
    check_out_date DATE NOT NULL COMMENT '离店日期',
    person_count INT NOT NULL COMMENT '入住人数',
    contact_name VARCHAR(50) NOT NULL COMMENT '联系人',
    contact_phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    total_price DECIMAL(10,2) NOT NULL COMMENT '总价',
    status VARCHAR(20) DEFAULT '待支付' COMMENT '状态: 待支付/已预约/已完成/已取消',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (camp_id) REFERENCES camp(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约订单表';

-- ============ 测试数据 ============
INSERT INTO admin (username, password, name, phone) VALUES
('admin', '$2a$10$7J5nMjAxc2gj6Hox5fXeHOfC2WFQcoMrCFmxJHD4joySoblIPuX5C', '系统管理员', '13800138000');

INSERT INTO user (username, password, name, gender, phone, status) VALUES
('user1', '$2a$10$OGdHTYpEHK5irABxjQ.MAO5Q1AVJxdz2ZUWkHd7WiH6kAtthYZVMm', '张三', '男', '13800138001', 1),
('user2', '$2a$10$OGdHTYpEHK5irABxjQ.MAO5Q1AVJxdz2ZUWkHd7WiH6kAtthYZVMm', '李四', '女', '13800138002', 1),
('user3', '$2a$10$OGdHTYpEHK5irABxjQ.MAO5Q1AVJxdz2ZUWkHd7WiH6kAtthYZVMm', '王五', '男', '13800138003', 0);

INSERT INTO category (name, icon, sort) VALUES
('山地露营', 'Mountain', 1),
('湖畔露营', 'Water', 2),
('森林露营', 'Forest', 3),
('草原露营', 'Grass', 4),
('沙漠露营', 'Sunny', 5);

INSERT INTO camp (name, category_id, region, address, longitude, latitude, price, cover_image, images, intro, facilities, notices, price_desc, status, views) VALUES
('云顶山星空营地', 1, '北京', '北京市密云区云顶山风景区', 116.842016, 40.632044, 388.00, '/images/camp1.jpg', '/images/camp1-1.jpg,/images/camp1-2.jpg,/images/camp1-3.jpg', '云顶山星空营地位于密云山区，海拔1200米，远离城市光污染，是观星爱好者的天堂。营地配备完善设施，提供帐篷租赁服务。', '停车场,卫生间,热水淋浴,烧烤区,WiFi,电源', '请勿携带明火进入林区，夜间注意保暖，建议携带防潮垫。', '按晚计费，含场地费与基础服务费，节假日需提前3天预订。', 1, 356),
('太湖明月湖畔营地', 2, '江苏', '苏州市吴中区太湖明月湾', 120.092676, 31.223078, 288.00, '/images/camp2.jpg', '/images/camp2-1.jpg,/images/camp2-2.jpg,/images/camp2-3.jpg', '太湖明月湖畔营地依水而建，可垂钓、观日落、赏明月。湖景营地让你尽享江南水乡的宁静夜晚。', '停车场,卫生间,淋浴,垂钓区,烧烤区,WiFi', '近水活动请穿救生衣，夜间湖边湿滑，儿童需家长陪同。', '按晚计费，垂钓需另购许可证，淡旺季价格浮动。', 1, 289),
('松林秘境森林营地', 3, '浙江', '杭州市临安区天目山松林谷', 119.484762, 30.316866, 328.00, '/images/camp3.jpg', '/images/camp3-1.jpg,/images/camp3-2.jpg,/images/camp3-3.jpg', '松林秘境藏于天目山深处，负氧离子含量极高，是天然的森林氧吧。营地提供树屋帐篷与平台帐篷两种选择。', '停车场,卫生间,热水,烧烤区,WiFi,电源,儿童游乐区', '林区禁止吸烟，注意防蚊虫叮咬，垃圾请分类投放。', '按晚计费，含早餐券一张，树屋帐篷需加收100元/晚。', 1, 412),
('呼伦贝尔草原营地', 4, '内蒙古', '呼伦贝尔市陈巴尔虎旗草原', 119.423158, 49.352183, 358.00, '/images/camp4.jpg', '/images/camp4-1.jpg,/images/camp4-2.jpg,/images/camp4-3.jpg', '广袤的呼伦贝尔大草原，一望无际的绿色海洋。营地提供蒙古包住宿与草原骑行、篝火晚会等项目。', '停车场,卫生间,淋浴,烧烤区,篝火区,WiFi,马场', '草原昼夜温差大请备厚外套，篝火需在指定区域，尊重当地民俗。', '按晚计费，含草原晚餐一份，篝火晚会需提前预约。', 1, 528),
('腾格里沙漠营地', 5, '宁夏', '中卫市沙坡头区腾格里沙漠边缘', 105.190158, 37.290636, 468.00, '/images/camp5.jpg', '/images/camp5-1.jpg,/images/camp5-2.jpg,/images/camp5-3.jpg', '腾格里沙漠营地紧邻沙坡头，可体验沙漠越野、滑沙、骆驼骑行。夜晚沙漠星空震撼无比。', '停车场,卫生间,淋浴,烧烤区,篝火区,WiFi,沙漠装备租赁', '沙漠日晒强烈请做好防晒，沙尘暴天气听从指挥撤离，勿独自远行。', '按晚计费，含沙漠装备租赁基础包，越野项目另付费。', 1, 267);

INSERT INTO banner (title, image, link, sort, status) VALUES
('星空下的露营盛宴', '/images/banner1.jpg', '/camp/list', 1, 1),
('草原与自由', '/images/banner2.jpg', '/camp/list', 2, 1),
('湖畔宁静时光', '/images/banner3.jpg', '/camp/list', 3, 1);

INSERT INTO notice (title, content, type) VALUES
('2026国庆露营季开启预订', '亲爱的露营爱好者，2026国庆黄金周营地预订已正式开启。云顶山星空营地、呼伦贝尔草原营地等热门营位有限，请尽早下单锁定心仪日期。国庆期间各营地准备了篝火晚会、观星活动等精彩内容，期待您的到来。', '公告'),
('露营安全须知', '1. 营地内严禁使用明火（指定烧烤区除外）。\n2. 夜间活动请携带手电筒，注意营地边界。\n3. 近水营地请照看好儿童，戏水需穿救生衣。\n4. 沙漠/草原营地昼夜温差大，请备足御寒衣物。\n5. 保护环境，垃圾请分类投放至指定区域。\n6. 如遇恶劣天气，请听从工作人员指挥有序撤离。', '须知'),
('营地退订规则说明', '订单生成后未支付的可在24小时内自动取消。已支付订单如需取消，请提前48小时联系客服，可全额退款；48小时内取消将扣除20%手续费。如因不可抗力（极端天气、地质灾害等）取消，全额退款。', '公告');

INSERT INTO `order` (order_no, user_id, camp_id, check_in_date, check_out_date, person_count, contact_name, contact_phone, total_price, status, remark) VALUES
('C20260901001', 1, 1, '2026-10-01', '2026-10-03', 2, '张三', '13800138001', 776.00, '已完成', '希望靠近观星区'),
('C20260905002', 2, 3, '2026-10-02', '2026-10-04', 3, '李四', '13800138002', 656.00, '已预约', NULL),
('C20260908003', 1, 4, '2026-09-28', '2026-09-30', 4, '张三', '13800138001', 716.00, '待支付', NULL),
('C20260910004', 3, 2, '2026-09-15', '2026-09-17', 2, '王五', '13800138003', 576.00, '已取消', '临时有事'),
('C20260815005', 2, 5, '2026-08-20', '2026-08-22', 2, '李四', '13800138002', 936.00, '已完成', NULL),
('C20260820006', 1, 3, '2026-08-25', '2026-08-27', 2, '张三', '13800138001', 656.00, '已完成', NULL);
