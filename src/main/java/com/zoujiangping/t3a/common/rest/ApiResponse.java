package com.zoujiangping.t3a.common.rest;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一 API 响应格式
 * - 包含 code、msg、data、timestamp
 * 使用规范说明：
 * 所有 业务异常 必须通过 throw new BizException(ApiCode.XXX)
 * 禁止 在 Service/Controller 中调用 ApiResponse.error(code, "自定义消息")
 * 仅 全局异常处理器中的 校验类异常 可使用动态消息
 * 动态消息 不得包含敏感信息、用户输入原样、内部结构
 */
@Data
@NoArgsConstructor
public class ApiResponse<T> {
    // 业务状态码，如 "SUCCESS", "VALIDATION_ERROR"，❌ 不推荐：避免混用 Integer code
    private String code;
    // 用户友好消息
    private String msg;
    // 响应数据（成功时有值，失败时为 null）
    private T data;
    // 时间戳（毫秒）
    private Long timestamp;

    // 私有构造器：确保只能通过静态方法创建
    private ApiResponse(String code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    // 返回无数据的成功响应
    public static <T> ApiResponse<T> success() {
        return new ApiResponse<>(ApiCode.SUCCESS.getCode(), ApiCode.SUCCESS.getMessage(), null);
    }

    // 返回带数据的成功响应
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(ApiCode.SUCCESS.getCode(), ApiCode.SUCCESS.getMessage(), data);
    }

    // 错误响应（标准业务错误）
    // 返回预定义的业务错误（必须使用 ApiCode 枚举）
    public static <T> ApiResponse<T> error(ApiCode apiCode) {
        return new ApiResponse<>(apiCode.getCode(), apiCode.getMessage(), null);
    }

    // 返回带数据的成功响应
    public static <T> ApiResponse<T> error(T data) {
        return new ApiResponse<>(ApiCode.ERROR.getCode(), ApiCode.ERROR.getMessage(), data);
    }

    /**
     * 错误响应（带自定义消息）
     *
     * ⚠️ 仅允许在以下场景使用：
     *   1. 参数校验失败（字段级错误）
     *   2. 批量操作部分失败（列出失败的业务ID）
     *   3. 配额/限流/资源超限提示（含具体数值）
     *   4. 文件或结构化数据解析错误（指明行号/字段）
     *
     * ❌ 禁止用于：
     *   - 业务逻辑错误（如用户不存在、余额不足、权限不足）
     *   - 拼接用户输入值
     *   - 透传第三方错误
     *   - 系统内部异常
     *
     *** 动态消息必须：
     *   - 不包含敏感信息
     *   - 长度 ≤ 200 字符
     *   - 使用业务标识而非系统内部ID
     */
    public static <T> ApiResponse<T> error(ApiCode apiCode, String message) {
        if (message == null || message.isEmpty()) {
            return error(apiCode);
        }
        if (message.length() > 200) {
            message = message.substring(0, 200) + "...";
        }
        return new ApiResponse<>(apiCode.getCode(), message, null);
    }
}
