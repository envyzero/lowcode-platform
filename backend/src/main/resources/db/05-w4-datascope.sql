-- ============================================================
-- 项目B W4 数据权限演示数据：biz_order + 测试用户/角色/部门
-- 数据权限：1全部 2本部门及以下 3本部门 4仅本人 5自定义
-- ============================================================

USE lowcode_platform;

DROP TABLE IF EXISTS biz_order;
CREATE TABLE biz_order (
    id          BIGINT      NOT NULL COMMENT '主键',
    order_no    VARCHAR(50) NOT NULL COMMENT '订单号',
    user_id     BIGINT      NOT NULL COMMENT '所属用户',
    dept_id     BIGINT      NOT NULL COMMENT '所属部门',
    amount      DECIMAL(10,2) NOT NULL COMMENT '金额',
    status      TINYINT     NOT NULL DEFAULT 0 COMMENT '状态：0草稿 1完成',
    remark      VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time DATETIME    DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME    DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表(数据权限演示)';

-- 部门结构：总公司(1) > 开发中心(2) > 后端组(4)、前端组(5)；运营中心(3)
INSERT INTO sys_dept (id, parent_id, dept_name, sort, status, create_time, update_time) VALUES
(4, 2, '后端组', 1, 1, NOW(), NOW()),
(5, 2, '前端组', 2, 1, NOW(), NOW());

-- 测试用户：dev1/dev1 (后端组)、dev2/dev2 (后端组)、ops1/ops1 (运营中心)
-- 密码统一 123456 的 BCrypt（与 admin123 同哈希）
INSERT INTO sys_user (id, username, password, nickname, dept_id, status, deleted, create_time, update_time) VALUES
(10, 'dev1', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '开发一', 4, 1, 0, NOW(), NOW()),
(11, 'dev2', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '开发二', 4, 1, 0, NOW(), NOW()),
(12, 'ops1', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '运营一', 3, 1, 0, NOW(), NOW());

-- 角色绑定：部门管理员(data_scope=3 本部门及以下)、common(4 仅本人)
INSERT INTO sys_role (id, role_name, role_key, sort, status, remark, data_scope, deleted, create_time, update_time) VALUES
(3, '部门管理员', 'dept_mgr', 3, 1, '本部门及以下', 3, 0, NOW(), NOW());

INSERT INTO sys_user_role (user_id, role_id) VALUES
(10, 2), (11, 2), (12, 2),   -- 均是 common(仅本人)
(10, 3);                     -- dev1 兼任部门管理员(本部门及以下)

-- 订单数据：dev1 2条(后端组4)、dev2 1条(后端组4)、ops1 2条(运营中心3)
INSERT INTO biz_order (id, order_no, user_id, dept_id, amount, status, create_time, update_time) VALUES
(1001, 'SO20260801001', 10, 4, 100.00, 1, NOW(), NOW()),
(1002, 'SO20260801002', 10, 4, 200.00, 0, NOW(), NOW()),
(1003, 'SO20260801003', 11, 4, 300.00, 1, NOW(), NOW()),
(1004, 'SO20260801004', 12, 3, 150.00, 0, NOW(), NOW()),
(1005, 'SO20260801005', 12, 3, 250.00, 1, NOW(), NOW());