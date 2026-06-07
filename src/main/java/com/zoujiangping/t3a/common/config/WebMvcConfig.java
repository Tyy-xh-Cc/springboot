package com.zoujiangping.t3a.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addFormatterForFieldType(LocalDate.class,
                (LocalDate date, Locale locale) -> {
                    return DATE_FORMATTER.format(date);
                },
                (String text, Locale locale) -> {
                    return LocalDate.parse(text, DATE_FORMATTER);
                }
        );
        registry.addFormatterForFieldType(LocalDateTime.class,
                (LocalDateTime dateTime, Locale locale) -> {
                    return DATE_TIME_FORMATTER.format(dateTime);
                },
                (String text, Locale locale) -> {
                    return LocalDateTime.parse(text, DATE_TIME_FORMATTER);
                }
        );
    }
}
