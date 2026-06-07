package com.zoujiangping.t3a.auth.aspect;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

/**
 * 审计切点，三选一
 */
@Aspect
public class SysAuditLogPointcuts {

    @Pointcut("@annotation(com.zoujiangping.t3a.auth.annotation.Audit)")
    public void audit() {}

    @Pointcut("@annotation(com.zoujiangping.t3a.auth.annotation.Perm)")
    public void perm() {}

    @Pointcut("@annotation(com.zoujiangping.t3a.auth.annotation.Role)")
    public void role() {}
}
