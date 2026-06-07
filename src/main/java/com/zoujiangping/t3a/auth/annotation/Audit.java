package com.zoujiangping.t3a.auth.annotation;

import com.zoujiangping.t3a.common.constant.BizType;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Audit {
    String oper() default "";

    BizType bizType() default BizType.OTHER;
}
