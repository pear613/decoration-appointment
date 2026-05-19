import pymysql
from datetime import datetime, timedelta
import random

conn = pymysql.connect(host='localhost', user='root', password='123456', charset='utf8mb4')
cursor = conn.cursor()
cursor.execute('USE decoration_appointment')

# Insert merchant (商家)
cursor.execute("""
INSERT INTO merchant (user_id, merchant_name, license_no, years, service_area, description, status) 
VALUES (3, '温馨装饰有限公司', '91110000123456789X', 10, '北京市朝阳区', '专业从事家庭装修设计施工15年，擅长现代简约风格', 1)
""")
merchant_id = cursor.lastrowid

cursor.execute("""
INSERT INTO merchant (user_id, merchant_name, license_no, years, service_area, description, status) 
VALUES (4, '精品装修队', '91110000987654321X', 8, '北京市海淀区', '性价比高的装修施工团队，水电工程经验丰富', 1)
""")
merchant_id2 = cursor.lastrowid

# Insert more users for merchants
cursor.execute("INSERT INTO user (id, openid, nickname, phone, role, status) VALUES (3, 'merchant1', '温馨装饰', '13800000003', 2, 1)")
cursor.execute("INSERT INTO user (id, openid, nickname, phone, role, status) VALUES (4, 'merchant2', '精品装修', '13800000004', 2, 1)")

# Insert orders (预约订单)
import time
order_no = 'DA' + str(int(time.time()))

cursor.execute(f"""
INSERT INTO appointment_order (order_no, user_id, merchant_id, category_id, house_address, house_area, budget_min, budget_max, appointment_time, remark, status) 
VALUES ('{order_no}', 2, {merchant_id}, 1, '北京市朝阳区建国路88号', 120.00, 100000.00, 200000.00, DATE_ADD(NOW(), INTERVAL 3 DAY), '需要设计师上门量房', 0)
""")

order_id = cursor.lastrowid

# More orders with different statuses
order_no2 = 'DA' + str(int(time.time()) + 1)
cursor.execute(f"""
INSERT INTO appointment_order (order_no, user_id, merchant_id, category_id, house_address, house_area, budget_min, budget_max, appointment_time, remark, status) 
VALUES ('{order_no2}', 2, {merchant_id2}, 2, '北京市海淀区中关村大街1号', 90.00, 80000.00, 150000.00, DATE_ADD(NOW(), INTERVAL 5 DAY), '半包装修', 1)
""")

order_no3 = 'DA' + str(int(time.time()) + 2)
cursor.execute(f"""
INSERT INTO appointment_order (order_no, user_id, merchant_id, category_id, house_address, house_area, budget_min, budget_max, appointment_time, remark, status) 
VALUES ('{order_no3}', 2, {merchant_id}, 1, '北京市朝阳区望京SOHO', 150.00, 150000.00, 300000.00, DATE_ADD(NOW(), INTERVAL -10 DAY), '全包装修已完工', 3)
""")

completed_order_id = cursor.lastrowid

# Insert construction nodes (施工节点) for completed order
cursor.execute(f"""
INSERT INTO construction_node (order_id, node_name, node_stage, status) VALUES ({completed_order_id}, '开工交底', 1, 2)
""")
cursor.execute(f"""
INSERT INTO construction_node (order_id, node_name, node_stage, status) VALUES ({completed_order_id}, '水电验收', 2, 2)
""")
cursor.execute(f"""
INSERT INTO construction_node (order_id, node_name, node_stage, status) VALUES ({completed_order_id}, '泥木验收', 3, 2)
""")
cursor.execute(f"""
INSERT INTO construction_node (order_id, node_name, node_stage, status) VALUES ({completed_order_id}, '油漆验收', 4, 2)
""")
cursor.execute(f"""
INSERT INTO construction_node (order_id, node_name, node_stage, status) VALUES ({completed_order_id}, '竣工验收', 5, 2)
""")

# Insert reviews (评价)
cursor.execute(f"""
INSERT INTO review (order_id, user_id, merchant_id, rating, service_score, quality_score, punctual_score, content, create_time) 
VALUES ({completed_order_id}, 2, {merchant_id}, 5.0, 5, 5, 5, '装修效果非常好，设计师很专业，工人师傅干活认真负责，整体很满意！', DATE_ADD(NOW(), INTERVAL -5 DAY))
""")

conn.commit()

# Verify
cursor.execute('SELECT COUNT(*) FROM merchant')
print(f'Merchants: {cursor.fetchone()[0]}')
cursor.execute('SELECT COUNT(*) FROM appointment_order')
print(f'Orders: {cursor.fetchone()[0]}')
cursor.execute('SELECT COUNT(*) FROM construction_node')
print(f'Construction Nodes: {cursor.fetchone()[0]}')
cursor.execute('SELECT COUNT(*) FROM review')
print(f'Reviews: {cursor.fetchone()[0]}')

conn.close()
print('Test data inserted successfully!')
