package com.lowcode.generator.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 类型映射单元测试：验证 DB 类型 → Java 类型 映射规则。
 */
class TypeMapperTest {

    @Test
    void mapVarcharToString() {
        assertEquals("String", TypeMapper.toJavaType("varchar"));
    }

    @Test
    void mapBigintToLong() {
        assertEquals("Long", TypeMapper.toJavaType("bigint"));
    }

    @Test
    void mapDecimalToBigDecimal() {
        assertEquals("BigDecimal", TypeMapper.toJavaType("decimal"));
    }

    @Test
    void mapDatetimeToLocalDateTime() {
        assertEquals("LocalDateTime", TypeMapper.toJavaType("datetime"));
    }

    @Test
    void mapUnknownToDefaultString() {
        assertEquals("String", TypeMapper.toJavaType("geometry"));
    }
}