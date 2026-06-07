package com.zoujiangping.t3a.auth.aspect;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson2.JSON;
import com.zoujiangping.t3a.auth.annotation.Audit;
import com.zoujiangping.t3a.auth.annotation.Perm;
import com.zoujiangping.t3a.auth.annotation.Role;
import com.zoujiangping.t3a.auth.domain.SysAuditLog;
import com.zoujiangping.t3a.auth.service.AuditLogAsyncService;
import com.zoujiangping.t3a.common.constant.BizStatus;
import com.zoujiangping.t3a.common.constant.BizType;
import com.zoujiangping.t3a.common.constant.BrowserType;
import com.zoujiangping.t3a.common.constant.OSType;
import com.zoujiangping.t3a.common.domain.dto.web.WebDTO;
import com.zoujiangping.t3a.common.util.AuthUtil;
import com.zoujiangping.t3a.common.util.DecryptUtil;
import com.zoujiangping.t3a.common.util.SensitiveUtil;
import com.zoujiangping.t3a.common.util.WebUtil;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 审计日志切面
 * <p>
 * 自动记录安全敏感操作，支持 @Audit、@Perm、@Role 三种注解
 * 请求 → 切面 → 业务执行 → save(提交到线程池) → 返回响应 ◆ 响应快
 * ↓ 不阻塞
 * 线程池异步写DB（失败只记日志，不影响业务）
 * </p>
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "auth.audit", name = "enabled", havingValue = "true", matchIfMissing = true)
public class SysAuditLogAspect {
    private final AuditLogAsyncService auditLogAsyncService;

    @PostConstruct
    public void init() {
        log.info(" >>>【安全审计】审计日志切面已初始化");
    }

    /**
     * 拦截 @Audit 注解
     */
    @Around("@annotation(com.zoujiangping.t3a.auth.annotation.Audit)")
    public Object aroundAudit(ProceedingJoinPoint pjp) throws Throwable {
        return doAudit(pjp);
    }

    /**
     * 拦截 @Perm 注解
     */
    @Around("@annotation(com.zoujiangping.t3a.auth.annotation.Perm)")
    public Object aroundPermission(ProceedingJoinPoint pjp) throws Throwable {
        return doAudit(pjp);
    }

    /**
     * 拦截 @Role 注解
     */
    @Around("@annotation(com.zoujiangping.t3a.auth.annotation.Role)")
    public Object aroundRole(ProceedingJoinPoint pjp) throws Throwable {
        return doAudit(pjp);
    }

    /**
     * 核心审计逻辑
     */
    private Object doAudit(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        // 获取完整方法名（全限定名）
        String fullMethodName = method.getDeclaringClass().getName() + "." + method.getName();

        // 1. 构建审计日志实体
        SysAuditLog auditLog = buildAuditLog(method);

        // 2. 获取操作描述
        String operDesc = buildOperDesc(method);

        // 3. 获取脱敏后的请求参数
        String params = maskParams(joinPoint.getArgs());

        // 4. 执行目标方法并记录日志
        long startTime = System.nanoTime();
        try {
            Object result = joinPoint.proceed();
            long duration = (System.nanoTime() - startTime) / 1_000_000;

            // 从 ApiResponse 中提取真实 code
            String responseCode = WebUtil.extractResponseCode(result);
            saveAuditLog(auditLog, true, operDesc, null, duration, params, fullMethodName, 200, responseCode);
            log.debug("【安全审计】成功 | 用户: {} | 操作: {} | 耗时: {}ms",
                    auditLog.getUserName(), operDesc, duration);

            return result;
        } catch (Exception e) {
            long duration = (System.nanoTime() - startTime) / 1_000_000;
            String errorMsg = truncateMessage(e.getMessage());

            try {
                String errorParams = params.isEmpty()
                        ? buildErrorParams(e)
                        : params;
                saveAuditLog(auditLog, false, operDesc, errorMsg, duration, errorParams, fullMethodName, 500,
                        null);
            } catch (Exception logException) {
                log.error("【安全审计】记录日志失败", logException);
            }

            log.warn("【安全审计】失败 | 用户: {} | 操作: {} | 错误: {} | 耗时: {}ms",
                    auditLog.getUserName(), operDesc, errorMsg, duration);
            throw e;
        }
    }

