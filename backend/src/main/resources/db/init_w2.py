# -*- coding: utf-8 -*-
import mysql.connector

conn = mysql.connector.connect(
    host="localhost", user="root", password="root",
    database="lowcode_platform", charset="utf8mb4"
)
cursor = conn.cursor()

# 1. sys_oper_log
cursor.execute("""
DROP TABLE IF EXISTS sys_oper_log;
CREATE TABLE sys_oper_log (
    id            BIGINT       NOT NULL COMMENT 'pk',
    title         VARCHAR(50)  DEFAULT '' COMMENT 'module title',
    business_type INT          DEFAULT 0 COMMENT 'biz type: 0 other 1 add 2 edit 3 del',
    method        VARCHAR(100) DEFAULT '' COMMENT 'method name',
    request_method VARCHAR(10) DEFAULT '' COMMENT 'request method',
    operator_type TINYINT      DEFAULT 0 COMMENT 'operator type: 0 other 1 backend 2 mobile',
    oper_name     VARCHAR(50)  DEFAULT '' COMMENT 'operator name',
    dept_name     VARCHAR(50)  DEFAULT '' COMMENT 'dept name',
    oper_url      VARCHAR(255) DEFAULT '' COMMENT 'request URL',
    oper_ip       VARCHAR(128) DEFAULT '' COMMENT 'host IP',
    oper_location VARCHAR(255) DEFAULT '' COMMENT 'location',
    oper_param    VARCHAR(2000) DEFAULT '' COMMENT 'request params',
    json_result   VARCHAR(2000) DEFAULT '' COMMENT 'response',
    status        TINYINT      DEFAULT 0 COMMENT 'status: 0 ok 1 error',
    error_msg     VARCHAR(2000) DEFAULT '' COMMENT 'error msg',
    oper_time     DATETIME     DEFAULT NULL COMMENT 'oper time',
    cost_time     BIGINT       DEFAULT 0 COMMENT 'cost ms',
    PRIMARY KEY (id),
    KEY idx_oper_time (oper_time),
    KEY idx_oper_name (oper_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='oper log'
""")
print("sys_oper_log created")

# 2. sys_role_dept
cursor.execute("""
DROP TABLE IF EXISTS sys_role_dept;
CREATE TABLE sys_role_dept (
    role_id BIGINT NOT NULL COMMENT 'role id',
    dept_id BIGINT NOT NULL COMMENT 'dept id',
    PRIMARY KEY (role_id, dept_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='role dept rel (data scope custom)'
""")
print("sys_role_dept created")

# 3. update role data_scope (W1 already has column)
cursor.execute("UPDATE sys_role SET data_scope = 1 WHERE role_key = 'admin'")
cursor.execute("UPDATE sys_role SET data_scope = 4 WHERE role_key = 'common'")
print("role data_scope updated")

conn.commit()
print("W2 init done")
cursor.close()
conn.close()