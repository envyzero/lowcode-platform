# -*- coding: utf-8 -*-
import mysql.connector

conn = mysql.connector.connect(
    host="localhost", user="root", password="root",
    database="lowcode_platform", charset="utf8mb4"
)
cursor = conn.cursor()

# biz_stock
cursor.execute("""
DROP TABLE IF EXISTS biz_stock;
CREATE TABLE biz_stock (
    id           BIGINT       NOT NULL COMMENT 'pk',
    tenant_id    BIGINT       NOT NULL COMMENT 'tenant id',
    product_name VARCHAR(100) NOT NULL COMMENT 'product name',
    quantity     INT          NOT NULL DEFAULT 0 COMMENT 'qty',
    warehouse    VARCHAR(50)  DEFAULT NULL COMMENT 'warehouse',
    create_time  DATETIME     DEFAULT NULL COMMENT 'create time',
    update_time  DATETIME     DEFAULT NULL COMMENT 'update time',
    PRIMARY KEY (id),
    KEY idx_tenant_id (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='stock (multi-tenant demo)'
""")
print("biz_stock created")

cursor.execute("""
INSERT INTO biz_stock (id, tenant_id, product_name, quantity, warehouse, create_time, update_time) VALUES
(1, 1, 'tenant1-itemA', 100, 'warehouseA', NOW(), NOW()),
(2, 1, 'tenant1-itemB', 200, 'warehouseB', NOW(), NOW()),
(3, 2, 'tenant2-itemX', 50,  'warehouseX', NOW(), NOW()),
(4, 2, 'tenant2-itemY', 80,  'warehouseY', NOW(), NOW())
""")
print("biz_stock data inserted")

conn.commit()
print("W6 init done")
cursor.close()
conn.close()