    /**
     * 构建审计日志实体:用户信息 + 请求信息
     */
    private SysAuditLog buildAuditLog(Method method) {
        SysAuditLog auditLog = new SysAuditLog();

        // 从请求上下文获取基础信息
        WebDTO webDTO = WebDTO.fromCurrentRequest();

        // 设置请求信息
        auditLog.setRequestUrl(StringUtils.hasText(webDTO.getRequestUrl()) ? webDTO.getRequestUrl() : "unknown");
        auditLog.setRequestMethod(
                StringUtils.hasText(webDTO.getRequestMethod()) ? webDTO.getRequestMethod() : "UNKNOWN");
        auditLog.setRequestIp(StringUtils.hasText(webDTO.getIp()) ? webDTO.getIp() : "unknown");
        auditLog.setRequestLocation(StringUtils.hasText(webDTO.getLocation()) ? webDTO.getLocation() : "未知");
        auditLog.setRequestSource(0);
        auditLog.setUserAgent(StringUtils.hasText(webDTO.getUserAgent()) ? webDTO.getUserAgent() : "unknown");
        auditLog.setBrowser(BrowserType.toCode(webDTO.getBrowser()));
        auditLog.setOs(OSType.toCode(webDTO.getOs()));
        auditLog.setTraceId(DecryptUtil.generateTraceId());

        // 获取业务类型：优先使用注解上指定的，否则根据HTTP方法推断
        auditLog.setBizType(resolveBizType(method, webDTO.getRequestMethod()));

        // 使用 AuthUtil 获取用户信息
        try {
            if (StpUtil.isLogin()) {
                auditLog.setUserId(StpUtil.getLoginIdAsLong());
                auditLog.setUserName(AuthUtil.getCurrentUsername());
            }
        } catch (Exception e) {
            log.debug("获取用户信息失败", e);
        }

        // 设置默认用户名
        if (!StringUtils.hasText(auditLog.getUserName())) {
            auditLog.setUserName("anonymous");
        }

        // 设置创建者为SYSTEM
        auditLog.setCreateBy("SYSTEM");

        return auditLog;
    }

    /**
     * 解析业务类型：优先使用注解指定的，否则根据HTTP方法推断
     */
    private Integer resolveBizType(Method method, String requestMethod) {
        // 1. 优先检查 @Audit 注解
        Audit auditAnnotation = method.getAnnotation(Audit.class);
        if (auditAnnotation != null && auditAnnotation.bizType() != BizType.OTHER) {
            return auditAnnotation.bizType().getCode();
        }

        // 2. 检查 @Perm 注解
        Perm permAnnotation = method.getAnnotation(Perm.class);
        if (permAnnotation != null && permAnnotation.bizType() != BizType.OTHER) {
            return permAnnotation.bizType().getCode();
        }

        // 3. 检查 @Role 注解
        Role roleAnnotation = method.getAnnotation(Role.class);
        if (roleAnnotation != null && roleAnnotation.bizType() != BizType.OTHER) {
            return roleAnnotation.bizType().getCode();
        }

        // 4. 兜底：根据HTTP方法推断
        return mapRequestMethodToBizType(requestMethod);
    }

    /**
     * 根据HTTP请求方法映射业务类型
     */
    private Integer mapRequestMethodToBizType(String requestMethod) {
        if (!StringUtils.hasText(requestMethod)) {
            return BizType.OTHER.getCode();
        }
        return switch (requestMethod.toUpperCase()) {
            case "POST" -> BizType.INSERT.getCode();
            case "PUT", "PATCH" -> BizType.UPDATE.getCode();
            case "DELETE" -> BizType.DELETE.getCode();
            case "GET" -> BizType.QUERY.getCode();
            default -> BizType.OTHER.getCode();
        };
    }

