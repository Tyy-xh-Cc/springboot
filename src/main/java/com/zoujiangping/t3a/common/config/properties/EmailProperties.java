package com.zoujiangping.t3a.common.config.properties;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import java.util.Properties;

@Component
@Getter
public class EmailProperties {

    @Value("${spring.email.host}")
    private  String  host;

    @Value("${spring.email.username}")
    private  String    username;

    @Value("${spring.email.authcode}")
    private  String  auth_code;

    @Value("${spring.email.protocol}")
    private  String    protocol;

    @Value("${spring.email.mail.smtp.auth}")
    private  boolean   mail_smtp_auth;

    @Value("${spring.email.mail.smtp.port}")
    private  int       mail_smtp_port;

    @Value("${spring.email.mail.smtp.starttls.enable}")
    private  boolean   mail_smtp_starttls_enable;

    @Value("${spring.email.mail.smtp.starttls.required}")
    private  boolean   mail_smtp_starttls_required;

    @Value("${spring.email.mail.smtp.ssl.enable}")
    private  boolean    mail_smtp_ssl_enable;

    @Value("${spring.email.default-encoding}")
    private  String    default_encoding;

    @Value("${spring.email.from}")
    public   String    from;

    @Value("${spring.email.asynchronous}")
    public   boolean    asynchronous;

    @Value("${spring.email.mail.debug}")
    private  boolean   mail_debug;

    @Value("${spring.email.socketFactory}")
    private  String   socketFactory;

    @Bean
    public Properties getEmailProperties(Properties properties)
    {
        properties.setProperty("mail.smtp.host", host);
        properties.setProperty("protocol", protocol);
        properties.setProperty("mail.smtp.port", String.valueOf(mail_smtp_port));
        properties.setProperty("mail.debug", String.valueOf(mail_debug));
        properties.setProperty("mail.smtp.ssl.enable", String.valueOf(mail_smtp_ssl_enable));
        properties.setProperty("default-encoding", default_encoding);
        properties.put("mail.smtp.auth", mail_smtp_auth);
        properties.put("mail.smtp.starttls.enable", mail_smtp_starttls_enable);
        properties.put("mail.smtp.starttls.required", mail_smtp_starttls_required);
        properties.put("mail.smtp.socketFactory", socketFactory);

        return properties;
    }
}
