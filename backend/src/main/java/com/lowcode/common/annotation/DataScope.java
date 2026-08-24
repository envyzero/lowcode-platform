package com.lowcode.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 数据权限注解：标注在 Mapper 查询方法上。
 * 由 DataScopeAspect 按当前用户角色 data_scope 生成 SQL 片段注入参数 Map。
 * 用法：
 *   @DataScope(deptAlias = "d", userAlias = "u")
 *   @Select("SELECT ... FROM biz_order d WHERE 1=1 ${params.dataScope}")
 *   List<X> selectList(@Param("params") Map<String,Object> params);
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataScope {

    /** 部门字段别名（SQL 中表的别名，如 d） */
    String deptAlias() default "";

    /** 用户字段别名 */
    String userAlias() default "";
}