import pymysql

conn = pymysql.connect(host='localhost', user='root', password='123456', charset='utf8mb4')
cursor = conn.cursor()

# Create database
cursor.execute('CREATE DATABASE IF NOT EXISTS decoration_appointment DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci')
cursor.execute('USE decoration_appointment')

# Create tables
tables_sql = [
    '''
    CREATE TABLE IF NOT EXISTS user (
        id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        openid VARCHAR(64) DEFAULT NULL,
        nickname VARCHAR(100) DEFAULT NULL,
        avatar VARCHAR(255) DEFAULT NULL,
        phone VARCHAR(20) DEFAULT NULL,
        role TINYINT NOT NULL DEFAULT 1,
        status TINYINT NOT NULL DEFAULT 1,
        create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
        update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
        UNIQUE KEY uk_openid (openid)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
    ''',
    '''
    CREATE TABLE IF NOT EXISTS merchant (
        id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        user_id BIGINT NOT NULL,
        merchant_name VARCHAR(100) NOT NULL,
        license_no VARCHAR(50) DEFAULT NULL,
        license_img VARCHAR(255) DEFAULT NULL,
        qualification_imgs TEXT,
        years INT DEFAULT 0,
        service_area VARCHAR(200) DEFAULT NULL,
        description TEXT,
        status TINYINT NOT NULL DEFAULT 0,
        reject_reason VARCHAR(255) DEFAULT NULL,
        create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
        update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
    ''',
    '''
    CREATE TABLE IF NOT EXISTS category (
        id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        parent_id BIGINT DEFAULT 0,
        category_name VARCHAR(50) NOT NULL,
        category_type TINYINT DEFAULT 1,
        sort_order INT DEFAULT 0,
        status TINYINT NOT NULL DEFAULT 1,
        create_time DATETIME DEFAULT CURRENT_TIMESTAMP
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
    ''',
    '''
    CREATE TABLE IF NOT EXISTS appointment_order (
        id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        order_no VARCHAR(32) NOT NULL,
        user_id BIGINT NOT NULL,
        merchant_id BIGINT NOT NULL,
        category_id BIGINT NOT NULL,
        house_address VARCHAR(255) NOT NULL,
        house_area DECIMAL(10,2) DEFAULT NULL,
        budget_min DECIMAL(10,2) DEFAULT NULL,
        budget_max DECIMAL(10,2) DEFAULT NULL,
        appointment_time DATETIME DEFAULT NULL,
        remark VARCHAR(500) DEFAULT NULL,
        status TINYINT NOT NULL DEFAULT 0,
        create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
        update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
        UNIQUE KEY uk_order_no (order_no)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
    ''',
    '''
    CREATE TABLE IF NOT EXISTS construction_node (
        id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        order_id BIGINT NOT NULL,
        node_name VARCHAR(50) NOT NULL,
        node_stage TINYINT NOT NULL,
        status TINYINT NOT NULL DEFAULT 0,
        images TEXT,
        remark VARCHAR(500) DEFAULT NULL,
        create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
        update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
    ''',
    '''
    CREATE TABLE IF NOT EXISTS review (
        id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        order_id BIGINT NOT NULL,
        user_id BIGINT NOT NULL,
        merchant_id BIGINT NOT NULL,
        rating DECIMAL(2,1) DEFAULT NULL,
        service_score TINYINT DEFAULT 5,
        quality_score TINYINT DEFAULT 5,
        punctual_score TINYINT DEFAULT 5,
        content TEXT,
        reply VARCHAR(500) DEFAULT NULL,
        reply_time DATETIME DEFAULT NULL,
        create_time DATETIME DEFAULT CURRENT_TIMESTAMP
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
    ''',
    '''
    CREATE TABLE IF NOT EXISTS sys_config (
        id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        config_key VARCHAR(50) NOT NULL,
        config_value VARCHAR(255) DEFAULT NULL,
        create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
        UNIQUE KEY uk_config_key (config_key)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
    '''
]

for sql in tables_sql:
    cursor.execute(sql)

# Insert test data
cursor.execute("INSERT INTO user (id, openid, nickname, phone, role, status) VALUES (1, 'admin_openid', '系统管理员', '13800000000', 3, 1)")
cursor.execute("INSERT INTO user (id, openid, nickname, phone, role, status) VALUES (2, 'o6zAJs8psCpHQ3z9B3A7jvYmlnVg', '测试用户', '13900000001', 1, 1)")

cursor.execute("INSERT INTO category (category_name, category_type, sort_order, status) VALUES ('全包', 1, 1, 1)")
cursor.execute("INSERT INTO category (category_name, category_type, sort_order, status) VALUES ('半包', 1, 2, 1)")
cursor.execute("INSERT INTO category (category_name, category_type, sort_order, status) VALUES ('清包', 1, 3, 1)")
cursor.execute("INSERT INTO category (category_name, category_type, sort_order, status) VALUES ('水电工程', 2, 1, 1)")
cursor.execute("INSERT INTO category (category_name, category_type, sort_order, status) VALUES ('泥木工程', 2, 2, 1)")
cursor.execute("INSERT INTO category (category_name, category_type, sort_order, status) VALUES ('油漆工程', 2, 3, 1)")
cursor.execute("INSERT INTO category (category_name, category_type, sort_order, status) VALUES ('安装工程', 2, 4, 1)")

cursor.execute("INSERT INTO sys_config (config_key, config_value) VALUES ('order_prefix', 'DA')")
cursor.execute("INSERT INTO sys_config (config_key, config_value) VALUES ('free_cancel_hours', '24')")

conn.commit()
print('Database and tables created successfully!')

# Verify
cursor.execute('SELECT COUNT(*) FROM user')
print(f'Users: {cursor.fetchone()[0]}')
cursor.execute('SELECT COUNT(*) FROM category')
print(f'Categories: {cursor.fetchone()[0]}')

conn.close()
