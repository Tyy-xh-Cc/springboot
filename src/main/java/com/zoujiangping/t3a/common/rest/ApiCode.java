package com.zoujiangping.t3a.common.rest;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 统一 API 响应业务状态码（枚举版）
 * - code 保持与原字符串常量一致
 * - HttpStatus 字段，直接关联 HTTP 协议状态码（用于 SecurityConfig）
 * - getFullMessage 方法，方便调试或组合消息
 */
@Getter
@RequiredArgsConstructor
public enum ApiCode {

    // 成功（200）
    SUCCESS("SUCCESS", "操作成功", HttpStatus.OK),
    USER_REGISTERED("USER_REGISTERED", "用户注册成功", HttpStatus.OK),

    // 客户端错误（400/409）
    ERROR("ERROR", "请求失败", HttpStatus.BAD_REQUEST),
    USER_EMAIL_EXISTS("USER_EMAIL_EXISTS", "邮箱已被注册", HttpStatus.CONFLICT),
    USER_USERNAME_EXISTS("USER_USERNAME_EXISTS", "用户名已存在", HttpStatus.CONFLICT),
    USER_USERNAME_NOT_EXIST("USER_NOT_EXIST","用户名不存在", HttpStatus.NOT_FOUND),

    // === 认证与授权（401/403） ===
    UNAUTHORIZED("UNAUTHORIZED", "未认证，请先登录", HttpStatus.UNAUTHORIZED),
    LOGIN_FAILED("LOGIN_FAILED", "用户名或密码错误", HttpStatus.UNAUTHORIZED),
    // 用于登录失败：统一提示，防止攻击者通过错误信息枚举用户名
    CREDENTIALS_INVALID("CREDENTIALS_INVALID", "登录凭证无效，请重新登录", HttpStatus.UNAUTHORIZED),
    FORBIDDEN("FORBIDDEN", "无权访问，账号已被禁用或不存在", HttpStatus.FORBIDDEN),
    TOKEN_EXPIRED("TOKEN_EXPIRED", "Token 已过期", HttpStatus.UNAUTHORIZED),
    TOKEN_INVALID("TOKEN_INVALID", "Token 无效", HttpStatus.UNAUTHORIZED),
    TOKEN_KICK_OUT("TOKEN_KICK_OUT", "账号已被踢下线", HttpStatus.UNAUTHORIZED),
    TOKEN_BE_REPLACE("TOKEN_BE_REPLACE", "账号已在别处登录", HttpStatus.UNAUTHORIZED),
    USER_ACCOUNT_LOCKED("USER_ACCOUNT_LOCKED","账号锁定中，请 %d 分钟后再试",HttpStatus.UNAUTHORIZED),
    EXPIRED_UNAUTHORIZED("EXPIRED_UNAUTHORIZED", "登录已过期，请重新登录",HttpStatus.UNAUTHORIZED),
    NO_PERMS_ACCESS("NO_PERMS_ACCESS","权限不足，访问拒绝",HttpStatus.UNAUTHORIZED),
    USER_NOT_FOUND_OR_DISABLED("USER_NOT_FOUND_OR_DISABLED", "用户不存在或已被禁用",HttpStatus.UNAUTHORIZED),
    CAPTCHA_AUTH_FAILED("CAPTCHA_AUTH_FAILED", "验证码认证失败",HttpStatus.UNAUTHORIZED),

    // 校验错误（400）
    CONSTRAINT_VIOLATION("CONSTRAINT_VIOLATION", "数据约束冲突", HttpStatus.BAD_REQUEST),
    VALIDATION_FAILED("VALIDATION_FAILED", "参数校验失败", HttpStatus.BAD_REQUEST),
    USERNAME_BLANK("USERNAME_BLANK", "用户名不能为空", HttpStatus.BAD_REQUEST),
    EMAIL_BLANK("EMAIL_BLANK", "邮箱不能为空", HttpStatus.BAD_REQUEST),
    PASSWORD_BLANK("PASSWORD_BLANK", "密码不能为空", HttpStatus.BAD_REQUEST),
    INVALID_JSON("INVALID_JSON", "无效的 JSON", HttpStatus.BAD_REQUEST),
    PARAM_SERIAL_ERROR("PARAM_SERIAL_ERROR", "参数序列化失败", HttpStatus.BAD_REQUEST),
    REQUEST_METHOD_NOT_ALLOWED("REQUEST_METHOD_NOT_ALLOWED", "不允许的请求方法", HttpStatus.METHOD_NOT_ALLOWED),

