package com.persee.workstation.infra.audit;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AuditLog {

    /** 操作描述，例如“用户登录” */
    String value() default "";

    /** 模块，例如“system” */
    String module() default "";

    /** 是否记录方法参数（会做简单脱敏） */
    boolean includeArgs() default true;
}
