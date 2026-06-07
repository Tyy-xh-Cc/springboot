package com.zoujiangping.t3a.common.event;

import com.zoujiangping.t3a.system.domain.po.SysUser;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class SysUserUpdatedEvent extends ApplicationEvent {
    private final SysUser sysUser;

    // source 通常传 this (当前触发事件的对象)
    public SysUserUpdatedEvent(Object source, SysUser sysUser) {
        super(source);
        this.sysUser = sysUser;
    }
}
