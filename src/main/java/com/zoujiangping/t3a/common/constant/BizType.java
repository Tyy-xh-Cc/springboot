package com.zoujiangping.t3a.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

@Getter
@AllArgsConstructor
public enum BizType {
    OTHER(0, "其它"),
    INSERT(1, "新增"),
    UPDATE(2, "修改"),
    DELETE(3, "删除"),
    QUERY(4, "查询"),
    EXPORT(5, "导出"),
    IMPORT(6, "导入"),
    GRANT(7, "授权"),
    FORCE(8, "强退"),
    CLEAN(9, "清空"),
    LOGIN(10,"登录"),
    LOGOUT(11,"登出"),
    REGISTER(11,"注册"),
    ;

    private final Integer code;
    private final String description;

    public static BizType fromCode(Integer code) {
        for (BizType type : values()) {
            if (Objects.equals(type.code, code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("无效的类型: " + code);
    }
}