    IMPORT_FILE_BLANK("IMPORT_FILE_BLANK", "导入文件为空", HttpStatus.BAD_REQUEST),
    IMPORT_USERNAME_DUPLICATE("IMPORT_USERNAME_DUPLICATE", "第 {} 行用户名【{}】与前面行重复", HttpStatus.BAD_REQUEST),
    IMPORT_EMAIL_DUPLICATE("IMPORT_EMAIL_DUPLICATE", "第 {} 行邮箱【{}】与前面行重复", HttpStatus.BAD_REQUEST),
    IMPORT_USERNAME_EXISTS("IMPORT_USERNAME_EXISTS", "以下用户名已存在于数据库中：{}", HttpStatus.BAD_REQUEST),
    IMPORT_EMAIL_EXISTS("IMPORT_EMAIL_EXISTS", "以下邮箱已存在于数据库中：{}", HttpStatus.BAD_REQUEST),
    IMPORT_PART_FAILED("IMPORT_PART_FAILED","导入部分失败", HttpStatus.BAD_REQUEST),
    IMPORT_PART_SUCCESS("IMPORT_PART_SUCCESS","导入部分成功，总数：{}", HttpStatus.BAD_REQUEST),

    // 系统错误（5XX）
    INTERNAL_ERROR("INTERNAL_ERROR", "系统内部错误，请稍后再试", HttpStatus.INTERNAL_SERVER_ERROR),
    GENERATE_DOC_ERROR("GENERATE_DOC_ERROR", "生成文档失败", HttpStatus.INTERNAL_SERVER_ERROR),
    GENERATE_DB_DOC_ERROR("GENERATE_DB_DOC_ERROR", "生成数据库文档失败", HttpStatus.INTERNAL_SERVER_ERROR),
    DELETED_DB_DOC("DELETED_DB_DOC", "文档已删除", HttpStatus.INTERNAL_SERVER_ERROR),
    UNDELETED_DB_DOC("UNDELETED_DB_DOC", "文档未删除", HttpStatus.INTERNAL_SERVER_ERROR),
    CLOSE_DATA_SOURCE_ERROR("CLOSE_DATA_SOURCE_ERROR", "关闭数据源失败", HttpStatus.INTERNAL_SERVER_ERROR),
    // 用于 SecurityConfig 或 Filter 中无法写入响应流的情况（如客户端提前断开连接）
    IO_WRITE_ERROR("IO_WRITE_ERROR", "响应写入失败", HttpStatus.INTERNAL_SERVER_ERROR),


    // Redis操作错误
    REDIS_OPERATION_ERROR("REDIS_OPERATION_ERROR", "Redis服务操作失败，请稍后再试",HttpStatus.INTERNAL_SERVER_ERROR),

    REDIS_EXPIRE_ERROR("REDIS_EXPIRE_ERROR", "设置Redis过期时间失败",HttpStatus.INTERNAL_SERVER_ERROR),
    REDIS_GET_EXPIRE_ERROR("REDIS_GET_EXPIRE_ERROR", "获取Redis过期时间失败",HttpStatus.INTERNAL_SERVER_ERROR),
    REDIS_HAS_KEY_ERROR("REDIS_HAS_KEY_ERROR", "检查Redis Key是否存在失败",HttpStatus.INTERNAL_SERVER_ERROR),
    REDIS_DEL_KEY_ERROR("REDIS_DEL_KEY_ERROR", "删除Redis Key失败",HttpStatus.INTERNAL_SERVER_ERROR),
    REDIS_GET_CACHE_ERROR("REDIS_GET_CACHE_ERROR", "获取Redis缓存失败",HttpStatus.INTERNAL_SERVER_ERROR),
    REDIS_SET_CACHE_ERROR("REDIS_SET_CACHE_ERROR", "设置Redis缓存失败",HttpStatus.INTERNAL_SERVER_ERROR),
    REDIS_INCREMENT_ERROR("REDIS_INCREMENT_ERROR", "Redis递增操作失败",HttpStatus.INTERNAL_SERVER_ERROR),

    REDIS_HASH_GET_ERROR("REDIS_HASH_GET_ERROR", "获取Redis Hash值失败",HttpStatus.INTERNAL_SERVER_ERROR),
    REDIS_HASH_SET_ERROR("REDIS_HASH_SET_ERROR", "设置Redis Hash值失败",HttpStatus.INTERNAL_SERVER_ERROR),
    REDIS_HASH_VALUES_ERROR("REDIS_HASH_VALUES_ERROR", "获取Redis Hash所有值失败",HttpStatus.INTERNAL_SERVER_ERROR);

    /**
     * 业务状态码（前端识别的唯一标识）
     */
    private final String code;

    /**
     * 默认提示消息（用户可见）
     */
    private final String message;

    /**
     * HTTP 状态码（协议层状态，用于 SecurityConfig 和 ResponseEntity）
     */
    private final HttpStatus httpStatus;

    /**
     * 获取完整消息（用于日志记录）
     * 格式：[code] message
     */
    public String getFullMessage() {
        return String.format("[%s] %s", this.code, this.message);
    }

    /**
     * 获取格式化后的消息
     * @param args 参数列表，对应 %d, %s 等
     */
    public String formatMessage(Object... args) {
        return String.format(this.message, args);
    }
}
