import mysql.connector

conn = mysql.connector.connect(host='localhost', user='root', password='root', charset='utf8mb4')
cursor = conn.cursor()

# 1. Drop & Create database
cursor.execute("DROP DATABASE IF EXISTS lowcode_platform")
cursor.execute("CREATE DATABASE lowcode_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci")
cursor.execute("USE lowcode_platform")
print("Database ready")

# 2. All tables
tables_sql = [
    """DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT NOT NULL COMMENT 'pk', username VARCHAR(50) NOT NULL COMMENT 'username',
    password VARCHAR(100) NOT NULL COMMENT 'password', nickname VARCHAR(50) DEFAULT NULL COMMENT 'nickname',
    email VARCHAR(100) DEFAULT NULL COMMENT 'email', phone VARCHAR(20) DEFAULT NULL COMMENT 'phone',
    dept_id BIGINT DEFAULT NULL COMMENT 'dept_id', status TINYINT NOT NULL DEFAULT 1 COMMENT 'status',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT 'deleted', create_time DATETIME DEFAULT NULL COMMENT 'create_time',
    update_time DATETIME DEFAULT NULL COMMENT 'update_time', PRIMARY KEY (id), UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='user'""",
    
    """DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT NOT NULL COMMENT 'pk', role_name VARCHAR(50) NOT NULL COMMENT 'role_name',
    role_key VARCHAR(50) NOT NULL COMMENT 'role_key', sort INT NOT NULL DEFAULT 0 COMMENT 'sort',
    status TINYINT NOT NULL DEFAULT 1 COMMENT 'status', remark VARCHAR(255) DEFAULT NULL COMMENT 'remark',
    data_scope TINYINT NOT NULL DEFAULT 1 COMMENT 'data_scope: 1 all 2 custom 3 dept+children 4 self',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT 'deleted', create_time DATETIME DEFAULT NULL COMMENT 'create_time',
    update_time DATETIME DEFAULT NULL COMMENT 'update_time', PRIMARY KEY (id), UNIQUE KEY uk_role_key (role_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='role'""",
    
    """DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id BIGINT NOT NULL COMMENT 'pk', parent_id BIGINT NOT NULL DEFAULT 0 COMMENT 'parent_id',
    menu_name VARCHAR(50) NOT NULL COMMENT 'menu_name', menu_type TINYINT NOT NULL COMMENT 'menu_type: 1 dir 2 menu 3 btn',
    path VARCHAR(200) DEFAULT NULL COMMENT 'path', component VARCHAR(255) DEFAULT NULL COMMENT 'component',
    perms VARCHAR(100) DEFAULT NULL COMMENT 'perms', icon VARCHAR(50) DEFAULT NULL COMMENT 'icon',
    sort INT NOT NULL DEFAULT 0 COMMENT 'sort', status TINYINT NOT NULL DEFAULT 1 COMMENT 'status',
    create_time DATETIME DEFAULT NULL COMMENT 'create_time', update_time DATETIME DEFAULT NULL COMMENT 'update_time',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='menu'""",
    
    """DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (user_id BIGINT NOT NULL, role_id BIGINT NOT NULL, PRIMARY KEY (user_id, role_id))
ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='user_role'""",
    
    """DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (role_id BIGINT NOT NULL, menu_id BIGINT NOT NULL, PRIMARY KEY (role_id, menu_id))
ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='role_menu'""",
    
    """DROP TABLE IF EXISTS sys_dict_type;
CREATE TABLE sys_dict_type (
    id BIGINT NOT NULL COMMENT 'pk', dict_name VARCHAR(100) NOT NULL COMMENT 'dict_name',
    dict_type VARCHAR(100) NOT NULL COMMENT 'dict_type', status TINYINT NOT NULL DEFAULT 1 COMMENT 'status',
    remark VARCHAR(255) DEFAULT NULL COMMENT 'remark', create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL, PRIMARY KEY (id), UNIQUE KEY uk_dict_type (dict_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='dict_type'""",
    
    """DROP TABLE IF EXISTS sys_dict_data;
CREATE TABLE sys_dict_data (
    id BIGINT NOT NULL COMMENT 'pk', dict_type VARCHAR(100) NOT NULL COMMENT 'dict_type',
    dict_label VARCHAR(100) NOT NULL COMMENT 'dict_label', dict_value VARCHAR(100) NOT NULL COMMENT 'dict_value',
    sort INT NOT NULL DEFAULT 0 COMMENT 'sort', status TINYINT NOT NULL DEFAULT 1 COMMENT 'status',
    remark VARCHAR(255) DEFAULT NULL COMMENT 'remark', create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL, PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='dict_data'""",
    
    """DROP TABLE IF EXISTS sys_dept;
CREATE TABLE sys_dept (
    id BIGINT NOT NULL COMMENT 'pk', parent_id BIGINT NOT NULL DEFAULT 0 COMMENT 'parent_id',
    dept_name VARCHAR(50) NOT NULL COMMENT 'dept_name', sort INT NOT NULL DEFAULT 0 COMMENT 'sort',
    status TINYINT NOT NULL DEFAULT 1 COMMENT 'status', create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL, PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='dept'""",
    
    """DROP TABLE IF EXISTS sys_oper_log;
CREATE TABLE sys_oper_log (
    id BIGINT NOT NULL COMMENT 'pk', title VARCHAR(50) DEFAULT '' COMMENT 'title',
    business_type INT DEFAULT 0 COMMENT 'biz_type', method VARCHAR(100) DEFAULT '' COMMENT 'method',
    request_method VARCHAR(10) DEFAULT '' COMMENT 'req_method', operator_type TINYINT DEFAULT 0 COMMENT 'op_type',
    oper_name VARCHAR(50) DEFAULT '' COMMENT 'oper_name', dept_name VARCHAR(50) DEFAULT '' COMMENT 'dept_name',
    oper_url VARCHAR(255) DEFAULT '' COMMENT 'oper_url', oper_ip VARCHAR(128) DEFAULT '' COMMENT 'ip',
    oper_location VARCHAR(255) DEFAULT '' COMMENT 'location', oper_param VARCHAR(2000) DEFAULT '' COMMENT 'params',
    json_result VARCHAR(2000) DEFAULT '' COMMENT 'result', status TINYINT DEFAULT 0 COMMENT 'status',
    error_msg VARCHAR(2000) DEFAULT '' COMMENT 'error', oper_time DATETIME DEFAULT NULL COMMENT 'time',
    cost_time BIGINT DEFAULT 0 COMMENT 'cost_ms', PRIMARY KEY (id),
    KEY idx_oper_time (oper_time), KEY idx_oper_name (oper_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='oper_log'""",
    
    """DROP TABLE IF EXISTS sys_role_dept;
CREATE TABLE sys_role_dept (role_id BIGINT NOT NULL, dept_id BIGINT NOT NULL, PRIMARY KEY (role_id, dept_id))
ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='role_dept'""",
    
    """DROP TABLE IF EXISTS biz_product;
CREATE TABLE biz_product (
    id BIGINT NOT NULL COMMENT 'pk', product_name VARCHAR(100) NOT NULL COMMENT 'name',
    product_code VARCHAR(50) NOT NULL COMMENT 'code', category VARCHAR(50) DEFAULT NULL COMMENT 'category',
    price DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT 'price', stock INT NOT NULL DEFAULT 0 COMMENT 'stock',
    description VARCHAR(500) DEFAULT NULL COMMENT 'desc', status TINYINT NOT NULL DEFAULT 1 COMMENT 'status',
    create_time DATETIME DEFAULT NULL, update_time DATETIME DEFAULT NULL, PRIMARY KEY (id),
    UNIQUE KEY uk_product_code (product_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='product'""",
    
    """DROP TABLE IF EXISTS biz_order;
CREATE TABLE biz_order (
    id BIGINT NOT NULL COMMENT 'pk', order_no VARCHAR(50) NOT NULL COMMENT 'order_no',
    user_id BIGINT NOT NULL COMMENT 'user_id', dept_id BIGINT NOT NULL COMMENT 'dept_id',
    amount DECIMAL(10,2) NOT NULL COMMENT 'amount', status TINYINT NOT NULL DEFAULT 0 COMMENT 'status',
    remark VARCHAR(255) DEFAULT NULL COMMENT 'remark', create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL, PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='order'""",
    
    """DROP TABLE IF EXISTS biz_stock;
CREATE TABLE biz_stock (
    id BIGINT NOT NULL COMMENT 'pk', tenant_id BIGINT NOT NULL COMMENT 'tenant_id',
    product_name VARCHAR(100) NOT NULL COMMENT 'name', quantity INT NOT NULL DEFAULT 0 COMMENT 'qty',
    warehouse VARCHAR(50) DEFAULT NULL COMMENT 'warehouse', create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL, PRIMARY KEY (id), KEY idx_tenant_id (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='stock'""",
]

