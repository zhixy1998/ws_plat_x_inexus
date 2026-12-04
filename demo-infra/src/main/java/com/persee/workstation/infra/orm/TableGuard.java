package com.persee.workstation.infra.orm;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 表隔离守卫：标注在 Service 类或方法上，为当前调用临时放行指定表。
 * 未标注时，SQL 访问的表必须命中 infra.table-guard.allowed-prefixes 或 allowed-tables。
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface TableGuard {

    /** 额外放行的表名（精确匹配，忽略大小写） */
    String[] value() default {};

    /** 是否完全绕过守卫，谨慎使用 */
    boolean bypass() default false;
}
