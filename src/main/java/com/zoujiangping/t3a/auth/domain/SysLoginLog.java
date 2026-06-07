package com.zoujiangping.t3a.auth.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.zoujiangping.t3a.common.base.BaseEntity;
import com.zoujiangping.t3a.common.base.LogBaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * 用户登录日志实体
 * <p>记录用户登录行为，用于安全审计和访问追踪</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@TableName("sys_login_log")
public class SysLoginLog extends LogBaseEntity{

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 提示消息（如"登录成功"、"密码错误"等）
     */
    private String tipMsg;

    /**
     * 登录时间
     */
    private LocalDateTime loginTime;

    /** 更新者 */
    @TableField(exist = false)
    private String updateBy;

    /** 更新时间 */
    @TableField(exist = false)
    private LocalDateTime updateTime;

}
