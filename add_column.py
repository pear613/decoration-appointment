import pymysql

try:
    conn = pymysql.connect(
        host='localhost',
        port=3306,
        user='root',
        password='123456',
        database='decoration_appointment'
    )
    
    cursor = conn.cursor()
    
    cursor.execute("SHOW COLUMNS FROM appointment_order LIKE 'total_price'")
    if cursor.fetchone():
        print('字段 total_price 已存在')
    else:
        cursor.execute('''
            ALTER TABLE appointment_order 
            ADD COLUMN total_price DECIMAL(12,2) DEFAULT NULL COMMENT '实际成交价格' AFTER status
        ''')
        conn.commit()
        print('字段 total_price 添加成功')
    
    cursor.close()
    conn.close()
    
except Exception as e:
    print(f'错误: {e}')
    
    try:
        conn = pymysql.connect(
            host='localhost',
            port=3306,
            user='root',
            password='123456',
            database='decoration_appointment'
        )
        cursor = conn.cursor()
        cursor.execute("SHOW TABLES")
        tables = cursor.fetchall()
        print(f'连接成功，当前数据库表: {[t[0] for t in tables]}')
        cursor.close()
        conn.close()
    except Exception as e2:
        print(f'数据库连接失败: {e2}')