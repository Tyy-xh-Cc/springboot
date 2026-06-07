package com.zoujiangping.t3a.common.constant;

import java.util.Arrays;
import java.util.List;

public class BizConstant {
    /**
     * 用户登录缓存key
     */
    public static final String CACHE_KEY_LOGIN = "login:user:%d";

    /**
     * Access Token 过期时间（秒）：30分钟（始终固定，不随 rememberMe 改变）
     * 1分钟用于测试，一般30分钟
     */
    public static final long ACCESS_TOKEN_TIMEOUT = 30 * 60;

    /**
     * Refresh Token 过期时间（秒）：7天（记住我时使用）
     */
    public static final long REFRESH_TOKEN_TIMEOUT = 604800L;

    /**
     * Refresh Token Redis Key 前缀（用于 Redis 存储）
     */
    public static final String REFRESH_TOKEN_REDIS_KEY_PREFIX = "refresh_token:";

    /**
     * Refresh Token 反向映射 Key 前缀（token -> userId）
     */
    public static final String REFRESH_TOKEN_REVERSE_KEY_PREFIX = "refresh_token_reverse:";

    // --- Caffeine 本地缓存配置常量 ---
    /**
     * Caffeine 缓存初始容量
     */
    public static final int CAFFEINE_INITIAL_CAPACITY = 100;

    /**
     * Caffeine 缓存最大条目数（防止内存溢出）
     */
    public static final long CAFFEINE_MAXIMUM_SIZE = 1000L;

    /**
     * Caffeine 本地缓存写入后过期时间（通常比 Redis 短）
     */
    public static final int CAFFEINE_EXPIRE_MINUTES = 10;

    /**
     * Sa-Token: Redis Key 前缀
     * 对应配置：sa-token.token-name
     */
    public static final String TOKEN_NAME = "Authorization";

    /**
     * Sa-Token: 账号类型
     */
    public static final String LOGIN_ACCOUNT_TYPE = "user";

    // 默认允许的最大文件大小 (例如 10MB)
    public static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
    // 允许的扩展名
    public static final String[] ALLOWED_EXTENSIONS = { ".xlsx", ".xls" };
    // 批量入库阈值
    public static final int BATCH_MAX_COUNT = 500;

    public static final String CAPTCHA_TYPE = "blockPuzzle";

    /** 系统默认放行路径，不包含Context-Path（不可修改） */
    public static final List<String> DEFAULT_SYSTEM_EXCLUDED = Arrays.asList(
            "/doc.html",
            "/v3/api-docs",
            "/v3/api-docs/**",
            "/swagger-ui",
            "/swagger-ui/**",
            "/webjars/",
            "/webjars/**",
            "/favicon.ico"
    );


    public static Integer MAX_STRING_LENGTH = 1000;

}
