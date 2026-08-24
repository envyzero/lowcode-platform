package com.lowcode.generator.service;

/**
 * 数据库类型 → Java 类型 映射工具。
 */
public final class TypeMapper {

    private TypeMapper() {
    }

    public static String toJavaType(String dataType) {
        if (dataType == null) {
            return "String";
        }
        return switch (dataType.toLowerCase()) {
            case "bigint", "int", "integer", "tinyint", "smallint", "mediumint" -> "Long";
            case "decimal", "double", "float", "numeric" -> "BigDecimal";
            case "datetime", "timestamp" -> "LocalDateTime";
            case "date" -> "LocalDate";
            case "time" -> "LocalTime";
            case "bit", "boolean" -> "Boolean";
            case "json" -> "String";
            default -> "String";
        };
    }
}