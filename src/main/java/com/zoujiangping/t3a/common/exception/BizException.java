package com.zoujiangping.t3a.common.exception;

import com.zoujiangping.t3a.common.rest.ApiCode;

/**
 * 业务异常（标准化）
 * - 仅通过 {@link ApiCode} 枚举定义错误码与消息
 * - 禁止自定义消息字符串或动态 code
 * - 即使包装底层异常（cause），对外仍返回标准消息
 * 使用：throw new BizException(ApiCode.USER_NOT_FOUND);
 * throw new BizException(ApiCode.DATABASE_ERROR, dbException);
 */
public class BizException extends RuntimeException {
    private final ApiCode apiCode;
    /**
     * 支持传入 ApiCode 和格式化后的最终消息
     * @param apiCode 错误码
     * @param finalMessage 格式化后的最终提示消息
     */
    public BizException(ApiCode apiCode, String finalMessage) {
        super(finalMessage); // 将最终拼接好的消息传给父类 RuntimeException
        this.apiCode = apiCode; // 依然保留 apiCode，方便全局异常处理器提取 code
    }

    /**
     * 构造业务异常（使用 ApiCode 预定义消息）
     * @param apiCode 错误码（必须非 null）
     */
    public BizException(ApiCode apiCode) {
        super(apiCode.getMessage()); // 👈 传给了父类， 使用：ex.getMessage() == ex.getApiCode().getMessage()
        this.apiCode = apiCode;
    }

    /**
     *  构造业务异常（带底层原因cause，用于包装其它异常，但仍使用标准消息）
     *  ⚠️ 注意：对外暴露的消息仍来自 {@code apiCode.getMessage()}
     *     底层异常（cause）仅用于服务端日志，不会返回给前端
     *     即使有 cause，msg 仍来自 ApiCode，不暴露底层细节
     * @param apiCode 错误码（必须非 null）
     * @param cause   底层异常（可为 null）
     * @throws IllegalArgumentException 若 apiCode 为 null
     */
    public BizException(ApiCode apiCode, Throwable cause) {
        // 使用标准消息
        super(validateApiCode(apiCode).getMessage(), cause);
        this.apiCode = apiCode;
    }

    public ApiCode getApiCode() {
        return apiCode;
    }

    // 辅助方法：校验并返回 apiCode
    private static ApiCode validateApiCode(ApiCode apiCode) {
        if (apiCode == null) {
            throw new IllegalArgumentException("ApiCode must not be null");
        }
        return apiCode;
    }
}
