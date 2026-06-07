package com.zoujiangping.t3a.auth.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.zoujiangping.t3a.auth.domain.SysLoginLog;

public interface ISysLoginLogService extends IService<SysLoginLog> {
    void recordLoginSuccess(Long userId, String userName, String ip, String location,String browser, String os);
    void recordLoginFailure(String userName, String ip, String location,String browser, String os, String errorMsg);
    void recordLogout(Long userId, String userName, String ip, String location);
}