for sql in tables_sql:
    for stmt in sql.split(';'):
        stmt = stmt.strip()
        if stmt:
            cursor.execute(stmt)
print("All tables created")

# 3. Initial data
pwd = '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2'

cursor.execute(f"""INSERT INTO sys_user (id, username, password, nickname, status, deleted, create_time, update_time)
VALUES (1, 'admin', '{pwd}', '系统管理员', 1, 0, NOW(), NOW())""")
print("admin inserted")

cursor.execute("""INSERT INTO sys_role (id, role_name, role_key, sort, status, remark, data_scope, deleted, create_time, update_time) VALUES
(1, '超级管理员', 'admin', 1, 1, 'all', 1, 0, NOW(), NOW()),
(2, '普通用户', 'common', 2, 1, 'default', 4, 0, NOW(), NOW()),
(3, '部门管理员', 'dept_mgr', 3, 1, 'dept and children', 3, 0, NOW(), NOW())""")
print("roles inserted")

cursor.execute("""INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, sort, status, create_time, update_time) VALUES
(100, 0, '系统管理', 1, '/system', NULL, NULL, 'setting', 1, 1, NOW(), NOW()),
(101, 100, '用户管理', 2, 'user', 'system/user/index', 'system:user:list', 'user', 1, 1, NOW(), NOW()),
(102, 100, '角色管理', 2, 'role', 'system/role/index', 'system:role:list', 'peoples', 2, 1, NOW(), NOW()),
(103, 100, '菜单管理', 2, 'menu', 'system/menu/index', 'system:menu:list', 'tree-table', 3, 1, NOW(), NOW()),
(104, 100, '部门管理', 2, 'dept', 'system/dept/index', 'system:dept:list', 'tree', 4, 1, NOW(), NOW()),
(105, 100, '字典管理', 2, 'dict', 'system/dict/index', 'system:dict:list', 'dict', 5, 1, NOW(), NOW()),
(200, 0, '系统监控', 1, '/monitor', NULL, NULL, 'monitor', 2, 1, NOW(), NOW()),
(201, 200, '操作日志', 2, 'operlog', 'monitor/operlog/index', 'monitor:operlog:list', 'log', 1, 1, NOW(), NOW()),
(202, 200, '在线用户', 2, 'online', 'monitor/online/index', 'monitor:online:list', 'online', 2, 1, NOW(), NOW()),
(1001, 101, '用户新增', 3, NULL, NULL, 'system:user:add', NULL, 1, 1, NOW(), NOW()),
(1002, 101, '用户编辑', 3, NULL, NULL, 'system:user:edit', NULL, 2, 1, NOW(), NOW()),
(1003, 101, '用户删除', 3, NULL, NULL, 'system:user:remove', NULL, 3, 1, NOW(), NOW()),
(1004, 102, '角色新增', 3, NULL, NULL, 'system:role:add', NULL, 1, 1, NOW(), NOW()),
(1005, 102, '角色编辑', 3, NULL, NULL, 'system:role:edit', NULL, 2, 1, NOW(), NOW()),
(1006, 102, '角色删除', 3, NULL, NULL, 'system:role:remove', NULL, 3, 1, NOW(), NOW()),
(1007, 103, '菜单新增', 3, NULL, NULL, 'system:menu:add', NULL, 1, 1, NOW(), NOW()),
(1008, 103, '菜单编辑', 3, NULL, NULL, 'system:menu:edit', NULL, 2, 1, NOW(), NOW()),
(1009, 103, '菜单删除', 3, NULL, NULL, 'system:menu:remove', NULL, 3, 1, NOW(), NOW()),
(1010, 104, '部门新增', 3, NULL, NULL, 'system:dept:add', NULL, 1, 1, NOW(), NOW()),
(1011, 104, '部门修改', 3, NULL, NULL, 'system:dept:edit', NULL, 2, 1, NOW(), NOW()),
(1012, 104, '部门删除', 3, NULL, NULL, 'system:dept:remove', NULL, 3, 1, NOW(), NOW()),
(1013, 105, '字典新增', 3, NULL, NULL, 'system:dict:add', NULL, 1, 1, NOW(), NOW()),
(1014, 105, '字典修改', 3, NULL, NULL, 'system:dict:edit', NULL, 2, 1, NOW(), NOW()),
(1015, 105, '字典删除', 3, NULL, NULL, 'system:dict:remove', NULL, 3, 1, NOW(), NOW()),
(1016, 201, '日志删除', 3, NULL, NULL, 'monitor:operlog:remove', NULL, 1, 1, NOW(), NOW()),
(1017, 202, '强制下线', 3, NULL, NULL, 'monitor:online:forceLogout', NULL, 1, 1, NOW(), NOW())""")
print("menus inserted")

