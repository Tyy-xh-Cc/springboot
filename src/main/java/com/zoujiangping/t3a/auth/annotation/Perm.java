package com.zoujiangping.t3a.auth.annotation;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import com.zoujiangping.t3a.common.constant.BizType;
import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.METHOD, ElementType.TYPE })
@Documented
@SaCheckPermission // 组合 Sa-Token 原生注解
public @interface Perm {

    @AliasFor(annotation = SaCheckPermission.class, attribute = "value")
    String[] value() default {};

    String oper() default "";

    @AliasFor(annotation = SaCheckPermission.class, attribute = "mode")
    SaMode mode() default SaMode.AND;

    @AliasFor(annotation = SaCheckPermission.class, attribute = "orRole")
    String[] orRole() default {};

    @AliasFor(annotation = SaCheckPermission.class, attribute = "type")
    String type() default "";

    BizType bizType() default BizType.OTHER;
}
