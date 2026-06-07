package com.zoujiangping.t3a.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

/**
 * 业务状态枚举
 * <p>
 * 对应数据库字段 is_success：
 * <li>- 0 = 正常（成功）</li>
 * <li>- 1 = 错误（业务异常，如参数校验失败、权限不足）</li>
 * <li>- 2 = 异常（系统异常，如 NullPointerException、DB 连接失败）</li>
 * </p>
 */
@Getter
@AllArgsConstructor
public enum BizStatus {

    SUCCESS(0, "正常"),
    ERROR(1, "错误"),
    EXCEPTION(2, "异常");

    private final Integer code;
    private final String description;

    public static BizStatus fromCode(Integer code) {
        for (BizStatus status : values()) {
            if (Objects.equals(status.code, code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("无效的状态码: " + code);
    }
}
