package com.wjd.annotation;

import java.lang.annotation.*;

/**
 * 标注在 Controller 方法上，声明所需角色。
 * 支持多角色（任一匹配即可）。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {
    /** 允许访问的角色编码，满足任一即可 */
    String[] value();
}
