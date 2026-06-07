package com.zoujiangping.t3a.common.config.threadpool;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 审计日志异步线程池配置
 */
@EnableAsync
@Configuration
public class AuditLogThreadPoolConfig {

    @Bean("auditLogThreadPool")
    @ConfigurationProperties(prefix = "auth.audit-log.thread-pool")
    public ThreadPoolTaskExecutor auditLogThreadPool() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // yml 中已配置: core-pool-size / max-pool-size / queue-capacity / thread-name-prefix
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        return executor;
    }
}
