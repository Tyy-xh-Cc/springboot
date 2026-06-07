package com.zoujiangping.t3a.common.domain.dto.web;

import com.zoujiangping.t3a.common.util.WebUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Web 请求数据传输对象
 * <p>封装从 HTTP 请求中提取的用户信息和请求上下文信息</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebDTO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 客户端 IP 地址（支持 IPv4/IPv6，最大长度 45）
     */
    private String ip;

    /**
     * 地理位置（如 "内网"、"中国 北京"）
     */
    private String location;

    /**
     * 浏览器类型（通过 User-Agent 解析，如 Chrome、Firefox）
     */
    private String browser;

    /**
     * 浏览器版本
     */
    private String browserVersion;

    /**
     * 操作系统（通过 User-Agent 解析，如 Windows、macOS、Android）
     */
    private String os;

    /**
     * 操作系统版本
     */
    private String osVersion;

    /**
     * 设备类型（PC、Mobile、Tablet）
     */
    private String deviceType;

    /**
     * 请求 URL
     */
    private String requestUrl;

    /**
     * HTTP 请求方法（GET、POST、PUT、DELETE 等）
     */
    private String requestMethod;

    /**
     * 原始 User-Agent
     */
    private String userAgent;

    /**
     * 来源页面（Referer）
     */
    private String referer;

    /**
     * 从 WebUtil.RequestInfo 构建 WebDTO
     */
    public static WebDTO fromRequestInfo(WebUtil.RequestInfo requestInfo) {
        if (requestInfo == null) {
            return WebDTO.builder().build();
        }

        return WebDTO.builder()
                .ip(requestInfo.getIp())
                .location(requestInfo.getLocation())
                .browser(requestInfo.getBrowser())
                .browserVersion(requestInfo.getBrowserVersion())
                .os(requestInfo.getOs())
                .osVersion(requestInfo.getOsVersion())
                .deviceType(requestInfo.getDeviceType())
                .requestUrl(requestInfo.getRequestUrl())
                .requestMethod(requestInfo.getRequestMethod())
                .userAgent(requestInfo.getUserAgent())
                .referer(requestInfo.getReferer())
                .build();
    }

    /**
     * 从当前请求上下文构建 WebDTO
     */
    public static WebDTO fromCurrentRequest() {
        WebUtil.RequestInfo requestInfo = WebUtil.getCurrentRequestInfo();
        return fromRequestInfo(requestInfo);
    }
}
