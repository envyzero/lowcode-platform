# -*- coding: utf-8 -*-
import mysql.connector

conn = mysql.connector.connect(
    host="localhost", user="root", password="root",
    database="lowcode_platform", charset="utf8mb4"
)
cursor = conn.cursor()

# biz_product
cursor.execute("""
DROP TABLE IF EXISTS biz_product;
CREATE TABLE biz_product (
    id           BIGINT          NOT NULL COMMENT 'pk',
    product_name VARCHAR(100)    NOT NULL COMMENT 'product name',
    product_code VARCHAR(50)     NOT NULL COMMENT 'product code',
    category     VARCHAR(50)     DEFAULT NULL COMMENT 'category',
    price        DECIMAL(10,2)   NOT NULL DEFAULT 0 COMMENT 'price',
    stock        INT             NOT NULL DEFAULT 0 COMMENT 'stock',
    description  VARCHAR(500)    DEFAULT NULL COMMENT 'desc',
    status       TINYINT         NOT NULL DEFAULT 1 COMMENT 'status: 1 on 0 off',
    create_time  DATETIME        DEFAULT NULL COMMENT 'create time',
    update_time  DATETIME        DEFAULT NULL COMMENT 'update time',
    PRIMARY KEY (id),
    UNIQUE KEY uk_product_code (product_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='product (codegen demo)'
""")
print("biz_product created")

cursor.execute("""
INSERT INTO biz_product (id, product_name, product_code, category, price, stock, description, status, create_time, update_time) VALUES
(1, 'MacBook Pro 14',  'MBP14-2023', 'notebook', 14999.00, 10, 'Apple M2 Pro chip', 1, NOW(), NOW()),
(2, 'iPhone 15 Pro',   'IP15P-256',  'phone',     7999.00, 20, 'Titanium A17 Pro', 1, NOW(), NOW()),
(3, 'AirPods Pro 2',   'APP2-USBC',  'earphone',  1899.00, 50, 'ANC USB-C', 1, NOW(), NOW())
""")
print("biz_product data inserted")

conn.commit()
print("W3 init done")
cursor.close()
conn.close()