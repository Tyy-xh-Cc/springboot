package com.zoujiangping.t3a.common.config;

import com.zoujiangping.t3a.common.config.properties.EmailProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

@Configuration
@RequiredArgsConstructor
public class EmailConfig {

    private final EmailProperties emailProperties;

    @Bean
    public JavaMailSenderImpl mailSender() {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();

        // 设置参数
        mailSender.setHost(emailProperties.getHost());
        mailSender.setUsername(emailProperties.getUsername());
        mailSender.setPassword(emailProperties.getAuth_code());

        Properties properties = mailSender.getJavaMailProperties();
        mailSender.setJavaMailProperties(emailProperties.getEmailProperties(properties));

        return mailSender;
    }
}
