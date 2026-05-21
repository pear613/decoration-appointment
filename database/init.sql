-- =============================================
-- 装修预约系统数据库初始化脚本
-- 数据库名: decoration_appointment
-- =============================================

CREATE DATABASE IF NOT EXISTS decoration_appointment DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE decoration_appointment;

-- =============================================
-- 用户表
-- =============================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `openid` VARCHAR(64) DEFAULT NULL COMMENT '微信openid',
    `nickname` VARCHAR(100) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `password` VARCHAR(100) DEFAULT NULL COMMENT '登录密码',
    `role` TINYINT NOT NULL DEFAULT 1 COMMENT '角色：1-普通用户 2-商家 3-管理员',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-正常 0-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_openid` (`openid`),
    KEY `idx_role` (`role`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- =============================================
-- 商家资质表
-- =============================================
DROP TABLE IF EXISTS `merchant`;
CREATE TABLE `merchant` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `merchant_name` VARCHAR(100) NOT NULL COMMENT '商家名称',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `license_no` VARCHAR(50) DEFAULT NULL COMMENT '营业执照号',
    `license_img` VARCHAR(255) DEFAULT NULL COMMENT '营业执照图片',
    `qualification_imgs` TEXT COMMENT '资质证书图片(JSON数组)',
    `years` INT DEFAULT 0 COMMENT '从业年限',
    `business_scope` VARCHAR(200) DEFAULT NULL COMMENT '擅长领域',
    `service_area` VARCHAR(200) DEFAULT NULL COMMENT '服务区域',
    `description` TEXT COMMENT '商家简介',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '审核状态：0-待审核 1-通过 2-拒绝',
    `reject_reason` VARCHAR(255) DEFAULT NULL COMMENT '拒绝原因',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商家资质表';

-- =============================================
-- 品类表
-- =============================================
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父级ID',
    `category_name` VARCHAR(50) NOT NULL COMMENT '品类名称',
    `category_type` TINYINT DEFAULT 1 COMMENT '类型：1-装修方式 2-装修工程',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_category_type` (`category_type`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='品类表';

-- =============================================
-- 预约订单表
-- =============================================
DROP TABLE IF EXISTS `appointment_order`;
CREATE TABLE `appointment_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单编号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `merchant_id` BIGINT NOT NULL COMMENT '商家ID',
    `category_id` BIGINT NOT NULL COMMENT '品类ID',
    `house_address` VARCHAR(255) NOT NULL COMMENT '房屋地址',
    `house_area` DECIMAL(10,2) DEFAULT NULL COMMENT '房屋面积',
    `budget_min` DECIMAL(10,2) DEFAULT NULL COMMENT '预算下限',
    `budget_max` DECIMAL(10,2) DEFAULT NULL COMMENT '预算上限',
    `appointment_time` DATETIME DEFAULT NULL COMMENT '预约时间',
    `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '用户联系电话',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待接单 1-已接单 2-进行中 3-已完成 4-已取消',
    `total_price` DECIMAL(12,2) DEFAULT NULL COMMENT '实际成交价格',
    `demand_type` TINYINT NOT NULL DEFAULT 0 COMMENT '需求类型：0-指定商家预约 1-公开需求',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_merchant_id` (`merchant_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约订单表';

-- =============================================
-- 施工节点表
-- =============================================
DROP TABLE IF EXISTS `construction_node`;
CREATE TABLE `construction_node` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `node_name` VARCHAR(50) NOT NULL COMMENT '节点名称',
    `node_stage` TINYINT NOT NULL COMMENT '阶段：1-开工交底 2-水电验收 3-泥木验收 4-油漆验收 5-竣工验收',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待施工 1-待用户验收 2-已验收 3-已驳回',
    `images` TEXT COMMENT '施工图片(JSON数组)',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `reject_reason` VARCHAR(255) DEFAULT NULL COMMENT '驳回原因',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_node_stage` (`node_stage`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='施工节点表';

-- =============================================
-- 评价表
-- =============================================
DROP TABLE IF EXISTS `review`;
CREATE TABLE `review` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `merchant_id` BIGINT NOT NULL COMMENT '商家ID',
    `rating` DECIMAL(2,1) DEFAULT NULL COMMENT '评分（1-5）',
    `service_score` TINYINT DEFAULT 5 COMMENT '服务态度评分',
    `quality_score` TINYINT DEFAULT 5 COMMENT '施工质量评分',
    `punctual_score` TINYINT DEFAULT 5 COMMENT '准时程度评分',
    `content` TEXT COMMENT '评价内容',
    `images` TEXT DEFAULT NULL COMMENT '评价图片JSON',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '审核状态：0-待审核 1-通过 2-下架',
    `audit_reason` VARCHAR(255) DEFAULT NULL COMMENT '审核原因',
    `reply` VARCHAR(500) DEFAULT NULL COMMENT '商家回复',
    `reply_time` DATETIME DEFAULT NULL COMMENT '回复时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_merchant_id` (`merchant_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- =============================================
-- 系统配置表
-- =============================================
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `config_key` VARCHAR(50) NOT NULL COMMENT '配置键',
    `config_value` VARCHAR(255) DEFAULT NULL COMMENT '配置值',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- =============================================
-- 初始化测试数据
-- =============================================

-- 插入管理员用户
INSERT INTO `user` (`id`, `openid`, `nickname`, `phone`, `password`, `role`, `status`) VALUES
(1, 'admin_openid', '系统管理员', '13800000000', '123456', 3, 1);
INSERT INTO `category` (`id`, `parent_id`, `category_name`, `category_type`, `sort_order`, `status`) VALUES
(1, 0, '全包', 1, 1, 1),
(2, 0, '半包', 1, 2, 1),
(3, 0, '清包', 1, 3, 1),
(4, 0, '水电工程', 2, 1, 1),
(5, 0, '泥木工程', 2, 2, 1),
(6, 0, '油漆工程', 2, 3, 1),
(7, 0, '安装工程', 2, 4, 1);

-- 插入系统配置
INSERT INTO `sys_config` (`config_key`, `config_value`) VALUES
('order_prefix', 'DA'),
('free_cancel_hours', '24');

-- =============================================
-- 地址簿表
-- =============================================
DROP TABLE IF EXISTS `address`;
CREATE TABLE `address` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `name` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
    `phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
    `province` VARCHAR(50) DEFAULT NULL COMMENT '省份',
    `city` VARCHAR(50) DEFAULT NULL COMMENT '城市',
    `district` VARCHAR(50) DEFAULT NULL COMMENT '区县',
    `detail_address` VARCHAR(255) NOT NULL COMMENT '详细地址',
    `is_default` TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认：1-默认 0-非默认',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地址簿表';

-- 创建索引优化查询性能
CREATE INDEX idx_user_create_time ON user(create_time);
CREATE INDEX idx_merchant_create_time ON merchant(create_time);
CREATE INDEX idx_order_merchant_status ON appointment_order(merchant_id, status);
CREATE INDEX idx_review_merchant_create ON review(merchant_id, create_time);

-- 添加外键约束
ALTER TABLE merchant ADD FOREIGN KEY (user_id) REFERENCES user(id);
ALTER TABLE appointment_order ADD FOREIGN KEY (user_id) REFERENCES user(id);
ALTER TABLE appointment_order ADD FOREIGN KEY (merchant_id) REFERENCES merchant(id);
ALTER TABLE appointment_order ADD FOREIGN KEY (category_id) REFERENCES category(id);
ALTER TABLE construction_node ADD FOREIGN KEY (order_id) REFERENCES appointment_order(id);
ALTER TABLE review ADD FOREIGN KEY (order_id) REFERENCES appointment_order(id);
ALTER TABLE review ADD FOREIGN KEY (user_id) REFERENCES user(id);
ALTER TABLE review ADD FOREIGN KEY (merchant_id) REFERENCES merchant(id);
ALTER TABLE address ADD FOREIGN KEY (user_id) REFERENCES user(id);
