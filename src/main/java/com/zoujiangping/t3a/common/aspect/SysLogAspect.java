package com.zoujiangping.t3a.common.aspect;

import com.zoujiangping.t3a.common.util.OperLogUtil;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class SysLogAspect {

    @Around("execution(public * com.zoujiangping.t3a.system.service..*(..))")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            // 使用公共工具类记录日志
            OperLogUtil.logMethodExecution(joinPoint, System.currentTimeMillis() - startTime);
            return result;
        } catch (Exception e) {
            // 使用公共工具类记录异常
            OperLogUtil.logMethodExecutionError(joinPoint, e);
            throw e;
        }
    }
}
