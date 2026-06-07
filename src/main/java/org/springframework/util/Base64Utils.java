package org.springframework.util;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Spring Boot 3 兼容垫片：
 * 替补被 Spring Boot 3 删除的 org.springframework.util.Base64Utils
 * 仅供 aj-captcha 1.3.2 初始化时反射调用，不要在其他业务代码中使用！
 */
public abstract class Base64Utils {

    private static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;

    public static byte[] decodeFromString(String base64Str) {
        if (base64Str == null) return null;
        return Base64.getDecoder().decode(base64Str);
    }

    public static String encodeToString(byte[] src) {
        if (src == null) return null;
        return Base64.getEncoder().encodeToString(src);
    }

    public static byte[] decode(byte[] encodedBytes) {
        if (encodedBytes == null) return null;
        return Base64.getDecoder().decode(encodedBytes);
    }

    public static byte[] encode(byte[] src) {
        if (src == null) return null;
        return Base64.getEncoder().encode(src);
    }

    public static String encodeToString(String raw) {
        if (raw == null) return null;
        return Base64.getEncoder().encodeToString(raw.getBytes(DEFAULT_CHARSET));
    }
}
