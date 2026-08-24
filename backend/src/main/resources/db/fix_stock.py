import mysql.connector
conn = mysql.connector.connect(host='localhost', user='root', password='root', database='lowcode_platform', charset='utf8mb4')
cursor = conn.cursor()
cursor.execute('ALTER TABLE biz_stock ADD COLUMN remark VARCHAR(500) DEFAULT NULL COMMENT "remark" AFTER warehouse')
print('remark column added')
conn.commit()
cursor.close()
conn.close()