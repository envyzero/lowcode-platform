-- ============================================================
-- 项目B W2 新增菜单脚本（在初始化之后执行）
-- 新增：部门/字典/操作日志/在线用户 菜单 + 按钮权限码
-- ============================================================

USE lowcode_platform;

-- 系统管理下新增子菜单（挂在 100 目录下）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, sort, status, create_time, update_time) VALUES
(104, 100, '部门管理', 2, 'dept', 'system/dept/index', 'system:dept:list', 'tree', 4, 1, NOW(), NOW()),
(105, 100, '字典管理', 2, 'dict', 'system/dict/index', 'system:dict:list', 'dict', 5, 1, NOW(), NOW());

-- 新增"系统监控"目录 + 操作日志/在线用户
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, sort, status, create_time, update_time) VALUES
(200, 0, '系统监控', 1, '/monitor', NULL, NULL, 'monitor', 2, 1, NOW(), NOW()),
(201, 200, '操作日志', 2, 'operlog', 'monitor/operlog/index', 'monitor:operlog:list', 'log', 1, 1, NOW(), NOW()),
(202, 200, '在线用户', 2, 'online', 'monitor/online/index', 'monitor:online:list', 'online', 2, 1, NOW(), NOW());

-- 按钮权限码
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, sort, status, create_time, update_time) VALUES
(1010, 104, '部门新增', 3, NULL, NULL, 'system:dept:add', NULL, 1, 1, NOW(), NOW()),
(1011, 104, '部门修改', 3, NULL, NULL, 'system:dept:edit', NULL, 2, 1, NOW(), NOW()),
(1012, 104, '部门删除', 3, NULL, NULL, 'system:dept:remove', NULL, 3, 1, NOW(), NOW()),
(1013, 105, '字典新增', 3, NULL, NULL, 'system:dict:add', NULL, 1, 1, NOW(), NOW()),
(1014, 105, '字典修改', 3, NULL, NULL, 'system:dict:edit', NULL, 2, 1, NOW(), NOW()),
(1015, 105, '字典删除', 3, NULL, NULL, 'system:dict:remove', NULL, 3, 1, NOW(), NOW()),
(1016, 201, '日志删除', 3, NULL, NULL, 'monitor:operlog:remove', NULL, 1, 1, NOW(), NOW()),
(1017, 202, '强制下线', 3, NULL, NULL, 'monitor:online:forceLogout', NULL, 1, 1, NOW(), NOW());

-- admin 角色绑定新增菜单
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu WHERE id NOT IN (SELECT menu_id FROM sys_role_menu WHERE role_id = 1);