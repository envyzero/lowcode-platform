import mysql.connector
conn = mysql.connector.connect(host='localhost', user='root', password='root', database='lowcode_platform', charset='utf8mb4')
cursor = conn.cursor()
cursor.execute("SELECT id, username, HEX(username), nickname, HEX(nickname) FROM sys_user WHERE id = 1")
print(cursor.fetchall())
cursor.close()
conn.close()