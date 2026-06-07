package com.zoujiangping.t3a.common.annotation;

import com.zoujiangping.t3a.common.constant.BizType;

import java.lang.annotation.*;

@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {

    /**
     * 模块标题（如"用户管理"）
     */
    String module() default "";

    /**
     * 操作描述
     */
    String oper() default "";

    /**
     * 业务类型
     */
    BizType bizType() default BizType.OTHER;

    /**
     * 是否记录请求参数
     */
    boolean params() default true;
}
