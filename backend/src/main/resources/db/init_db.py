# -*- coding: utf-8 -*-
import mysql.connector

conn = mysql.connector.connect(
    host="localhost",
    user="root",
    password="root",
    charset="utf8mb4"
)
cursor = conn.cursor()

# 1. 创建数据库
cursor.execute("DROP DATABASE IF EXISTS lowcode_platform")
cursor.execute("CREATE DATABASE lowcode_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci")
cursor.execute("USE lowcode_platform")
print("Database created")

# 2. sys_user
cursor.execute("""
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id           BIGINT       NOT NULL COMMENT '主键',
    username     VARCHAR(50)  NOT NULL COMMENT '用户名',
    password     VARCHAR(100) NOT NULL COMMENT '密码(BCrypt)',
    nickname     VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    email        VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    phone        VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    dept_id      BIGINT       DEFAULT NULL COMMENT '部门ID',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 1正常 0停用',
    deleted      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
    create_time  DATETIME     DEFAULT NULL COMMENT '创建时间',
    update_time  DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表'
""")
print("sys_user created")

# 3. sys_role
cursor.execute("""
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id           BIGINT      NOT NULL COMMENT '主键',
    role_name    VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_key     VARCHAR(50) NOT NULL COMMENT '角色标识',
    sort         INT         NOT NULL DEFAULT 0 COMMENT '排序',
    status       TINYINT     NOT NULL DEFAULT 1 COMMENT '状态 1正常 0停用',
    remark       VARCHAR(255) DEFAULT NULL COMMENT '备注',
    data_scope   TINYINT     NOT NULL DEFAULT 1 COMMENT '数据范围：1全部 2自定义 3本部门及以下 4仅本人',
    deleted      TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    create_time  DATETIME    DEFAULT NULL COMMENT '创建时间',
    update_time  DATETIME    DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_key (role_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表'
""")
print("sys_role created")

# 4. sys_menu
cursor.execute("""
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id           BIGINT      NOT NULL COMMENT '主键',
    parent_id    BIGINT      NOT NULL DEFAULT 0 COMMENT '父菜单ID',
    menu_name    VARCHAR(50) NOT NULL COMMENT '菜单名称',
    menu_type    TINYINT     NOT NULL COMMENT '类型：1目录 2菜单 3按钮',
    path         VARCHAR(200) DEFAULT NULL COMMENT '路由路径',
    component    VARCHAR(255) DEFAULT NULL COMMENT '组件路径',
    perms        VARCHAR(100) DEFAULT NULL COMMENT '权限标识',
    icon         VARCHAR(50)  DEFAULT NULL COMMENT '图标',
    sort         INT         NOT NULL DEFAULT 0 COMMENT '排序',
    status       TINYINT     NOT NULL DEFAULT 1 COMMENT '状态',
    create_time  DATETIME    DEFAULT NULL COMMENT '创建时间',
    update_time  DATETIME    DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表'
""")
print("sys_menu created")

# 5. sys_user_role
cursor.execute("""
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表'
""")
print("sys_user_role created")

# 6. sys_role_menu
cursor.execute("""
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表'
""")
print("sys_role_menu created")

# 7. sys_dict_type
cursor.execute("""
DROP TABLE IF EXISTS sys_dict_type;
CREATE TABLE sys_dict_type (
    id           BIGINT      NOT NULL COMMENT '主键',
    dict_name    VARCHAR(100) NOT NULL COMMENT '字典名称',
    dict_type    VARCHAR(100) NOT NULL COMMENT '字典类型',
    status       TINYINT     NOT NULL DEFAULT 1 COMMENT '状态',
    remark       VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time  DATETIME    DEFAULT NULL COMMENT '创建时间',
    update_time  DATETIME    DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_dict_type (dict_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典类型表'
""")
print("sys_dict_type created")

# 8. sys_dict_data
cursor.execute("""
DROP TABLE IF EXISTS sys_dict_data;
CREATE TABLE sys_dict_data (
    id           BIGINT      NOT NULL COMMENT '主键',
    dict_type    VARCHAR(100) NOT NULL COMMENT '字典类型',
    dict_label   VARCHAR(100) NOT NULL COMMENT '字典标签',
    dict_value   VARCHAR(100) NOT NULL COMMENT '字典值',
    sort         INT         NOT NULL DEFAULT 0 COMMENT '排序',
    status       TINYINT     NOT NULL DEFAULT 1 COMMENT '状态',
    remark       VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time  DATETIME    DEFAULT NULL COMMENT '创建时间',
    update_time  DATETIME    DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典数据表'
""")
print("sys_dict_data created")

