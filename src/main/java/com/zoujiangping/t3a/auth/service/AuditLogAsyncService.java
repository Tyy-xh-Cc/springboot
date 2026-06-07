package com.zoujiangping.t3a.auth.service;

import com.zoujiangping.t3a.auth.domain.SysAuditLog;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 审计日志异步保存服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogAsyncService {

    private final ISysAuditLogService auditLogService;

    @Async("auditLogThreadPool")
    public void save(SysAuditLog auditLog) {
        try {
            auditLogService.save(auditLog);
        } catch (Exception e) {
            log.error("审计日志异步保存失败: {}", e.getMessage(), e);
        }
    }
}