    /**
     * 构建操作描述
     */
    private String buildOperDesc(Method method) {
        String methodName = method.getDeclaringClass().getSimpleName() + "#" + method.getName();

        // 优先使用 @Audit 注解的描述
        Audit audit = method.getAnnotation(Audit.class);
        if (audit != null && StringUtils.hasText(audit.oper())) {
            return audit.oper();
        }

        // 检查自定义权限注解 @Perm：优先使用 oper 属性rb
        Perm permAnnotation = method.getAnnotation(Perm.class);
        if (permAnnotation != null) {
            if (StringUtils.hasText(permAnnotation.oper())) {
                return permAnnotation.oper();
            }
            if (permAnnotation.value().length > 0) {
                return String.format("PERM[%s] -> %s",
                        String.join(",", permAnnotation.value()), methodName);
            }
        }

        // 检查原生权限注解 @SaCheckPermission
        SaCheckPermission requirePermission = method.getAnnotation(SaCheckPermission.class);
        if (requirePermission != null && requirePermission.value().length > 0) {
            return String.format("PERM[%s] -> %s",
                    String.join(",", requirePermission.value()), methodName);
        }

        // 检查自定义角色注解 @Role：优先使用 oper 属性
        Role roleAnnotation = method.getAnnotation(Role.class);
        if (roleAnnotation != null) {
            if (StringUtils.hasText(roleAnnotation.oper())) {
                return roleAnnotation.oper();
            }
            if (roleAnnotation.value().length > 0) {
                return String.format("ROLE[%s] -> %s",
                        String.join(",", roleAnnotation.value()), methodName);
            }
        }

        // 检查原生角色注解 @SaCheckRole
        SaCheckRole requireRole = method.getAnnotation(SaCheckRole.class);
        if (requireRole != null && requireRole.value().length > 0) {
            return String.format("ROLE[%s] -> %s",
                    String.join(",", requireRole.value()), methodName);
        }

        return methodName;
    }

    /**
     * 脱敏请求参数
     */
    private String maskParams(Object[] args) {
        if (args == null || args.length == 0) {
            return "";
        }

        return Arrays.stream(args)
                .map(arg -> SensitiveUtil.maskAll(JSON.toJSONString(arg)))
                .collect(Collectors.joining(", "));
    }

    /**
     * 截断错误消息（避免过长）
     */
    private String truncateMessage(String message) {
        if (message == null) {
            return "Audit Error";
        }
        return message.length() > 250 ? message.substring(0, 250) : message;
    }

    /**
     * 构建错误参数
     */
    private String buildErrorParams(Exception e) {
        return JSON.toJSONString(Map.of(
                "exception", e.getClass().getName(),
                "message", e.getMessage()));
    }

    /**
     * 保存审计日志
     */
    private void saveAuditLog(SysAuditLog auditLog, boolean success, String operDesc,
            String errorMsg, long duration, String params, String callMethod, Integer responseStatus,
            String responseCode) {
        // 设置操作信息
        auditLog.setOperDesc(StringUtils.hasText(operDesc) ? operDesc : "unknown");
        auditLog.setCallMethod(StringUtils.hasText(callMethod) ? callMethod : "unknown");
        auditLog.setRequestParams(StringUtils.hasText(params) ? params : "{}");

        // 设置响应信息：优先取实际 HTTP 响应状态码
        auditLog.setResponseStatus(responseStatus != null ? responseStatus : WebUtil.getResponseStatus());
        // 优先使用实际的 ApiResponse.code，否则兜底
        auditLog.setResponseCode(StringUtils.hasText(responseCode) ? responseCode : (success ? "SUCCESS" : "ERROR"));
        auditLog.setIsSuccess(success ? BizStatus.SUCCESS.getCode() : BizStatus.ERROR.getCode());
        auditLog.setErrorMsg(errorMsg);

        // 确保耗时不为0
        auditLog.setDurationMs(duration > 0 ? duration : 1);

        auditLogAsyncService.save(auditLog);
    }
}
