package com.zoujiangping.t3a.auth.annotation;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.zoujiangping.t3a.common.constant.BizType;
import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
@Documented
@SaCheckRole  // 组合 Sa-Token 原生注解
public @interface Role {

    @AliasFor(annotation = SaCheckRole.class, attribute = "value")
    String[] value() default {};

    String oper() default "";

    @AliasFor(annotation = SaCheckRole.class, attribute = "mode")
    SaMode mode() default SaMode.AND;

    @AliasFor(annotation = SaCheckRole.class, attribute = "type")
    String type() default "";

    BizType bizType() default BizType.OTHER;
}
