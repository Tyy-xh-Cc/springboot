// 文件路径：com/zoujiangping/t3a/common/exception/SecurityException.java
package com.zoujiangping.t3a.common.exception;

import com.zoujiangping.t3a.common.rest.ApiCode;

/**
 * 安全模块专用异常
 * 用于在拦截器中抛出，交由 GlobalException 统一处理
 */
public class SecurityException extends RuntimeException {
    private final ApiCode apiCode;

    public SecurityException(ApiCode apiCode) {
        super(apiCode.getMessage());
        this.apiCode = apiCode;
    }

    public SecurityException(ApiCode apiCode, Throwable cause) {
        super(apiCode.getMessage(), cause);
        this.apiCode = apiCode;
    }

    public ApiCode getApiCode() {
        return apiCode;
    }
}
