package com.lowcode.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解：标注在 Controller 方法上，由 AOP 切面自动记录调用信息。
 * 用法：@OperLog(module = "用户管理", operation = "新增")
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperLog {

    /** 模块名 */
    String module() default "";

    /** 操作类型 */
    String operation() default "";
}