# 9. sys_dept
cursor.execute("""
DROP TABLE IF EXISTS sys_dept;
CREATE TABLE sys_dept (
    id           BIGINT      NOT NULL COMMENT '主键',
    parent_id    BIGINT      NOT NULL DEFAULT 0 COMMENT '父部门ID',
    dept_name    VARCHAR(50) NOT NULL COMMENT '部门名称',
    sort         INT         NOT NULL DEFAULT 0 COMMENT '排序',
    status       TINYINT     NOT NULL DEFAULT 1 COMMENT '状态',
    create_time  DATETIME    DEFAULT NULL COMMENT '创建时间',
    update_time  DATETIME    DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表'
""")
print("sys_dept created")

# 10. 初始数据
cursor.execute("""
INSERT INTO sys_user (id, username, password, nickname, status, deleted, create_time, update_time)
VALUES (1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '系统管理员', 1, 0, NOW(), NOW())
""")
print("admin user inserted")

cursor.execute("""
INSERT INTO sys_role (id, role_name, role_key, sort, status, remark, data_scope, deleted, create_time, update_time) VALUES
(1, '超级管理员', 'admin', 1, 1, '拥有所有权限', 1, 0, NOW(), NOW()),
(2, '普通用户',   'common', 2, 1, '默认角色', 4, 0, NOW(), NOW())
""")
print("roles inserted")

cursor.execute("""
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, sort, status, create_time, update_time) VALUES
(100, 0, '系统管理', 1, '/system', NULL, NULL, 'setting', 1, 1, NOW(), NOW()),
(101, 100, '用户管理', 2, 'user', 'system/user/index', 'system:user:list', 'user', 1, 1, NOW(), NOW()),
(102, 100, '角色管理', 2, 'role', 'system/role/index', 'system:role:list', 'peoples', 2, 1, NOW(), NOW()),
(103, 100, '菜单管理', 2, 'menu', 'system/menu/index', 'system:menu:list', 'tree-table', 3, 1, NOW(), NOW()),
(1001, 101, '用户新增', 3, NULL, NULL, 'system:user:add', NULL, 1, 1, NOW(), NOW()),
(1002, 101, '用户编辑', 3, NULL, NULL, 'system:user:edit', NULL, 2, 1, NOW(), NOW()),
(1003, 101, '用户删除', 3, NULL, NULL, 'system:user:remove', NULL, 3, 1, NOW(), NOW()),
(1004, 102, '角色新增', 3, NULL, NULL, 'system:role:add', NULL, 1, 1, NOW(), NOW()),
(1005, 102, '角色编辑', 3, NULL, NULL, 'system:role:edit', NULL, 2, 1, NOW(), NOW()),
(1006, 102, '角色删除', 3, NULL, NULL, 'system:role:remove', NULL, 3, 1, NOW(), NOW()),
(1007, 103, '菜单新增', 3, NULL, NULL, 'system:menu:add', NULL, 1, 1, NOW(), NOW()),
(1008, 103, '菜单编辑', 3, NULL, NULL, 'system:menu:edit', NULL, 2, 1, NOW(), NOW()),
(1009, 103, '菜单删除', 3, NULL, NULL, 'system:menu:remove', NULL, 3, 1, NOW(), NOW())
""")
print("menus inserted")

cursor.execute("INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1)")
print("user_role inserted")

cursor.execute("INSERT INTO sys_role_menu (role_id, menu_id) SELECT 1, id FROM sys_menu")
print("role_menu inserted")

cursor.execute("""
INSERT INTO sys_dict_type (id, dict_name, dict_type, status, remark, create_time, update_time) VALUES
(1, '用户性别', 'sys_user_sex', 1, '用户性别列表', NOW(), NOW()),
(2, '菜单状态', 'sys_show_hide', 1, '菜单状态列表', NOW(), NOW()),
(3, '系统开关', 'sys_normal_disable', 1, '系统开关列表', NOW(), NOW()),
(4, '任务状态', 'sys_job_status', 1, '任务状态列表', NOW(), NOW()),
(5, '系统是否', 'sys_yes_no', 1, '系统是否列表', NOW(), NOW())
""")
print("dict_type inserted")

cursor.execute("""
INSERT INTO sys_dict_data (id, dict_type, dict_label, dict_value, sort, status, create_time, update_time) VALUES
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
(11, 'sys_yes_no', '否', 'N', 2, 1, NOW(), NOW())
""")
print("dict_data inserted")

cursor.execute("""
INSERT INTO sys_dept (id, parent_id, dept_name, sort, status, create_time, update_time) VALUES
(1, 0, '总公司', 1, 1, NOW(), NOW()),
(2, 1, '开发中心', 1, 1, NOW(), NOW()),
(3, 1, '运营中心', 2, 1, NOW(), NOW())
""")
print("depts inserted")

conn.commit()
print("W1 init done")
cursor.close()
conn.close()