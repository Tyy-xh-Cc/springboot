package com.zoujiangping.t3a.common.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;

public class JsonUtil {
    // 全局唯一的 ObjectMapper 实例，保证线程安全且避免重复初始化开销
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * 将 JSON 字符串转换为 Map
     */
    public static Map<String, String> toMap(String json) {
        try {
            // 使用 TypeReference 明确指定泛型类型，防止类型转换异常
            return OBJECT_MAPPER.readValue(json, new TypeReference<Map<String, String>>() {});
        } catch (Exception e) {
            throw new RuntimeException("JSON 解析失败", e);
        }
    }
}
