package com.zoujiangping.t3a.common.listener;

import com.zoujiangping.t3a.common.event.SysUserRegisteredEvent;
import com.zoujiangping.t3a.common.event.SysUserUpdatedEvent;
import com.zoujiangping.t3a.system.domain.po.SysUser;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class SysUserCacheListener {

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @CachePut(value = "sysUser", key = "#event.sysUser.id")
    public SysUser onSysUserRegistered(SysUserRegisteredEvent event) {
        // 只有当 register 方法的事务彻底成功后，这里才会执行！
        // 完美避开了“数据库回滚但缓存已写入”的坑
        return event.getSysUser();
    }

    /**
     * 监听更新事件：只有事务成功提交后，才清除缓存
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @CacheEvict(value = "sysUser", key = "#event.sysUser.id")
    public void handleUserUpdated(SysUserUpdatedEvent event) {
        System.out.println("【事务已提交】正在清除用户缓存: " +event.getSysUser().getId());
        // 方法体可以为空，因为 @CacheEvict 已经帮我们做了清除工作
    }
}
