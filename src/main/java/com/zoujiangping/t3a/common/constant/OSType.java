package com.zoujiangping.t3a.common.constant;

import lombok.Getter;
import org.springframework.util.StringUtils;

@Getter
public enum OSType {
    OTHER(0, "Other"),
    WINDOWS(1, "Windows"),
    MACOS(2, "macOS"),
    LINUX(3, "Linux"),
    IOS(4, "iOS"),
    ANDROID(5, "Android");

    private final Integer code;
    private final String name;

    OSType(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static Integer toCode(String osName) {
        if (!StringUtils.hasText(osName)) {
            return OTHER.code;
        }
        String lowerOs = osName.toLowerCase();
        if (lowerOs.contains("windows")) {
            return WINDOWS.code;
        } else if (lowerOs.contains("macos") || lowerOs.contains("mac os")) {
            return MACOS.code;
        } else if (lowerOs.contains("linux")) {
            return LINUX.code;
        } else if (lowerOs.contains("ios")) {
            return IOS.code;
        } else if (lowerOs.contains("android")) {
            return ANDROID.code;
        }
        return OTHER.code;
    }
}
