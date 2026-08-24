package com.lowcode.generator.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.lowcode.generator.domain.ColumnMeta;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 元数据读取：直接查询 information_schema，无需业务表。
 * 这是代码生成器的核心——通过数据库自身元数据反向生成代码。
 * InterceptorIgnore：跳过租户/分页等插件——information_schema 无 tenant_id 列，
 * 且 TenantLineHandler.ignoreTable 只收表名不收 schema 前缀，白名单拦不住。
 */
@InterceptorIgnore(tenantLine = "true")
public interface GeneratorMetaMapper {

    /** 查询当前库所有业务表（排除系统表） */
    @Select("SELECT table_name AS tableName, table_comment AS tableComment " +
            "FROM information_schema.tables " +
            "WHERE table_schema = #{dbName} AND table_name NOT LIKE 'sys_%' AND table_name NOT LIKE 'act_%' AND table_name NOT LIKE 'flw_%' " +
            "ORDER BY table_name")
    List<Map<String, Object>> selectTables(@Param("dbName") String dbName);

    /** 查询一张表的所有列（含类型/注释/主键/可空/默认值） */
    @Select("SELECT " +
            "  c.column_name AS columnName, " +
            "  c.column_type AS columnType, " +
            "  c.data_type AS dataType, " +
            "  c.column_comment AS comment, " +
            "  c.is_nullable AS isNullable, " +
            "  c.column_default AS columnDefault, " +
            "  c.extra AS extra, " +
            "  IF(k.column_name IS NOT NULL, 'PRI', '') AS columnKey " +
            "FROM information_schema.columns c " +
            "LEFT JOIN information_schema.key_column_usage k " +
            "  ON k.table_schema = c.table_schema AND k.table_name = c.table_name " +
            "  AND k.column_name = c.column_name AND k.constraint_name = 'PRIMARY' " +
            "WHERE c.table_schema = #{dbName} AND c.table_name = #{tableName} " +
            "ORDER BY c.ordinal_position")
    List<Map<String, Object>> selectColumns(@Param("dbName") String dbName,
                                            @Param("tableName") String tableName);

    /** 查询单张表的表注释 */
    @Select("SELECT table_comment AS tableComment FROM information_schema.tables " +
            "WHERE table_schema = #{dbName} AND table_name = #{tableName}")
    Map<String, Object> selectTableComment(@Param("dbName") String dbName,
                                           @Param("tableName") String tableName);
}