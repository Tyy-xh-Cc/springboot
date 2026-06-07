package com.zoujiangping.t3a.common.config;

import com.zoujiangping.t3a.common.config.properties.SaTokenWhiteListProperties;
import com.zoujiangping.t3a.common.constant.CryptoConstant;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final SaTokenWhiteListProperties whiteListProperties;

    /**
     *  密码加密器 Bean
     *  这样就可以在 Service 里注入 PasswordEncoder 来加密或匹配密码了
     * @return 加密密码
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // 单例，Spring Security 的加密器，线程安全，可复用,强哈希（Hash）加密，自动加盐，无法被彩虹表破解，可控的慢（毫秒级）。
        // 参数 10-12 是常见的强度值,如12，2^12 (4096) 次哈希运算，值越大越安全但计算越慢
        return new BCryptPasswordEncoder(CryptoConstant.BCRYPT_PASSWORD_STRENGTH);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 1. 关闭 CSRF（前后端分离必备，Sa-Token 有自己的一套机制，且前后端分离通常不需要）
                .csrf(csrf -> csrf.disable())

                // 2. 关闭 Session，设置无状态（不使用 JSESSIONID，完全依赖 Sa-Token 的 Token，因为我们用 Sa-Token 的 Token，不用 Security 的 Session）
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 3. 配置授权规则：所有请求都放行，具体的鉴权交给 Sa-Token 拦截器
                .authorizeHttpRequests(auth -> auth
                        // 剩余请求全部放行，交给Sa-Token拦截器处理
                        .anyRequest().permitAll()
                )

                // 4. 关闭 Security 自带的表单登录和 HTTP Basic（防止跳登录页）
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable());

        return http.build();
    }

    @PostConstruct
    public void printSecurityInfo() {
        System.out.println(">>> SecurityConfig 放行路径: " + whiteListProperties.getExcludePaths());
    }
}
