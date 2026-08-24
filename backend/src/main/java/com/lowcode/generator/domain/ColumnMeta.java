package com.lowcode.generator.domain;

import lombok.Data;

/**
 * 表结构元数据：从 information_schema 读取一张表的全部列信息。
 */
@Data
public class ColumnMeta {

    /** 列名 */
    private String columnName;

    /** 列名（驼峰，用于 Java 属性） */
    private String propertyName;

    /** 列名（首字母大写驼峰） */
    private String propertyNameCap;

    /** 数据库类型（如 varchar / bigint / datetime） */
    private String columnType;

    /** Java 类型（如 String / Long / LocalDateTime） */
    private String javaType;

    /** 注释 */
    private String comment;

    /** 是否主键 */
    private boolean primaryKey;

    /** 是否可空：true可空 */
    private boolean nullable;

    /** 默认值 */
    private String columnDefault;

    /** 自增 */
    private String extra;
}