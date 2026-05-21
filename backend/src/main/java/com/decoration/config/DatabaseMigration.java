package com.decoration.config;

import javax.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseMigration {

    private static final Logger log = LoggerFactory.getLogger(DatabaseMigration.class);

    private final JdbcTemplate jdbcTemplate;

    public DatabaseMigration(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void migrate() {
        ensureUserPasswordColumn();
        ensureOrderContactPhoneColumn();
        ensureOrderDemandTypeColumn();
        ensureReviewStatusColumns();
        ensureNodeRejectReasonColumn();
    }

    private void ensureUserPasswordColumn() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'user' AND COLUMN_NAME = 'password'",
                Integer.class);
        if (count != null && count > 0) {
            return;
        }

        log.info("Adding missing user.password column");
        jdbcTemplate.execute("ALTER TABLE user ADD COLUMN password VARCHAR(100) DEFAULT NULL COMMENT '登录密码' AFTER phone");
        jdbcTemplate.update("UPDATE user SET password = '123456' WHERE password IS NULL OR password = ''");
    }

    private void ensureOrderDemandTypeColumn() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'appointment_order' AND COLUMN_NAME = 'demand_type'",
                Integer.class);
        if (count != null && count > 0) {
            return;
        }
        log.info("Adding missing appointment_order.demand_type column");
        jdbcTemplate.execute("ALTER TABLE appointment_order ADD COLUMN demand_type TINYINT NOT NULL DEFAULT 0 COMMENT '需求类型：0-指定商家预约 1-公开需求' AFTER total_price");
        jdbcTemplate.update("UPDATE appointment_order SET demand_type = 1 WHERE merchant_id = 0");
    }

    private void ensureOrderContactPhoneColumn() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'appointment_order' AND COLUMN_NAME = 'contact_phone'",
                Integer.class);
        if (count != null && count > 0) {
            return;
        }
        log.info("Adding missing appointment_order.contact_phone column");
        jdbcTemplate.execute("ALTER TABLE appointment_order ADD COLUMN contact_phone VARCHAR(20) DEFAULT NULL COMMENT '用户联系电话' AFTER appointment_time");
    }

    private void ensureReviewStatusColumns() {
        Integer imagesCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'review' AND COLUMN_NAME = 'images'",
                Integer.class);
        if (imagesCount == null || imagesCount == 0) {
            log.info("Adding missing review.images column");
            jdbcTemplate.execute("ALTER TABLE review ADD COLUMN images TEXT DEFAULT NULL COMMENT '评价图片JSON' AFTER content");
        }

        Integer statusCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'review' AND COLUMN_NAME = 'status'",
                Integer.class);
        if (statusCount == null || statusCount == 0) {
            log.info("Adding missing review.status column");
            jdbcTemplate.execute("ALTER TABLE review ADD COLUMN status TINYINT NOT NULL DEFAULT 1 COMMENT '审核状态：0-待审核 1-通过 2-下架' AFTER images");
        }

        Integer reasonCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'review' AND COLUMN_NAME = 'audit_reason'",
                Integer.class);
        if (reasonCount == null || reasonCount == 0) {
            log.info("Adding missing review.audit_reason column");
            jdbcTemplate.execute("ALTER TABLE review ADD COLUMN audit_reason VARCHAR(255) DEFAULT NULL COMMENT '审核原因' AFTER status");
        }
    }

    private void ensureNodeRejectReasonColumn() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'construction_node' AND COLUMN_NAME = 'reject_reason'",
                Integer.class);
        if (count != null && count > 0) {
            return;
        }
        log.info("Adding missing construction_node.reject_reason column");
        jdbcTemplate.execute("ALTER TABLE construction_node ADD COLUMN reject_reason VARCHAR(255) DEFAULT NULL COMMENT '驳回原因' AFTER remark");
    }
}
