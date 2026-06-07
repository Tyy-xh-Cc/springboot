package com.zoujiangping.t3a.common.aspect;

import com.zoujiangping.t3a.common.annotation.Log;
import com.zoujiangping.t3a.common.util.OperLogUtil;
import com.zoujiangping.t3a.common.util.WebUtil;
import com.zoujiangping.t3a.system.domain.po.SysOperLog;
import com.zoujiangping.t3a.system.service.OperLogAsyncService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 请求 → 切面 → 业务执行 → save(提交到线程池) → 返回响应 ◆ 响应快
 * ↓ 不阻塞
 * 线程池异步写DB（失败只记日志，不影响业务）
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "system.log", name = "enabled", havingValue = "true", matchIfMissing = true)
public class SysOperLogAspect {

    private final OperLogAsyncService operLogAsyncService;

    @PostConstruct
    public void init() {
        log.info(" >>>【操作日志】操作日志切面已初始化");
    }

    @Around("@annotation(operLog)")
    public Object around(ProceedingJoinPoint joinPoint, Log operLog) throws Throwable {
        // 使用公共工具类构建日志对象
        SysOperLog sysOperLog = OperLogUtil.buildOperLog(joinPoint, operLog);

        long startTime = System.nanoTime();
        try {
            Object result = joinPoint.proceed();
            long duration = (System.nanoTime() - startTime) / 1_000_000;

            // 从 ApiResponse 中提取真实 code
            String responseCode = WebUtil.extractResponseCode(result);

            // 使用公共工具类填充结果
            OperLogUtil.fillOperLogResult(sysOperLog, true, duration, null, responseCode);
            operLogAsyncService.save(sysOperLog);

            // 输出控制台日志
            log.debug("【操作日志】成功 | 模块: {} | 操作: {} | 方法: {} | 用户: {} | IP: {} | 耗时: {}ms",
                    operLog.module(), operLog.oper(), sysOperLog.getCallMethod(), sysOperLog.getUserName(),
                    sysOperLog.getRequestIp(), duration);

            return result;
        } catch (Exception e) {
            long duration = (System.nanoTime() - startTime) / 1_000_000;
            // 使用公共工具类填充失败结果
            OperLogUtil.fillOperLogResult(sysOperLog, false, duration, e.getMessage(), null);
            operLogAsyncService.save(sysOperLog);

            // 输出控制台错误日志
            log.warn("【操作日志】失败 | 模块: {} | 操作: {} | 方法: {} | 用户: {} | IP: {} | 错误: {} | 耗时: {}ms",
                    operLog.module(), operLog.oper(), sysOperLog.getCallMethod(), sysOperLog.getUserName(),
                    sysOperLog.getRequestIp(), e.getMessage(), duration);

            throw e;
        }
    }
}
