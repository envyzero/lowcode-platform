-- ============================================================
-- 项目B W6 多租户演示表：biz_stock
-- ============================================================

USE lowcode_platform;

DROP TABLE IF EXISTS biz_stock;
CREATE TABLE biz_stock (
    id           BIGINT       NOT NULL COMMENT '主键',
    tenant_id    BIGINT       NOT NULL COMMENT '租户ID',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    quantity     INT          NOT NULL DEFAULT 0 COMMENT '库存数量',
    warehouse    VARCHAR(50)  DEFAULT NULL COMMENT '仓库',
    create_time  DATETIME     DEFAULT NULL COMMENT '创建时间',
    update_time  DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_tenant_id (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表(多租户演示)';

-- 租户1 数据
INSERT INTO biz_stock (id, tenant_id, product_name, quantity, warehouse, create_time, update_time) VALUES
(1, 1, '租户1-商品A', 100, '仓库A', NOW(), NOW()),
(2, 1, '租户1-商品B', 200, '仓库B', NOW(), NOW());

-- 租户2 数据
INSERT INTO biz_stock (id, tenant_id, product_name, quantity, warehouse, create_time, update_time) VALUES
(3, 2, '租户2-商品X', 50,  '仓库X', NOW(), NOW()),
(4, 2, '租户2-商品Y', 80,  '仓库Y', NOW(), NOW());