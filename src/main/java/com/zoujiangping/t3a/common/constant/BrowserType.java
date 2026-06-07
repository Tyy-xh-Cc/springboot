package com.zoujiangping.t3a.common.constant;

import lombok.Getter;
import org.springframework.util.StringUtils;

@Getter
public enum BrowserType {
    OTHER(0, "Other"),
    CHROME(1, "Chrome"),
    EDGE(2, "Edge"),
    SAFARI(3, "Safari"),
    FIREFOX(4, "Firefox"),
    IE(5, "IE");

    private final Integer code;
    private final String name;

    BrowserType(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static Integer toCode(String browserName) {
        if (!StringUtils.hasText(browserName)) {
            return OTHER.code;
        }
        String lowerBrowser = browserName.toLowerCase();
        if (lowerBrowser.contains("chrome")) {
            return CHROME.code;
        } else if (lowerBrowser.contains("edge")) {
            return EDGE.code;
        } else if (lowerBrowser.contains("safari")) {
            return SAFARI.code;
        } else if (lowerBrowser.contains("firefox")) {
            return FIREFOX.code;
        } else if (lowerBrowser.contains("ie") || lowerBrowser.contains("trident")) {
            return IE.code;
        }
        return OTHER.code;
    }
}
