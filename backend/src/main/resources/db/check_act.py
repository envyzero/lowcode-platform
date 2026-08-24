import mysql.connector
conn = mysql.connector.connect(host='localhost', user='root', password='root', database='lowcode_platform', charset='utf8mb4')
cursor = conn.cursor()
cursor.execute("SHOW TABLES LIKE 'act_%'")
tables = cursor.fetchall()
print('ACT tables:', len(tables))
for t in tables:
    print(t[0])
cursor.close()
conn.close()