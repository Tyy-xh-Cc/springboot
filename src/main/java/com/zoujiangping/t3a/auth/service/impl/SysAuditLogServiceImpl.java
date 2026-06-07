package com.zoujiangping.t3a.auth.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zoujiangping.t3a.auth.domain.SysAuditLog;
import com.zoujiangping.t3a.auth.mapper.ISysAuditLogMapper;
import com.zoujiangping.t3a.auth.service.ISysAuditLogService;
import org.springframework.stereotype.Service;

@Service
public class SysAuditLogServiceImpl extends ServiceImpl<ISysAuditLogMapper, SysAuditLog> implements ISysAuditLogService {
}
