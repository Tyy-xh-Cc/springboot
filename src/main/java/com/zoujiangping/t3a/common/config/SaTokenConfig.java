package com.zoujiangping.t3a.common.config;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.jwt.StpLogicJwtForMixin;
import cn.dev33.satoken.stp.StpInterface;
import cn.dev33.satoken.stp.StpLogic;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.strategy.SaAnnotationStrategy;
import com.zoujiangping.t3a.common.config.properties.SaTokenWhiteListProperties;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.aspectj.weaver.AnnotatedElement;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.util.Collections;
import java.util.List;

/**
 * Sa-Token 配置类： MVC 拦截器 + JWT + 权限
 * 配置拦截规则和放行路径
 */
@Configuration
@RequiredArgsConstructor
@Order(1) // 强制让这个配置类最先加载
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
public class SaTokenConfig implements WebMvcConfigurer {

    private final SaTokenWhiteListProperties saTokenWhiteListProperties;

    //  注意不能使用 import org.aspectj.weaver.AnnotatedElement
    @PostConstruct
    // 自定义注解不生效的根本原因只有一个：没走 Spring 的元注解合并
    public void rewrite() {
        // 让 Sa-Token 找注解时用 Spring 的元注解合并
        // 这样 @Perm → 上面的 @SaCheckPermission 才能被"看见"
        SaAnnotationStrategy.instance.getAnnotation =
                AnnotatedElementUtils::getMergedAnnotation;
    }

    // 1. JWT 混合模式
    /**
     * 注册 JWT 混合模式
     */
    @Bean
    public StpLogic stpLogic() {
        return new StpLogicJwtForMixin();
    }

    // 2. 拦截器
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        List<String> allExclude = saTokenWhiteListProperties.getExcludePaths();

        // 登录校验拦截器, 注册 Sa-Token 拦截器，校验登录状态（只做登录校验，注解鉴权由 Sa-Token AOP 自动处理）
        registry.addInterceptor(new SaInterceptor(handler -> {
                    // 直接校验登录（Sa-Token 会自动跳过 excludePathPatterns）
                    StpUtil.checkLogin();
                }))
                .addPathPatterns("/**")
                .excludePathPatterns(allExclude);
    }

    // 3. 权限接口
    // 1. 定义一个成员变量，持有 StpInterface 实例
    private StpInterface stpInterfaceInstance;

    /**
     * 2. 创建 Bean 的同时，保存到成员变量中
     */
    @Bean
    public StpInterface stpInterface() {
        // 使用静态内部类，确保类名不为 null，且日志可打印
        this.stpInterfaceInstance = new CustomStpInterface();
        return this.stpInterfaceInstance;
    }

    /**
     * 3. 关键步骤：在配置类构造完成后，手动注册到 SaManager
     * 绕过 SPI 扫描，解决 日志显示：SA [INFO] -->: 全局组件 StpInterface 载入成功: null  问题
     */
    @PostConstruct
    public void init() {
        if (this.stpInterfaceInstance != null) {
            // 强制将实例注册到 Sa-Token 的全局管理中
            SaManager.setStpInterface(this.stpInterfaceInstance);
        }
    }

    /**
     * 4. 注册 Sa-Token 权限认证接口, 静态内部类，确保类路径明确
     * 静态内部类：确保类名明确，不被 Spring 代理干扰
     */
    static class CustomStpInterface implements StpInterface {
        /**
         * 返回一个账号所拥有的角色标识集合
         */
        @Override
        public List<String> getRoleList(Object loginId, String loginType) {
            // 从当前 Session 中获取角色列表
            if (loginId == null) {
                return Collections.emptyList();
            }
            List<String> roles = getSessionAttribute("roles");
            System.out.println(">>> 当前用户 [" + loginId + "] 的角色列表: " + roles);
            return roles;
        }

        /**
         * 返回一个账号所拥有的权限标识集合
         */
        @Override
        public List<String> getPermissionList(Object loginId, String loginType) {
            // 从当前 Session 中获取权限列表
            if (loginId == null) {
                return Collections.emptyList();
            }

            List<String> permissions = getSessionAttribute("permissions");
            System.out.println(">>> 当前用户 [" + loginId + "] 的权限列表: " + permissions);
            return permissions;
        }

        @SuppressWarnings("unchecked")
        private List<String> getSessionAttribute(String key) {
            try {
                Object obj = StpUtil.getSession().get(key);
                if (obj instanceof List<?>) {
                    return (List<String>) obj;
                }
            } catch (Exception ignored) {}
            return Collections.emptyList();
        }
    }
}
