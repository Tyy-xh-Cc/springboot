package com.zoujiangping.t3a.common.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Web 请求解析工具类
 * <p>提供 HTTP 请求相关的解析功能，包括 IP 获取、User-Agent 解析、请求参数提取等</p>
 */
@Slf4j
public class WebUtil {

    // ==================== IP 解析 ====================

    /**
     * 获取客户端真实 IP 地址
     * <p>支持多级反向代理，按优先级从 X-Forwarded-For、X-Real-IP 等获取</p>
     */
    public static String getClientIp(HttpServletRequest request) {
        String[] headerNames = {
                "X-Forwarded-For",
                "X-Real-IP",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP",
                "HTTP_CLIENT_IP",
                "HTTP_X_FORWARDED_FOR"
        };

        String ip = null;
        for (String header : headerNames) {
            ip = request.getHeader(header);
            if (isValidIp(ip)) {
                break;
            }
        }

        if (!isValidIp(ip)) {
            ip = request.getRemoteAddr();
        }

        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }

        if ("0:0:0:0:0:0:0:1".equals(ip)) {
            ip = "127.0.0.1";
        }

        return ip;
    }

    private static boolean isValidIp(String ip) {
        return ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip.trim());
    }

    // ==================== User-Agent 解析 ====================
    /**
     * User-Agent 解析结果
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserAgentInfo {
        private String browser;
        private String browserVersion;
        private String os;
        private String osVersion;
        private String deviceType;
    }

    private static final Pattern BROWSER_PATTERN = Pattern.compile(
            "(Chrome|Firefox|Safari|Edge|Opera|MSIE|Trident|UCBrowser|QQBrowser|MicroMessenger|Weibo|DingTalk)" +
                    "[/\\s]?([\\d.]+)?", Pattern.CASE_INSENSITIVE
    );

    private static final Pattern OS_PATTERN = Pattern.compile(
            "(Windows|Mac OS|MacOS|Linux|Android|iOS|iPhone|iPad|Windows Phone)",
            Pattern.CASE_INSENSITIVE
    );

    /**
     * 解析 User-Agent
     */
    public static UserAgentInfo parseUserAgent(String userAgent) {
        if (userAgent == null || userAgent.isEmpty()) {
            return UserAgentInfo.builder().browser("未知").os("未知").deviceType("未知").build();
        }

        UserAgentInfo.UserAgentInfoBuilder builder = UserAgentInfo.builder();

        Matcher browserMatcher = BROWSER_PATTERN.matcher(userAgent);
        if (browserMatcher.find()) {
            String browser = normalizeBrowser(browserMatcher.group(1));
            builder.browser(browser);
            builder.browserVersion(browserMatcher.group(2) != null ? browserMatcher.group(2) : "");
        } else {
            builder.browser("未知");
            builder.browserVersion("");
        }

        Matcher osMatcher = OS_PATTERN.matcher(userAgent);
        if (osMatcher.find()) {
            String os = normalizeOS(osMatcher.group(1));
            builder.os(os);
            builder.osVersion(extractOSVersion(userAgent, os));
        } else {
            builder.os("未知");
            builder.osVersion("");
        }

        builder.deviceType(detectDevice(userAgent));
        return builder.build();
    }

    private static String normalizeBrowser(String browser) {
        if (browser == null) return "未知";
        switch (browser.toLowerCase()) {
            case "msie":
            case "trident":
                return "IE";
            case "micromessenger":
                return "微信浏览器";
            case "ucbrowser":
                return "UC浏览器";
            case "qqbrowser":
                return "QQ浏览器";
            case "dingtalk":
                return "钉钉";
            default:
                return browser;
        }
    }

    private static String normalizeOS(String os) {
        if (os == null) return "未知";
        switch (os.toLowerCase()) {
            case "mac os":
            case "macos":
                return "macOS";
            case "iphone":
            case "ipad":
                return "iOS";
            default:
                return os;
        }
    }

    private static String extractOSVersion(String userAgent, String os) {
        if (os == null || userAgent == null) return "";

        if (os.toLowerCase().contains("windows")) {
            Pattern winPattern = Pattern.compile("Windows (NT|Phone) ([\\d.]+)");
            Matcher m = winPattern.matcher(userAgent);
            if (m.find()) return m.group(2);
        }

        if (os.toLowerCase().contains("mac")) {
            Pattern macPattern = Pattern.compile("Mac OS X ([\\d._]+)");
            Matcher m = macPattern.matcher(userAgent);
            if (m.find()) return m.group(1).replace("_", ".");
        }

        if (os.toLowerCase().contains("android")) {
            Pattern androidPattern = Pattern.compile("Android ([\\d.]+)");
            Matcher m = androidPattern.matcher(userAgent);
            if (m.find()) return m.group(1);
        }

        if (os.toLowerCase().contains("iphone") || os.toLowerCase().contains("ipad")) {
            Pattern iosPattern = Pattern.compile("OS ([\\d._]+) like Mac OS X");
            Matcher m = iosPattern.matcher(userAgent);
            if (m.find()) return m.group(1).replace("_", ".");
        }

        return "";
    }

    private static String detectDevice(String userAgent) {
        if (userAgent == null) return "未知";
        String ua = userAgent.toLowerCase();
        if (ua.contains("mobile") || ua.contains("android") ||
            ua.contains("iphone") || ua.contains("ipad") || ua.contains("tablet")) {
            return ua.contains("ipad") ? "Tablet" : "Mobile";
        }
        return "PC";
    }

    // ==================== 请求信息获取 ====================
    /**
     * 请求信息封装
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RequestInfo {
        private String requestUrl;
        private String requestMethod;
        private String ip;
        private String location;
        private String browser;
        private String browserVersion;
        private String os;
        private String osVersion;
        private String deviceType;
        private String userAgent;
        private String referer;
    }

    /**
     * 获取当前请求的完整信息
     */
    public static RequestInfo getRequestInfo(HttpServletRequest request) {
        if (request == null) {
            log.warn("无法获取请求信息：request 为空");
            return RequestInfo.builder().build();
        }

        String userAgent = request.getHeader("User-Agent");
        UserAgentInfo uaInfo = parseUserAgent(userAgent);

        return RequestInfo.builder()
                .requestUrl(request.getRequestURI())
                .requestMethod(request.getMethod())
                .ip(getClientIp(request))
                .location(resolveLocation(getClientIp(request)))
                .browser(uaInfo.getBrowser())
                .browserVersion(uaInfo.getBrowserVersion())
                .os(uaInfo.getOs())
                .osVersion(uaInfo.getOsVersion())
                .deviceType(uaInfo.getDeviceType())
                .userAgent(userAgent)
                .referer(request.getHeader("Referer"))
                .build();
    }

    /**
     * 获取当前请求（从 RequestContextHolder）
     */
    public static HttpServletRequest getCurrentRequest() {
        try {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            return attributes != null ? attributes.getRequest() : null;
        } catch (Exception e) {
            log.debug("获取当前请求失败", e);
            return null;
        }
    }

    /**
     * 获取当前响应对象（从 RequestContextHolder）
     */
    public static HttpServletResponse getCurrentResponse() {
        try {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            return attributes != null ? attributes.getResponse() : null;
        } catch (Exception e) {
            log.debug("获取当前响应失败", e);
            return null;
        }
    }

    /**
     * 获取当前响应的 HTTP 状态码
     * <p>必须在请求处理完成后调用（如切面的 proceed() 之后）</p>
     */
    public static int getResponseStatus() {
        try {
            HttpServletResponse response = getCurrentResponse();
            return response != null ? response.getStatus() : 200;
        } catch (Exception e) {
            log.debug("获取响应状态码失败", e);
            return 200;
        }
    }

    /**
     * 获取当前请求的信息（自动从上下文获取）
     */
    public static RequestInfo getCurrentRequestInfo() {
        return getRequestInfo(getCurrentRequest());
    }

    /**
     * 根据 IP 解析地理位置
     */
    public static String resolveLocation(String ip) {
        if (ip == null) return "未知";
        if (ip.startsWith("127.") || ip.startsWith("192.168.") ||
            ip.startsWith("10.") || ip.startsWith("172.16.")) {
            return "内网";
        }
        return "未知";
    }

    // ==================== 请求参数提取 ====================

    /**
     * 获取请求参数（GET 和 POST）
     */
    public static Map<String, String> getRequestParams(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        request.getParameterMap().forEach((key, values) -> {
            if (values != null && values.length > 0) {
                params.put(key, values[0]);
            }
        });
        return params;
    }

    /**
     * 获取请求参数的字符串表示
     */
    public static String getRequestParamsString(HttpServletRequest request) {
        Map<String, String> params = getRequestParams(request);
        return params.isEmpty() ? "" : com.alibaba.fastjson2.JSON.toJSONString(params);
    }

    // ==================== 请求头操作 ====================

    /**
     * 获取指定请求头
     */
    public static String getHeader(HttpServletRequest request, String headerName) {
        return request != null ? request.getHeader(headerName) : null;
    }

    /**
     * 获取 Content-Type
     */
    public static String getContentType(HttpServletRequest request) {
        return getHeader(request, "Content-Type");
    }

    /**
     * 判断是否为 AJAX 请求
     */
    public static boolean isAjaxRequest(HttpServletRequest request) {
        String xRequestedWith = getHeader(request, "X-Requested-With");
        return "XMLHttpRequest".equals(xRequestedWith);
    }

    /**
     * 判断是否为 JSON 请求
     */
    public static boolean isJsonRequest(HttpServletRequest request) {
        String contentType = getContentType(request);
        return contentType != null && contentType.contains("application/json");
    }

    // ==================== 响应信息提取 ====================

    /**
     * 从方法返回值中提取 ApiResponse 的 code
     * <p>用于日志切面获取真实的业务响应码</p>
     *
     * @param result 方法返回值
     * @return 业务响应码，如 "SUCCESS"、"USER_NOT_FOUND"；非 ApiResponse 返回 null
     */
    public static String extractResponseCode(Object result) {
        if (result instanceof com.zoujiangping.t3a.common.rest.ApiResponse) {
            return ((com.zoujiangping.t3a.common.rest.ApiResponse<?>) result).getCode();
        }
        return null;
    }
}
