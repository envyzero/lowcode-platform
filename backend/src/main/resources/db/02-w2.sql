-- ============================================================
-- 项目B W2 系统管理增量：操作日志表 + 角色数据范围列 + 角色部门关联表
-- ============================================================

USE lowcode_platform;

-- 1. 操作日志表
DROP TABLE IF EXISTS sys_oper_log;
CREATE TABLE sys_oper_log (
    id            BIGINT       NOT NULL COMMENT '主键',
    title         VARCHAR(50)  DEFAULT '' COMMENT '模块标题',
    business_type INT          DEFAULT 0 COMMENT '业务类型：0其它 1新增 2修改 3删除',
    method        VARCHAR(100) DEFAULT '' COMMENT '方法名称',
    request_method VARCHAR(10) DEFAULT '' COMMENT '请求方式',
    operator_type TINYINT      DEFAULT 0 COMMENT '操作类别：0其它 1后台用户 2手机端用户',
    oper_name     VARCHAR(50)  DEFAULT '' COMMENT '操作人员',
    dept_name     VARCHAR(50)  DEFAULT '' COMMENT '部门名称',
    oper_url      VARCHAR(255) DEFAULT '' COMMENT '请求URL',
    oper_ip       VARCHAR(128) DEFAULT '' COMMENT '主机地址',
    oper_location VARCHAR(255) DEFAULT '' COMMENT '操作地点',
    oper_param    VARCHAR(2000) DEFAULT '' COMMENT '请求参数',
    json_result   VARCHAR(2000) DEFAULT '' COMMENT '返回参数',
    status        TINYINT      DEFAULT 0 COMMENT '状态：0正常 1异常',
    error_msg     VARCHAR(2000) DEFAULT '' COMMENT '错误消息',
    oper_time     DATETIME     DEFAULT NULL COMMENT '操作时间',
    cost_time     BIGINT       DEFAULT 0 COMMENT '耗时(ms)',
    PRIMARY KEY (id),
    KEY idx_oper_time (oper_time),
    KEY idx_oper_name (oper_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志记录';

-- 2. 角色表 data_scope 列（01-init.sql 已含，这里兼容已有库）
ALTER TABLE sys_role ADD COLUMN IF NOT EXISTS data_scope TINYINT NOT NULL DEFAULT 1 COMMENT '数据范围：1全部 2自定义 3本部门及以下 4仅本人' AFTER remark;

-- 3. 角色-部门关联表（数据权限自定义范围用）
DROP TABLE IF EXISTS sys_role_dept;
CREATE TABLE sys_role_dept (
    role_id BIGINT NOT NULL COMMENT '角色ID',
    dept_id BIGINT NOT NULL COMMENT '部门ID',
    PRIMARY KEY (role_id, dept_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色部门关联表(数据权限自定义)';

-- 更新现有角色 data_scope
UPDATE sys_role SET data_scope = 1 WHERE role_key = 'admin';
UPDATE sys_role SET data_scope = 4 WHERE role_key = 'common';