-- ============================================================
-- 项目B W3 代码生成器演示表：biz_product
-- ============================================================

USE lowcode_platform;

DROP TABLE IF EXISTS biz_product;
CREATE TABLE biz_product (
    id           BIGINT          NOT NULL COMMENT '主键',
    product_name VARCHAR(100)    NOT NULL COMMENT '商品名称',
    product_code VARCHAR(50)     NOT NULL COMMENT '商品编码',
    category     VARCHAR(50)     DEFAULT NULL COMMENT '分类',
    price        DECIMAL(10,2)   NOT NULL DEFAULT 0 COMMENT '价格',
    stock        INT             NOT NULL DEFAULT 0 COMMENT '库存',
    description  VARCHAR(500)    DEFAULT NULL COMMENT '描述',
    status       TINYINT         NOT NULL DEFAULT 1 COMMENT '状态 1上架 0下架',
    create_time  DATETIME        DEFAULT NULL COMMENT '创建时间',
    update_time  DATETIME        DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_product_code (product_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表(代码生成器演示)';

INSERT INTO biz_product (id, product_name, product_code, category, price, stock, description, status, create_time, update_time) VALUES
(1, 'MacBook Pro 14',  'MBP14-2023', '笔记本电脑', 14999.00, 10, 'Apple M2 Pro 芯片', 1, NOW(), NOW()),
(2, 'iPhone 15 Pro',   'IP15P-256',  '手机',       7999.00,  20, '钛金属设计 A17 Pro', 1, NOW(), NOW()),
(3, 'AirPods Pro 2',   'APP2-USBC',  '耳机',       1899.00,  50, '主动降噪 USB-C',     1, NOW(), NOW());