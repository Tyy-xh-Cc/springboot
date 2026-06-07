package com.zoujiangping.t3a.common.config;

import com.github.xingfudeshi.knife4j.spring.configuration.Knife4jProperties;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class Knife4jConfig implements WebMvcConfigurer {
    private static final String SERVICE_URL = "http://127.0.0.1:8080/api/doc.html";
    private static final String API_INFO_TITLE = "D3Lite API";
    private static final String API_INFO_VERSION = "V1.0";
    private static final String API_INFO_DESCRIPTION = "Api接口列表";
    private static final String API_INFO_LICENSE = "内部文档,违拷必究";
    private static final String API_INFO_EMAIL = "200580231@qq.com";
    private static final String API_INFO_NAME = "8023";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title(API_INFO_TITLE)
                        .description(API_INFO_DESCRIPTION)
                        .version(API_INFO_VERSION)
                        .contact(new Contact().name(API_INFO_NAME).email(API_INFO_EMAIL))
                        .license(new License().name(API_INFO_LICENSE).url(SERVICE_URL)) );
    }


    // 映射 Knife4j 静态资源到 /api 下
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射 /api/doc.html → Knife4j 的 doc.html
        registry.addResourceHandler("/api/doc.html")
                .addResourceLocations("classpath:/META-INF/resources/");

        // 映射 /api/webjars/** → Swagger/Knife4j 的 JS/CSS
        registry.addResourceHandler("/api/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/");
    }
}
