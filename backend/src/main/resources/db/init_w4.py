# -*- coding: utf-8 -*-
import mysql.connector

conn = mysql.connector.connect(
    host="localhost", user="root", password="root",
    database="lowcode_platform", charset="utf8mb4"
)
cursor = conn.cursor()

# biz_order
cursor.execute("""
DROP TABLE IF EXISTS biz_order;
CREATE TABLE biz_order (
    id          BIGINT      NOT NULL COMMENT 'pk',
    order_no    VARCHAR(50) NOT NULL COMMENT 'order no',
    user_id     BIGINT      NOT NULL COMMENT 'user id',
    dept_id     BIGINT      NOT NULL COMMENT 'dept id',
    amount      DECIMAL(10,2) NOT NULL COMMENT 'amount',
    status      TINYINT     NOT NULL DEFAULT 0 COMMENT 'status: 0 draft 1 done',
    remark      VARCHAR(255) DEFAULT NULL COMMENT 'remark',
    create_time DATETIME    DEFAULT NULL COMMENT 'create time',
    update_time DATETIME    DEFAULT NULL COMMENT 'update time',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='order (data scope demo)'
""")
print("biz_order created")

# depts: backend=4, frontend=5 under dev_center=2
cursor.execute("""
INSERT INTO sys_dept (id, parent_id, dept_name, sort, status, create_time, update_time) VALUES
(4, 2, 'backend', 1, 1, NOW(), NOW()),
(5, 2, 'frontend', 2, 1, NOW(), NOW())
""")
print("depts inserted")

# test users: dev1/dev2 in backend(4), ops1 in ops_center(3)
# pwd = 123456 BCrypt (same as admin123)
pwd = '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2'
cursor.execute(f"""
INSERT INTO sys_user (id, username, password, nickname, dept_id, status, deleted, create_time, update_time) VALUES
(10, 'dev1', '{pwd}', 'dev1', 4, 1, 0, NOW(), NOW()),
(11, 'dev2', '{pwd}', 'dev2', 4, 1, 0, NOW(), NOW()),
(12, 'ops1', '{pwd}', 'ops1', 3, 1, 0, NOW(), NOW())
""")
print("test users inserted")

# roles: dept_mgr(data_scope=3 dept and children), common(4 self)
cursor.execute("""
INSERT INTO sys_role (id, role_name, role_key, sort, status, remark, data_scope, deleted, create_time, update_time) VALUES
(3, 'dept_mgr', 'dept_mgr', 3, 1, 'dept and children', 3, 0, NOW(), NOW())
""")
print("dept_mgr role inserted")

cursor.execute("""
INSERT INTO sys_user_role (user_id, role_id) VALUES
(10, 2), (11, 2), (12, 2),  -- all common (self)
(10, 3)                     -- dev1 also dept_mgr (dept and children)
""")
print("user_roles inserted")

# orders: dev1 2 (dept 4), dev2 1 (dept 4), ops1 2 (dept 3)
cursor.execute("""
INSERT INTO biz_order (id, order_no, user_id, dept_id, amount, status, create_time, update_time) VALUES
(1001, 'SO20260801001', 10, 4, 100.00, 1, NOW(), NOW()),
(1002, 'SO20260801002', 10, 4, 200.00, 0, NOW(), NOW()),
(1003, 'SO20260801003', 11, 4, 300.00, 1, NOW(), NOW()),
(1004, 'SO20260801004', 12, 3, 150.00, 0, NOW(), NOW()),
(1005, 'SO20260801005', 12, 3, 250.00, 1, NOW(), NOW())
""")
print("orders inserted")

conn.commit()
print("W4 init done")
cursor.close()
conn.close()