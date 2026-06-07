package com.zoujiangping.t3a.auth.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zoujiangping.t3a.auth.domain.SysLoginLog;
import com.zoujiangping.t3a.auth.mapper.ISysLoginLogMapper;
import com.zoujiangping.t3a.auth.service.ISysLoginLogService;
import com.zoujiangping.t3a.common.constant.BrowserType;
import com.zoujiangping.t3a.common.constant.BizStatus;
import com.zoujiangping.t3a.common.constant.OSType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 登录日志服务实现
 */
@Service
@RequiredArgsConstructor
public class SysLoginLogServiceImpl extends ServiceImpl<ISysLoginLogMapper,SysLoginLog> implements ISysLoginLogService{

    @Override
    public void recordLoginSuccess(Long userId, String userName, String ip, String location,String browser, String os) {
        SysLoginLog loginLog = buildLoginLog(userId, userName, ip, location,browser,os,  true, "登录成功");
        this.baseMapper.insert(loginLog);
    }

    @Override
    public void recordLoginFailure(String userName, String ip, String location,String browser, String os,  String errorMsg) {
        SysLoginLog loginLog = buildLoginLog(null, userName, ip, location,browser,os, false, errorMsg);
        this.baseMapper.insert(loginLog);
    }

    @Override
    public void recordLogout(Long userId, String userName, String ip, String location) {
        SysLoginLog loginLog = SysLoginLog.builder()
                .userId(userId)
                .userName(userName)
                .requestIp(ip)
                .requestLocation(location)
                .isSuccess(BizStatus.SUCCESS.getCode())
                .tipMsg("退出成功")
                .createBy("SYSTEM")
                .build();
        this.baseMapper.insert(loginLog);
    }

    /**
     * 构建登录日志对象
     *
     * @param userId      用户ID（登录失败时为null）
     * @param userName    用户名
     * @param ip          登录IP
     * @param location    登录地点
     * @param browser     浏览器名称
     * @param os          操作系统名称
     * @param isSuccess   是否成功
     * @param tipMsg      提示消息
     * @return 登录日志对象
     */
    private SysLoginLog buildLoginLog(Long userId, String userName, String ip,
                                      String location, String browser, String os, boolean isSuccess, String tipMsg) {
        return SysLoginLog.builder()
                .userId(userId)
                .userName(userName)
                .requestIp(ip)
                .requestLocation(location)
                .browser(BrowserType.toCode(browser))
                .os(OSType.toCode(os))
                .isSuccess(isSuccess ? BizStatus.SUCCESS.getCode() : BizStatus.ERROR.getCode())
                .tipMsg(tipMsg)
                .createBy("SYSTEM")
                .build();
    }
}
