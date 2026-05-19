import pymysql
conn = pymysql.connect(host='localhost', user='root', password='123456', charset='utf8mb4')
cursor = conn.cursor()
cursor.execute('USE decoration_appointment')

print('=== Users ===')
cursor.execute('SELECT id, nickname, role FROM user')
for row in cursor.fetchall():
    print(row)

print('\n=== Categories ===')
cursor.execute('SELECT id, category_name, category_type FROM category')
for row in cursor.fetchall():
    print(row)

print('\n=== Merchants ===')
cursor.execute('SELECT id, merchant_name, service_area FROM merchant')
for row in cursor.fetchall():
    print(row)

print('\n=== Orders ===')
cursor.execute('SELECT id, order_no, status, house_address FROM appointment_order')
for row in cursor.fetchall():
    print(row)

conn.close()
