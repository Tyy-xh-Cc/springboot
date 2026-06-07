package com.zoujiangping.t3a.system.service;

import com.zoujiangping.t3a.system.domain.po.SysOperLog;
import com.zoujiangping.t3a.system.service.ISysOperLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 操作日志异步保存服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OperLogAsyncService {

    private final ISysOperLogService operLogService;

    @Async("operLogThreadPool")
    public void save(SysOperLog operLog) {
        try {
            operLogService.save(operLog);
        } catch (Exception e) {
            log.error("操作日志异步保存失败: {}", e.getMessage(), e);
        }
    }
}
