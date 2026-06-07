package com.zoujiangping.t3a.common.util;

import cn.dev33.satoken.stp.StpUtil;
import com.zoujiangping.t3a.common.constant.BizConstant;
import com.zoujiangping.t3a.common.constant.BizStatus;
import com.zoujiangping.t3a.common.constant.BrowserType;
import com.zoujiangping.t3a.common.constant.OSType;
import com.zoujiangping.t3a.common.annotation.Log;
import com.zoujiangping.t3a.system.domain.po.SysOperLog;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.stream.Collectors;

@Slf4j
public class OperLogUtil {

    private OperLogUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * 记录方法执行日志（控制台）
     */
    public static void logMethodExecution(ProceedingJoinPoint joinPoint, long duration) {
        String method = joinPoint.getSignature().toShortString();
        log.debug("{} | Duration: {}ms", method, duration);
    }

    /**
     * 记录方法执行日志（控制台，带异常）
     */
    public static void logMethodExecutionError(ProceedingJoinPoint joinPoint, Exception e) {
        String method = joinPoint.getSignature().toShortString();
        log.error("{} | Error: {}", method, e.getMessage());
    }

    /**
     * 构建操作日志对象
     */
    public static SysOperLog buildOperLog(ProceedingJoinPoint joinPoint, Log log) {
        // 获取请求信息
        HttpServletRequest request = WebUtil.getCurrentRequest();
        String ip = "unknown";
        String location = "未知";
        String userAgent = "unknown";
        String requestUrl = "unknown";
        String requestMethod = "UNKNOWN";

        if (request != null) {
            ip = WebUtil.getClientIp(request);
            location = WebUtil.resolveLocation(ip);
            userAgent = request.getHeader("User-Agent");
            if (userAgent == null)
                userAgent = "unknown";
            requestUrl = request.getRequestURI();
            requestMethod = request.getMethod();
        }

        // 解析 User-Agent 获取浏览器和操作系统
        WebUtil.UserAgentInfo uaInfo = WebUtil.parseUserAgent(userAgent);

        // 获取用户信息
        Long userId = null;
        String userName = "anonymous";
        if (StpUtil.isLogin()) {
            userId = StpUtil.getLoginIdAsLong();
            userName = AuthUtil.getCurrentUsername();
        }

        // 获取方法信息
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String callMethod = signature.getDeclaringType().getName() + "." + signature.getName();

        // 参数脱敏
        String requestParams = Arrays.stream(joinPoint.getArgs())
                .map(arg -> {
                    Object masked = SensitiveUtil.mask(arg);
                    return masked != null ? masked.toString() : "null";
                })
                .collect(Collectors.joining(", "));

        return SysOperLog.builder()
                .moduleTitle(log.module())
                .bizType(log.bizType().getCode())
                .operDesc(log.oper())
                .userId(userId)
                .userName(userName)
                .requestUrl(requestUrl)
                .requestMethod(requestMethod)
                .requestIp(StringUtils.hasText(ip) ? ip : "unknown")
                .requestLocation(StringUtils.hasText(location) ? location : "未知")
                .userAgent(StringUtils.hasText(userAgent) ? userAgent : "unknown")
                .browser(BrowserType.toCode(uaInfo.getBrowser()))
                .os(OSType.toCode(uaInfo.getOs()))
                .callMethod(callMethod)
                .requestParams(requestParams)
                .permissionKeys(AuthUtil.getMethodPermissionKeys(signature.getMethod()))
                .traceId(DecryptUtil.generateTraceId())
                .createBy("SYSTEM")
                .build();
    }

    /**
     * 填充操作日志结果
     */
    public static void fillOperLogResult(SysOperLog operLog, boolean success, long duration, String errorMsg,
            String responseCode) {
        operLog.setIsSuccess(success ? BizStatus.SUCCESS.getCode() : BizStatus.ERROR.getCode());
        operLog.setDurationMs(duration > 0 ? duration : 1);
        // 取实际 HTTP 响应状态码
        operLog.setResponseStatus(WebUtil.getResponseStatus());
        // 优先使用实际的 ApiResponse.code，否则兜底
        operLog.setResponseCode(StringUtils.hasText(responseCode) ? responseCode : (success ? "SUCCESS" : "ERROR"));
        if (!success && StringUtils.hasText(errorMsg)) {
            if (errorMsg.length() > BizConstant.MAX_STRING_LENGTH) {
                operLog.setErrorMsg(errorMsg.substring(0, BizConstant.MAX_STRING_LENGTH));
            } else {
                operLog.setErrorMsg(errorMsg);
            }
        }
    }

}
