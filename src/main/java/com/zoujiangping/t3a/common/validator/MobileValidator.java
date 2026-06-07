package com.zoujiangping.t3a.common.validator;

import com.zoujiangping.t3a.common.annotation.Mobile;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class MobileValidator implements ConstraintValidator<Mobile, String> {

    // 定义手机号正则：1开头，第二位3-9，后面跟9位数字
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // 如果值为空，这里返回true，配合 @NotBlank 使用
        // 如果这里想强制必填，可以改为 return value != null && PHONE_PATTERN.matcher(value).matches();
        if (value == null || value.isEmpty()) {
            return true;
        }
        return PHONE_PATTERN.matcher(value).matches();
    }
}
