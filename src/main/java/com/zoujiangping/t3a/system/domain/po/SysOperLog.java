package com.zoujiangping.t3a.system.domain.po;

import com.baomidou.mybatisplus.annotation.*;
import com.zoujiangping.t3a.common.base.LogBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

/**
 * 操作日志实体（记录用户业务操作行为）
 * <p>
 * 用于追踪系统中关键业务操作（如增删改查、导入导出、授权等），
 * 支持安全审计、问题回溯、行为分析与性能监控。
 * </p>
 * <p>继承 {@link com.zoujiangping.t3a.common.base.LogBaseEntity} 获取公共字段：</p>
 * <ul>
 *   <li>用户信息：userId, userName</li>
 *   <li>请求信息：requestUrl, requestMethod, requestIp, requestLocation, requestSource, userAgent</li>
 *   <li>安全信息：browser, os, traceId</li>
 *   <li>操作结果：isSuccess, errorMsg, durationMs</li>
 *   <li>业务信息：bizType, callMethod, requestParams</li>
 *   <li>响应信息：responseStatus, responseCode</li>
 * </ul>
 */
@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder(toBuilder = true)
@Accessors(chain = true)
@TableName("sys_oper_log")
public class SysOperLog extends LogBaseEntity {

    /**
     * 日志主键 ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 模块标题（如"用户管理"、"角色配置"）
     */
    private String moduleTitle;

    /**
     * 响应结果（JSON 格式字符串）
     * <p>记录接口返回的业务数据主体（如 {"code":200, "data":{...}}）。<br>
     * 注意：必须使用 insertStrategy = FieldStrategy.NOT_NULL 或 ALWAYS
     * 防止因值为 null 导致字段被 MyBatis-Plus 忽略
     * 失败时可为空；成功时建议记录，但避免包含敏感信息。</p>
     */
    @TableField(value = "response_result", insertStrategy = FieldStrategy.ALWAYS)
    private String responseResult;

    /**
     * 涉及的权限标识（逗号分隔，如 "PERM:system:user:add,system:role:edit|ROLE:admin"）
     * <p>记录本次操作所需的权限点，用于权限变更影响分析。</p>
     */
    private String permissionKeys;
}
