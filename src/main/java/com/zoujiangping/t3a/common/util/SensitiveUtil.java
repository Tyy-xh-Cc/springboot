package com.zoujiangping.t3a.common.util;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 敏感信息脱敏工具类
 * <p>提供各种敏感信息的脱敏处理，支持多种脱敏策略配置</p>
 */
public class SensitiveUtil {

    // ==================== 预定义脱敏策略 ====================

    /**
     * 脱敏策略枚举
     */
    public enum MaskType {
        PASSWORD,        // 密码：全部替换
        MOBILE,          // 手机号：保留前3后4
        EMAIL,           // 邮箱：保留首字符和域名
        ID_CARD,         // 身份证：保留前4后4
        BANK_CARD,       // 银行卡：保留前6后4
        PHONE,           // 固定电话：保留前3后4
        ADDRESS,         // 地址：保留前6后4
        NAME,            // 姓名：保留姓，名脱敏
        DEFAULT          // 默认：保留前2后2
    }

    /**
     * 脱敏策略接口
     */
    @FunctionalInterface
    public interface MaskStrategy {
        String mask(String value);
    }

    /**
     * 策略映射
     */
    private static final Map<MaskType, MaskStrategy> STRATEGIES = new HashMap<>();

    static {
        // 密码：全部替换
        STRATEGIES.put(MaskType.PASSWORD, value -> "***");

        // 手机号：保留前3后4
        STRATEGIES.put(MaskType.MOBILE, value -> {
            if (value == null || value.length() < 7) return "***";
            return value.substring(0, 3) + "****" + value.substring(value.length() - 4);
        });

        // 邮箱：保留首字符和域名
        STRATEGIES.put(MaskType.EMAIL, value -> {
            if (value == null || !value.contains("@")) return "***";
            int atIndex = value.indexOf("@");
            String prefix = value.substring(0, atIndex);
            String domain = value.substring(atIndex);
            if (prefix.length() <= 1) return "*" + domain;
            return prefix.charAt(0) + "***" + domain;
        });

        // 身份证：保留前4后4
        STRATEGIES.put(MaskType.ID_CARD, value -> {
            if (value == null || value.length() < 8) return "***";
            int length = value.length();
            return value.substring(0, 4) + "*".repeat(length - 8) + value.substring(length - 4);
        });

        // 银行卡：保留前6后4
        STRATEGIES.put(MaskType.BANK_CARD, value -> {
            if (value == null || value.length() < 10) return "***";
            int length = value.length();
            return value.substring(0, 6) + "*".repeat(length - 10) + value.substring(length - 4);
        });

        // 固定电话：保留前3后4
        STRATEGIES.put(MaskType.PHONE, value -> {
            if (value == null || value.length() < 7) return "***";
            int length = value.length();
            return value.substring(0, 3) + "*".repeat(length - 7) + value.substring(length - 4);
        });

        // 地址：保留前6后4
        STRATEGIES.put(MaskType.ADDRESS, value -> {
            if (value == null || value.length() <= 10) return "***";
            return value.substring(0, 6) + "****" + value.substring(value.length() - 4);
        });

        // 姓名：保留姓，名脱敏
        STRATEGIES.put(MaskType.NAME, value -> {
            if (value == null || value.length() <= 1) return "***";
            if (value.length() == 2) return value.charAt(0) + "*";
            return value.charAt(0) + "*".repeat(value.length() - 1);
        });

        // 默认：保留前2后2
        STRATEGIES.put(MaskType.DEFAULT, value -> {
            if (value == null || value.length() <= 4) return "***";
            return value.substring(0, 2) + "***" + value.substring(value.length() - 2);
        });
    }

    // ==================== 通用脱敏方法 ====================

    /**
     * 使用指定策略脱敏
     */
    public static String mask(String value, MaskType type) {
        MaskStrategy strategy = STRATEGIES.get(type);
        if (strategy == null) {
            strategy = STRATEGIES.get(MaskType.DEFAULT);
        }
        return strategy.mask(value);
    }

    /**
     * 使用默认策略脱敏
     */
    public static String mask(String value) {
        return mask(value, MaskType.DEFAULT);
    }

