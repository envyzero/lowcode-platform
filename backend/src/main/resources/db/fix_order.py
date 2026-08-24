import mysql.connector
conn = mysql.connector.connect(host='localhost', user='root', password='root', database='lowcode_platform', charset='utf8mb4')
cursor = conn.cursor()
cursor.execute('ALTER TABLE biz_order ADD COLUMN remark VARCHAR(255) DEFAULT NULL COMMENT "remark" AFTER status')
print('remark column added to biz_order')
conn.commit()
cursor.close()
conn.close()