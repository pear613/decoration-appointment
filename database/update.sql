-- 更新商家表结构
ALTER TABLE merchant ADD COLUMN phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话' AFTER merchant_name;
ALTER TABLE merchant ADD COLUMN business_scope VARCHAR(200) DEFAULT NULL COMMENT '擅长领域' AFTER years;

-- 添加订单实际成交价格字段
ALTER TABLE appointment_order ADD COLUMN total_price DECIMAL(12,2) DEFAULT NULL COMMENT '实际成交价格' AFTER status;
ALTER TABLE appointment_order ADD COLUMN contact_phone VARCHAR(20) DEFAULT NULL COMMENT '用户联系电话' AFTER appointment_time;
ALTER TABLE appointment_order ADD COLUMN demand_type TINYINT NOT NULL DEFAULT 0 COMMENT '需求类型：0-指定商家预约 1-公开需求' AFTER total_price;
ALTER TABLE review ADD COLUMN images TEXT DEFAULT NULL COMMENT '评价图片JSON' AFTER content;
ALTER TABLE review ADD COLUMN status TINYINT NOT NULL DEFAULT 1 COMMENT '审核状态：0-待审核 1-通过 2-下架' AFTER images;
ALTER TABLE review ADD COLUMN audit_reason VARCHAR(255) DEFAULT NULL COMMENT '审核原因' AFTER status;
UPDATE review SET status = 1 WHERE status = 0;

-- 确保管理员用户角色正确
UPDATE user SET role = 3 WHERE id = 1;

-- 添加登录密码字段，已有账号默认密码为 123456
ALTER TABLE user ADD COLUMN password VARCHAR(100) DEFAULT NULL COMMENT '登录密码' AFTER phone;
UPDATE user SET password = '123456' WHERE password IS NULL OR password = '';

-- 如果上面的 ALTER TABLE 提示 Duplicate column name，说明字段已经存在，可忽略该提示并继续使用系统。

-- 角色说明：1-用户 2-商家 3-管理员
UPDATE user SET role = 1 WHERE role = 0;

-- 添加施工节点驳回原因字段
ALTER TABLE construction_node ADD COLUMN reject_reason VARCHAR(255) DEFAULT NULL COMMENT '驳回原因' AFTER remark;