cursor.execute("INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1), (10, 2), (11, 2), (12, 2), (10, 3)")
print("user_roles inserted")

cursor.execute("INSERT INTO sys_role_menu (role_id, menu_id) SELECT 1, id FROM sys_menu")
print("role_menu inserted")

cursor.execute("""INSERT INTO sys_dict_type (id, dict_name, dict_type, status, remark, create_time, update_time) VALUES
(1, '用户性别', 'sys_user_sex', 1, 'sex', NOW(), NOW()),
(2, '菜单状态', 'sys_show_hide', 1, 'show/hide', NOW(), NOW()),
(3, '系统开关', 'sys_normal_disable', 1, 'on/off', NOW(), NOW()),
(4, '任务状态', 'sys_job_status', 1, 'job status', NOW(), NOW()),
(5, '系统是否', 'sys_yes_no', 1, 'yes/no', NOW(), NOW())""")
print("dict_type inserted")

cursor.execute("""INSERT INTO sys_dict_data (id, dict_type, dict_label, dict_value, sort, status, create_time, update_time) VALUES
(1, 'sys_user_sex', '男', '0', 1, 1, NOW(), NOW()),
(2, 'sys_user_sex', '女', '1', 2, 1, NOW(), NOW()),
(3, 'sys_user_sex', '未知', '2', 3, 1, NOW(), NOW()),
(4, 'sys_show_hide', '显示', '0', 1, 1, NOW(), NOW()),
(5, 'sys_show_hide', '隐藏', '1', 2, 1, NOW(), NOW()),
(6, 'sys_normal_disable', '正常', '0', 1, 1, NOW(), NOW()),
(7, 'sys_normal_disable', '停用', '1', 2, 1, NOW(), NOW()),
(8, 'sys_job_status', '正常', '0', 1, 1, NOW(), NOW()),
(9, 'sys_job_status', '暂停', '1', 2, 1, NOW(), NOW()),
(10, 'sys_yes_no', '是', 'Y', 1, 1, NOW(), NOW()),
(11, 'sys_yes_no', '否', 'N', 2, 1, NOW(), NOW())""")
print("dict_data inserted")

