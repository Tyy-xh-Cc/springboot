package com.zoujiangping.t3a.system.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zoujiangping.t3a.system.domain.po.SysOperLog;
import com.zoujiangping.t3a.system.mapper.ISysOperLogMapper;
import com.zoujiangping.t3a.system.service.ISysOperLogService;
import org.springframework.stereotype.Service;

@Service
public class SysOperLogServiceImpl extends ServiceImpl<ISysOperLogMapper, SysOperLog> implements ISysOperLogService {
}
