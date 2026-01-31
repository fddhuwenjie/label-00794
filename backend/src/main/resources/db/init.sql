-- 强制设置字符集
SET NAMES 'utf8mb4';
SET CHARACTER_SET_CLIENT = utf8mb4;
SET CHARACTER_SET_CONNECTION = utf8mb4;
SET CHARACTER_SET_RESULTS = utf8mb4;

-- 创建数据库
CREATE DATABASE IF NOT EXISTS taxi_db 
  DEFAULT CHARACTER SET utf8mb4 
  COLLATE utf8mb4_unicode_ci;

USE taxi_db;

-- ========================================
-- 系统用户表
-- ========================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像',
    role ENUM('SUPER_ADMIN', 'COMPANY_ADMIN', 'DRIVER', 'PASSENGER') NOT NULL COMMENT '角色',
    status TINYINT DEFAULT 1 COMMENT '状态:0禁用,1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- ========================================
-- 司机表
-- ========================================
DROP TABLE IF EXISTS driver;
CREATE TABLE driver (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT COMMENT '关联用户ID',
    name VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '姓名',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    id_card VARCHAR(18) COMMENT '身份证号',
    id_card_front VARCHAR(255) COMMENT '身份证正面',
    id_card_back VARCHAR(255) COMMENT '身份证背面',
    license_no VARCHAR(50) COMMENT '驾驶证号',
    license_image VARCHAR(255) COMMENT '驾驶证图片',
    qualification_no VARCHAR(50) COMMENT '从业资格证号',
    qualification_image VARCHAR(255) COMMENT '从业资格证图片',
    license_type VARCHAR(10) COMMENT '驾驶证类型',
    license_expiry DATE COMMENT '驾驶证有效期',
    audit_status ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING' COMMENT '审核状态',
    audit_remark VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '审核备注',
    audit_time DATETIME COMMENT '审核时间',
    work_status ENUM('OFFLINE', 'ONLINE', 'BUSY') DEFAULT 'OFFLINE' COMMENT '工作状态',
    rating DECIMAL(2,1) DEFAULT 5.0 COMMENT '评分',
    total_orders INT DEFAULT 0 COMMENT '总订单数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='司机表';

-- ========================================
-- 车辆表
-- ========================================
DROP TABLE IF EXISTS vehicle;
CREATE TABLE vehicle (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    plate_no VARCHAR(20) NOT NULL UNIQUE COMMENT '车牌号',
    brand VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '品牌',
    model VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '型号',
    color VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '颜色',
    vehicle_type VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '车辆类型',
    seats INT DEFAULT 4 COMMENT '座位数',
    vin VARCHAR(50) COMMENT '车架号',
    engine_no VARCHAR(50) COMMENT '发动机号',
    driver_id BIGINT COMMENT '绑定司机ID',
    status ENUM('AVAILABLE', 'IN_USE', 'MAINTENANCE') DEFAULT 'AVAILABLE' COMMENT '状态',
    license_image VARCHAR(255) COMMENT '行驶证照片',
    insurance_expiry DATE COMMENT '保险到期日',
    inspection_expiry DATE COMMENT '年检到期日',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='车辆表';

-- ========================================
-- 订单表
-- ========================================
DROP TABLE IF EXISTS `order`;
CREATE TABLE `order` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(32) NOT NULL UNIQUE COMMENT '订单号',
    passenger_id BIGINT COMMENT '乘客ID',
    passenger_name VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '乘客姓名',
    passenger_phone VARCHAR(20) COMMENT '乘客电话',
    driver_id BIGINT COMMENT '司机ID',
    vehicle_id BIGINT COMMENT '车辆ID',
    start_address VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '起点地址',
    start_lng DECIMAL(10,6) COMMENT '起点经度',
    start_lat DECIMAL(10,6) COMMENT '起点纬度',
    end_address VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '终点地址',
    end_lng DECIMAL(10,6) COMMENT '终点经度',
    end_lat DECIMAL(10,6) COMMENT '终点纬度',
    district_code VARCHAR(20) COMMENT '区域编码',
    district_name VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '区域名称',
    estimated_distance DECIMAL(10,2) COMMENT '预估距离(km)',
    actual_distance DECIMAL(10,2) COMMENT '实际距离(km)',
    estimated_fare DECIMAL(10,2) COMMENT '预估费用',
    actual_fare DECIMAL(10,2) COMMENT '实际费用',
    status ENUM('PENDING', 'ACCEPTED', 'ARRIVED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING' COMMENT '订单状态',
    cancel_reason VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '取消原因',
    cancel_time DATETIME COMMENT '取消时间',
    order_time DATETIME COMMENT '下单时间',
    accept_time DATETIME COMMENT '接单时间',
    arrive_time DATETIME COMMENT '到达时间',
    start_time DATETIME COMMENT '开始时间',
    complete_time DATETIME COMMENT '完成时间',
    passenger_rating INT COMMENT '乘客评分',
    passenger_comment VARCHAR(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '乘客评价',
    driver_rating INT COMMENT '司机评分',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- ========================================
-- 其他表
-- ========================================
DROP TABLE IF EXISTS driver_location;
CREATE TABLE driver_location (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    driver_id BIGINT NOT NULL,
    lng DECIMAL(10,6) NOT NULL,
    lat DECIMAL(10,6) NOT NULL,
    speed DECIMAL(5,2),
    direction INT,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_driver_id (driver_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

DROP TABLE IF EXISTS driver_track;
CREATE TABLE driver_track (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    driver_id BIGINT NOT NULL,
    order_id BIGINT,
    lng DECIMAL(10,6) NOT NULL,
    lat DECIMAL(10,6) NOT NULL,
    speed DECIMAL(5,2),
    record_time DATETIME NOT NULL,
    INDEX idx_driver_order (driver_id, order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

DROP TABLE IF EXISTS income_record;
CREATE TABLE income_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    driver_id BIGINT NOT NULL,
    order_id BIGINT,
    amount DECIMAL(10,2) NOT NULL,
    type ENUM('ORDER', 'BONUS', 'PENALTY', 'OTHER') DEFAULT 'ORDER',
    remark VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_driver_id (driver_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

DROP TABLE IF EXISTS district;
CREATE TABLE district (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    code VARCHAR(20) NOT NULL UNIQUE,
    parent_id BIGINT DEFAULT 0,
    level INT,
    center_lng DECIMAL(10,6),
    center_lat DECIMAL(10,6),
    sort INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

DROP TABLE IF EXISTS geofence;
CREATE TABLE geofence (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    type ENUM('STATION', 'AIRPORT', 'HOSPITAL', 'SCENIC', 'COMMERCIAL', 'OTHER'),
    center_lng DECIMAL(10,6),
    center_lat DECIMAL(10,6),
    radius INT,
    polygon TEXT,
    priority INT DEFAULT 0,
    status TINYINT DEFAULT 1,
    description VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

DROP TABLE IF EXISTS system_config;
CREATE TABLE system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(50) NOT NULL UNIQUE,
    config_value VARCHAR(500),
    description VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    config_type ENUM('STRING', 'NUMBER', 'BOOLEAN', 'JSON') DEFAULT 'STRING',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========================================
-- 插入初始数据
-- ========================================

-- 管理员 (密码: admin123)
INSERT INTO sys_user (username, password, real_name, phone, role, status) VALUES
('admin', '$2a$10$LAH82riNWDOkHF/RQnnVneFUJ2cSBl4blZuF4/UNe5PmpfOwXTAIu', '系统管理员', '13800000000', 'SUPER_ADMIN', 1),
('company_admin', '$2a$10$LAH82riNWDOkHF/RQnnVneFUJ2cSBl4blZuF4/UNe5PmpfOwXTAIu', '公司管理员', '13800000001', 'COMPANY_ADMIN', 1);

-- 司机 (密码: 123456)
INSERT INTO sys_user (username, password, real_name, phone, role, status) VALUES
('driver001', '$2a$10$Uz768.HQcyGhdle9aL5exud9rVFdb02/ivmi3wdqJY7IgDKFJkitW', '张师傅', '13900000001', 'DRIVER', 1),
('driver002', '$2a$10$Uz768.HQcyGhdle9aL5exud9rVFdb02/ivmi3wdqJY7IgDKFJkitW', '李师傅', '13900000002', 'DRIVER', 1),
('driver003', '$2a$10$Uz768.HQcyGhdle9aL5exud9rVFdb02/ivmi3wdqJY7IgDKFJkitW', '王师傅', '13900000003', 'DRIVER', 1),
('driver004', '$2a$10$Uz768.HQcyGhdle9aL5exud9rVFdb02/ivmi3wdqJY7IgDKFJkitW', '赵师傅', '13900000004', 'DRIVER', 1),
('driver005', '$2a$10$Uz768.HQcyGhdle9aL5exud9rVFdb02/ivmi3wdqJY7IgDKFJkitW', '钱师傅', '13900000005', 'DRIVER', 1);

-- 乘客 (密码: 123456)
INSERT INTO sys_user (username, password, real_name, phone, role, status) VALUES
('passenger001', '$2a$10$Uz768.HQcyGhdle9aL5exud9rVFdb02/ivmi3wdqJY7IgDKFJkitW', '张小明', '13800000010', 'PASSENGER', 1),
('passenger002', '$2a$10$Uz768.HQcyGhdle9aL5exud9rVFdb02/ivmi3wdqJY7IgDKFJkitW', '李小红', '13800000011', 'PASSENGER', 1),
('passenger003', '$2a$10$Uz768.HQcyGhdle9aL5exud9rVFdb02/ivmi3wdqJY7IgDKFJkitW', '王小强', '13800000012', 'PASSENGER', 1);

-- 司机信息
INSERT INTO driver (user_id, name, phone, id_card, license_no, audit_status, work_status, rating, total_orders) VALUES
(3, '张师傅', '13900000001', '440800199001011234', 'D440800199001011234', 'APPROVED', 'ONLINE', 4.8, 156),
(4, '李师傅', '13900000002', '440800199002022345', 'D440800199002022345', 'APPROVED', 'ONLINE', 4.6, 98),
(5, '王师傅', '13900000003', '440800199003033456', 'D440800199003033456', 'APPROVED', 'ONLINE', 4.9, 203),
(6, '赵师傅', '13900000004', '440800199004044567', 'D440800199004044567', 'APPROVED', 'BUSY', 4.7, 87),
(7, '钱师傅', '13900000005', '440800199005055678', 'D440800199005055678', 'PENDING', 'OFFLINE', 5.0, 0);

-- 车辆
INSERT INTO vehicle (plate_no, brand, model, color, vehicle_type, seats, driver_id, status) VALUES
('粤G-A12345', '丰田', '卡罗拉', '白色', '轿车', 4, 1, 'IN_USE'),
('粤G-B23456', '大众', '朗逸', '黑色', '轿车', 4, 2, 'IN_USE'),
('粤G-C34567', '本田', '雅阁', '银色', '轿车', 4, 3, 'IN_USE'),
('粤G-D45678', '日产', '轩逸', '白色', '轿车', 4, 4, 'IN_USE'),
('粤G-E56789', '别克', '英朗', '灰色', '轿车', 4, NULL, 'AVAILABLE'),
('粤G-F67890', '现代', '领动', '蓝色', '轿车', 4, NULL, 'AVAILABLE');

-- 区域
INSERT INTO district (name, code, parent_id, level, center_lng, center_lat, sort) VALUES
('湛江市', '440800', 0, 1, 110.3594, 21.2707, 1),
('赤坎区', '440802', 1, 2, 110.3659, 21.2660, 1),
('霞山区', '440803', 1, 2, 110.3983, 21.1919, 2),
('坡头区', '440804', 1, 2, 110.4553, 21.2447, 3),
('麻章区', '440811', 1, 2, 110.3342, 21.2634, 4);

-- 围栏
INSERT INTO geofence (name, type, center_lng, center_lat, radius, priority, status, description) VALUES
('湛江火车站', 'STATION', 110.3916, 21.1968, 500, 10, 1, '湛江站主站'),
('湛江西站', 'STATION', 110.2756, 21.3067, 500, 10, 1, '高铁西站'),
('吴川机场', 'AIRPORT', 110.5833, 21.2167, 1000, 10, 1, '湛江吴川国际机场'),
('中心医院', 'HOSPITAL', 110.3589, 21.1977, 300, 5, 1, '湛江中心人民医院'),
('金沙湾', 'SCENIC', 110.3580, 21.2800, 600, 3, 1, '金沙湾观海长廊');

-- 系统配置
INSERT INTO system_config (config_key, config_value, description, config_type) VALUES
('BASE_FARE', '10', '起步价(元)', 'NUMBER'),
('BASE_DISTANCE', '3', '起步里程(公里)', 'NUMBER'),
('PRICE_PER_KM', '2.5', '每公里单价(元)', 'NUMBER'),
('DRIVER_COMMISSION_RATE', '0.8', '司机分成比例', 'NUMBER'),
('DISPATCH_RADIUS', '3000', '派单半径(米)', 'NUMBER');

-- 订单
INSERT INTO `order` (order_no, passenger_id, passenger_name, passenger_phone, driver_id, vehicle_id, 
    start_address, start_lng, start_lat, end_address, end_lng, end_lat, 
    district_code, district_name, estimated_distance, actual_distance, estimated_fare, actual_fare,
    status, order_time, accept_time, start_time, complete_time) VALUES
('ORD20240130001', 8, '张小明', '13800000010', 1, 1, 
    '赤坎区海滨大道168号', 110.3659, 21.2660, '湛江火车站', 110.3916, 21.1968,
    '440802', '赤坎区', 8.5, 9.2, 25.00, 27.50,
    'COMPLETED', '2024-01-30 08:30:00', '2024-01-30 08:32:00', '2024-01-30 08:40:00', '2024-01-30 09:05:00'),
('ORD20240130002', 9, '李小红', '13800000011', 2, 2, 
    '湛江火车站', 110.3916, 21.1968, '霞山区人民大道56号', 110.3983, 21.1919,
    '440803', '霞山区', 5.2, 5.5, 18.00, 19.50,
    'COMPLETED', '2024-01-30 10:00:00', '2024-01-30 10:02:00', '2024-01-30 10:10:00', '2024-01-30 10:30:00'),
('ORD20240130003', 10, '王小强', '13800000012', 3, 3, 
    '湛江西站', 110.2756, 21.3067, '金沙湾', 110.3580, 21.2800,
    '440802', '赤坎区', 12.0, 12.8, 35.00, 37.00,
    'COMPLETED', '2024-01-30 14:00:00', '2024-01-30 14:03:00', '2024-01-30 14:15:00', '2024-01-30 14:45:00'),
('ORD20240131001', 9, '李小红', '13800000011', 4, 4, 
    '赤坎区海滨大道', 110.3659, 21.2660, '中心医院', 110.3589, 21.1977,
    '440802', '赤坎区', 6.0, NULL, 20.00, NULL,
    'IN_PROGRESS', '2024-01-31 09:30:00', '2024-01-31 09:32:00', '2024-01-31 09:40:00', NULL),
('ORD20240131002', 8, '张小明', '13800000010', NULL, NULL, 
    '霞山区人民大道100号', 110.3983, 21.1919, '吴川机场', 110.5833, 21.2167,
    '440803', '霞山区', 25.0, NULL, 72.50, NULL,
    'PENDING', '2024-01-31 10:00:00', NULL, NULL, NULL),
('ORD20240131003', 10, '王小强', '13800000012', NULL, NULL, 
    '坡头区海东路', 110.4553, 21.2447, '湛江火车站', 110.3916, 21.1968,
    '440804', '坡头区', 15.0, NULL, 42.50, NULL,
    'PENDING', '2024-01-31 10:05:00', NULL, NULL, NULL);

-- 收入记录
INSERT INTO income_record (driver_id, order_id, amount, type, remark) VALUES
(1, 1, 22.00, 'ORDER', '订单收入'),
(2, 2, 15.60, 'ORDER', '订单收入'),
(3, 3, 29.60, 'ORDER', '订单收入');

-- 司机位置
INSERT INTO driver_location (driver_id, lng, lat, speed, direction, update_time) VALUES
(1, 110.3700, 21.2700, 0, 0, NOW()),
(2, 110.3950, 21.1950, 35.5, 180, NOW()),
(3, 110.3500, 21.2800, 0, 0, NOW()),
(4, 110.3600, 21.2500, 42.0, 90, NOW());

-- 授权
ALTER USER 'root'@'%' IDENTIFIED WITH mysql_native_password BY 'root123456';
GRANT ALL PRIVILEGES ON *.* TO 'root'@'%' WITH GRANT OPTION;
FLUSH PRIVILEGES;
