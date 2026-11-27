package com.xingqiu.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口鉴权注解
 *
 * 标注在方法（或整个 Controller）上，AuthInterceptor 会先校验登录态。
 *   - @AuthCheck              登录即可访问
 *   - @AuthCheck(mustRole = 1) 必须是管理员
 * 不标注的接口默认公开（登录、注册等）。
 */
@Target({ElementType.METHOD// 方法上
        , ElementType.TYPE}// // 类上
)
@Retention(RetentionPolicy.RUNTIME)
public @interface AuthCheck {

    /** 需要的角色，默认 0（登录即可） */
    int mustRole() default 0;
}
