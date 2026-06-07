package com.zoujiangping.t3a;

import com.alicp.jetcache.anno.config.EnableMethodCache;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;


@SpringBootApplication
@ComponentScan(basePackages = {
        "com.zoujiangping.t3a", // 扫描你自己的业务代码
        "com.anji.captcha.config", // 扫描 aj-captcha 的配置类（必须）
        "com.anji.captcha.service", // 扫描 aj-captcha 的服务类（必须）
        "org.springframework.util"
        // 注意：这里故意不写 "com.anji.captcha.controller"
        // 这样就屏蔽了第三方自带的接口
})
@MapperScan({"com.zoujiangping.t3a.system.mapper","com.zoujiangping.t3a.auth.mapper"})
@EnableCaching
@EnableMethodCache(basePackages = "com.zoujiangping.t3a.system.service")
@EnableAspectJAutoProxy(proxyTargetClass = true, exposeProxy = true)
public class SpringbootT3aApplication {

    public static void main(String[] args) throws Exception {
        SpringApplication.run(SpringbootT3aApplication.class, args);
    }
}
