package com.lowcode.generator.domain;

import lombok.Data;

import java.util.List;

/**
 * 表结构元数据：表基本信息 + 列列表。代码生成器的输入模型。
 */
@Data
public class TableMeta {

    /** 表名 */
    private String tableName;

    /** 表注释（用作类名基础词，如"用户管理"） */
    private String tableComment;

    /** 实体类名（如 SysUser） */
    private String className;

    /** 实体类名首字母小写（如 sysUser） */
    private String classNameLower;

    /** 包路径（如 com.lowcode.gen） */
    private String packageName;

    /** 模块名（如 system） */
    private String moduleName;

    /** 业务名（类名首字母小写去掉模块前缀后的短名） */
    private String businessName;

    /** 列列表 */
    private List<ColumnMeta> columns;
}