cursor.execute("""INSERT INTO sys_dept (id, parent_id, dept_name, sort, status, create_time, update_time) VALUES
(1, 0, '总公司', 1, 1, NOW(), NOW()),
(2, 1, '开发中心', 1, 1, NOW(), NOW()),
(3, 1, '运营中心', 2, 1, NOW(), NOW()),
(4, 2, '后端组', 1, 1, NOW(), NOW()),
(5, 2, '前端组', 2, 1, NOW(), NOW())""")
print("depts inserted")

cursor.execute(f"""INSERT INTO sys_user (id, username, password, nickname, dept_id, status, deleted, create_time, update_time) VALUES
(10, 'dev1', '{pwd}', '开发一', 4, 1, 0, NOW(), NOW()),
(11, 'dev2', '{pwd}', '开发二', 4, 1, 0, NOW(), NOW()),
(12, 'ops1', '{pwd}', '运营一', 3, 1, 0, NOW(), NOW())""")
print("test users inserted")

cursor.execute("""INSERT INTO sys_role_dept (role_id, dept_id) VALUES (3, 4)""")
print("role_dept inserted")

cursor.execute("""INSERT INTO biz_product (id, product_name, product_code, category, price, stock, description, status, create_time, update_time) VALUES
(1, 'MacBook Pro 14', 'MBP14-2023', '笔记本电脑', 14999.00, 10, 'Apple M2 Pro', 1, NOW(), NOW()),
(2, 'iPhone 15 Pro', 'IP15P-256', '手机', 7999.00, 20, '钛金属 A17 Pro', 1, NOW(), NOW()),
(3, 'AirPods Pro 2', 'APP2-USBC', '耳机', 1899.00, 50, '降噪 USB-C', 1, NOW(), NOW())""")
print("biz_product inserted")

cursor.execute("""INSERT INTO biz_order (id, order_no, user_id, dept_id, amount, status, create_time, update_time) VALUES
(1001, 'SO20260801001', 10, 4, 100.00, 1, NOW(), NOW()),
(1002, 'SO20260801002', 10, 4, 200.00, 0, NOW(), NOW()),
(1003, 'SO20260801003', 11, 4, 300.00, 1, NOW(), NOW()),
(1004, 'SO20260801004', 12, 3, 150.00, 0, NOW(), NOW()),
(1005, 'SO20260801005', 12, 3, 250.00, 1, NOW(), NOW())""")
print("biz_order inserted")

cursor.execute("""INSERT INTO biz_stock (id, tenant_id, product_name, quantity, warehouse, create_time, update_time) VALUES
(1, 1, '租户1-商品A', 100, '仓库A', NOW(), NOW()),
(2, 1, '租户1-商品B', 200, '仓库B', NOW(), NOW()),
(3, 2, '租户2-商品X', 50, '仓库X', NOW(), NOW()),
(4, 2, '租户2-商品Y', 80, '仓库Y', NOW(), NOW())""")
print("biz_stock inserted")

conn.commit()
print("ALL DATA INIT DONE")
cursor.close()
conn.close()