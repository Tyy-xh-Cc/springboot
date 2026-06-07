package com.zoujiangping.t3a.auth.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zoujiangping.t3a.common.base.LogBaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 审计日志实体
 * <p>
 * 记录系统中所有安全敏感操作，如登录、权限变更、数据删除等，
 * 用于安全审计、责任追溯和合规性检查
 * </p>
 * <p>
 * 继承 {@link LogBaseEntity} 获取公共字段：
 * </p>
 * <ul>
 * <li>用户信息：userId, userName</li>
 * <li>请求信息：requestUrl, requestMethod, requestIp, requestLocation,
 * requestSource, userAgent</li>
 * <li>安全信息：browser, os, traceId</li>
 * <li>操作结果：isSuccess, errorMsg, durationMs</li>
 * <li>业务信息：operDesc, bizType, callMethod, requestParams</li>
 * <li>响应信息：responseStatus, responseCode</li>
 * </ul>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@TableName("sys_audit_log")
public class SysAuditLog extends LogBaseEntity {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
}