    /**
     * 脱敏对象（通用入口）
     * <p>根据对象类型自动选择合适的脱敏策略</p>
     */
    public static Object mask(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof String) {
            return mask((String) obj);
        }
        return maskObject(obj);
    }


    // ==================== 便捷方法 ====================

    /**
     * 脱敏手机号
     */
    public static String maskMobile(String value) {
        return mask(value, MaskType.MOBILE);
    }

    /**
     * 脱敏邮箱
     */
    public static String maskEmail(String value) {
        return mask(value, MaskType.EMAIL);
    }

    /**
     * 脱敏身份证
     */
    public static String maskIdCard(String value) {
        return mask(value, MaskType.ID_CARD);
    }

    /**
     * 脱敏银行卡
     */
    public static String maskBankCard(String value) {
        return mask(value, MaskType.BANK_CARD);
    }

    /**
     * 脱敏姓名
     */
    public static String maskName(String value) {
        return mask(value, MaskType.NAME);
    }

    /**
     * 脱敏密码（全部替换）
     */
    public static String maskPassword(String value) {
        return mask(value, MaskType.PASSWORD);
    }

    // ==================== 字段级脱敏 ====================

    /**
     * 敏感字段定义
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SensitiveField {
        private String name;           // 字段名
        private MaskType maskType;     // 脱敏类型
        private boolean caseSensitive; // 是否大小写敏感
    }

    /**
     * 默认敏感字段列表
     */
    private static final SensitiveField[] DEFAULT_SENSITIVE_FIELDS = {
            SensitiveField.builder().name("password").maskType(MaskType.PASSWORD).caseSensitive(false).build(),
            SensitiveField.builder().name("passwd").maskType(MaskType.PASSWORD).caseSensitive(false).build(),
            SensitiveField.builder().name("pwd").maskType(MaskType.PASSWORD).caseSensitive(false).build(),
            SensitiveField.builder().name("mobile").maskType(MaskType.MOBILE).caseSensitive(false).build(),
            SensitiveField.builder().name("phone").maskType(MaskType.MOBILE).caseSensitive(false).build(),
            SensitiveField.builder().name("tel").maskType(MaskType.PHONE).caseSensitive(false).build(),
            SensitiveField.builder().name("email").maskType(MaskType.EMAIL).caseSensitive(false).build(),
            SensitiveField.builder().name("mail").maskType(MaskType.EMAIL).caseSensitive(false).build(),
            SensitiveField.builder().name("idCard").maskType(MaskType.ID_CARD).caseSensitive(false).build(),
            SensitiveField.builder().name("id_card").maskType(MaskType.ID_CARD).caseSensitive(false).build(),
            SensitiveField.builder().name("identityCard").maskType(MaskType.ID_CARD).caseSensitive(false).build(),
            SensitiveField.builder().name("bankCard").maskType(MaskType.BANK_CARD).caseSensitive(false).build(),
            SensitiveField.builder().name("bank_card").maskType(MaskType.BANK_CARD).caseSensitive(false).build(),
            SensitiveField.builder().name("creditCard").maskType(MaskType.BANK_CARD).caseSensitive(false).build(),
            SensitiveField.builder().name("token").maskType(MaskType.PASSWORD).caseSensitive(false).build(),
            SensitiveField.builder().name("accessToken").maskType(MaskType.PASSWORD).caseSensitive(false).build(),
            SensitiveField.builder().name("refreshToken").maskType(MaskType.PASSWORD).caseSensitive(false).build(),
            SensitiveField.builder().name("secret").maskType(MaskType.PASSWORD).caseSensitive(false).build(),
            SensitiveField.builder().name("secretKey").maskType(MaskType.PASSWORD).caseSensitive(false).build(),
            SensitiveField.builder().name("apiKey").maskType(MaskType.PASSWORD).caseSensitive(false).build(),
            SensitiveField.builder().name("appKey").maskType(MaskType.PASSWORD).caseSensitive(false).build(),
            SensitiveField.builder().name("username").maskType(MaskType.NAME).caseSensitive(false).build(),
            SensitiveField.builder().name("realName").maskType(MaskType.NAME).caseSensitive(false).build()
    };

    // ==================== 字符串脱敏（自动识别敏感字段） ====================

    /**
     * 脱敏字符串中的所有敏感信息
     * <p>自动识别 JSON 格式中的敏感字段并脱敏</p>
     */
    public static String maskAll(String content) {
        return maskAll(content, DEFAULT_SENSITIVE_FIELDS);
    }

    /**
     * 使用指定字段列表脱敏字符串
     */
    public static String maskAll(String content, SensitiveField[] fields) {
        if (content == null) return null;

        String result = content;

        // 对每个敏感字段进行脱敏
        for (SensitiveField field : fields) {
            String fieldName = field.getName();
            String regex = field.isCaseSensitive()
                    ? "(\"" + fieldName + "\"\\s*:\\s*\")([^\"]*)(\")"
                    : "(?i)(\"" + fieldName + "\"\\s*:\\s*\")([^\"]*)(\")";

            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(result);

            StringBuffer sb = new StringBuffer();
            while (matcher.find()) {
                String maskedValue = mask(matcher.group(2), field.getMaskType());
                matcher.appendReplacement(sb, "$1" + maskedValue + "$3");
            }
            matcher.appendTail(sb);
            result = sb.toString();

            // 处理单引号格式
            regex = field.isCaseSensitive()
                    ? "('" + fieldName + "'\\s*:\\s*')([^']*)(')"
                    : "(?i)('" + fieldName + "'\\s*:\\s*')([^']*)(')";

            pattern = Pattern.compile(regex);
            matcher = pattern.matcher(result);

            sb = new StringBuffer();
            while (matcher.find()) {
                String maskedValue = mask(matcher.group(2), field.getMaskType());
                matcher.appendReplacement(sb, "$1" + maskedValue + "$3");
            }
            matcher.appendTail(sb);
            result = sb.toString();
        }

        // 额外的正则脱敏规则（不依赖字段名）

        // 手机号脱敏：1开头的11位数字
        result = result.replaceAll("(1[3-9]\\d)\\d{4}(\\d{4})", "$1****$2");

        // 邮箱脱敏：xxx@xxx.com
        result = result.replaceAll("([a-zA-Z0-9])[a-zA-Z0-9._%+-]*@", "$1***@");

        // 身份证脱敏：18位或15位数字
        result = result.replaceAll("(\\d{4})\\d{10}(\\d{4})", "$1**********$2");
        result = result.replaceAll("(\\d{6})\\d{9}(\\d)", "$1*********$2");

        return result;
    }

    // ==================== 对象脱敏 ====================

    /**
     * 脱敏对象（转换为 JSON 后脱敏）
     */
    public static String maskObject(Object obj) {
        if (obj == null) return null;
        String json = com.alibaba.fastjson2.JSON.toJSONString(obj);
        return maskAll(json);
    }

    /**
     * 脱敏对象（使用自定义字段列表）
     */
    public static String maskObject(Object obj, SensitiveField[] fields) {
        if (obj == null) return null;
        String json = com.alibaba.fastjson2.JSON.toJSONString(obj);
        return maskAll(json, fields);
    }

    // ==================== Map 脱敏 ====================

    /**
     * 脱敏 Map 中的敏感字段
     */
    public static Map<String, Object> maskMap(Map<String, Object> map) {
        return maskMap(map, DEFAULT_SENSITIVE_FIELDS);
    }

    /**
     * 脱敏 Map 中的敏感字段（使用自定义字段列表）
     */
    public static Map<String, Object> maskMap(Map<String, Object> map, SensitiveField[] fields) {
        if (map == null) return null;

        Map<String, Object> result = new HashMap<>(map);

        for (SensitiveField field : fields) {
            String fieldName = field.getName();

            // 检查精确匹配
            if (result.containsKey(fieldName)) {
                Object value = result.get(fieldName);
                result.put(fieldName, mask(value != null ? value.toString() : null, field.getMaskType()));
            }

            // 检查大小写不敏感匹配
            if (!field.isCaseSensitive()) {
                for (String key : map.keySet()) {
                    if (key.equalsIgnoreCase(fieldName) && !key.equals(fieldName)) {
                        Object value = result.get(key);
                        result.put(key, mask(value != null ? value.toString() : null, field.getMaskType()));
                    }
                }
            }
        }

        return result;
    }

    // ==================== 自定义脱敏规则 ====================

    /**
     * 按位置脱敏
     *
     * @param value     原始值
     * @param keepStart 保留开头字符数
     * @param keepEnd   保留结尾字符数
     * @return 脱敏后的值
     */
    public static String maskByPosition(String value, int keepStart, int keepEnd) {
        if (value == null) return null;

        int length = value.length();
        if (length <= keepStart + keepEnd) {
            return "***";
        }

        return value.substring(0, keepStart)
                + "*".repeat(length - keepStart - keepEnd)
                + value.substring(length - keepEnd);
    }

    /**
     * 按百分比脱敏（保留前百分比和后百分比）
     *
     * @param value        原始值
     * @param keepPercent  保留百分比（0.0-0.5）
     * @return 脱敏后的值
     */
    public static String maskByPercent(String value, double keepPercent) {
        if (value == null) return null;

        int length = value.length();
        int keepCount = (int) (length * keepPercent);

        if (keepCount * 2 >= length) {
            return "***";
        }

        return value.substring(0, keepCount)
                + "*".repeat(length - keepCount * 2)
                + value.substring(length - keepCount);
    }
}
