package com.zoujiangping.t3a.common.base;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 日志实体基类
 * <p>
 * 提取审计日志、操作日志、登录日志的公共字段
 * </p>
 */
@Data
@NoArgsConstructor
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
public class LogBaseEntity extends BaseEntity {

    // ========== 用户信息 ==========

    /**
     * 操作人 ID（逻辑关联 sys_user.user_id）
     * <p>
     * <b>注意：</b>此处仅为业务关联，<b>无数据库外键约束</b>，允许用户被删除后日志仍存在。
     * </p>
     */
    private Long userId;

    /**
     * 操作人员姓名或账号（如 "admin"、"张三"）
     * <p>
     * 冗余快照字段，确保用户注销或删除后仍可追溯操作主体。
     * </p>
     */
    private String userName;

    // ========== 请求信息 ==========

    /**
     * 请求 URL 路径（如 "/api/v1/users"）
     * <p>
     * 不包含查询参数（?xxx=yyy），仅记录接口路径。
     * </p>
     */
    private String requestUrl;

    /**
     * HTTP方法（GET/POST/PUT/DELETE等）
     */
    private String requestMethod;

    /**
     * 操作者 IP 地址（支持 IPv4/IPv6，如 "192.168.1.100" 或 "2409:8a34::1"）
     * <p>
     * 通过 {@link com.zoujiangping.t3a.common.util.WebUtil#getClientIp} 获取真实客户端 IP。
     * </p>
     */
    private String requestIp;

    /**
     * 操作地点（基于 IP 地理位置解析，如 "北京市"、"广东省深圳市"）
     * <p>
     * 若为内网 IP 或无法解析，则记录为 "内网" 或 "未知"。
     * </p>
     */
    private String requestLocation;

    /**
     * 请求来源(0=未知,1=Web,2=API,3=移动端)
     */
    private Integer requestSource;

    /**
     * 原始User-Agent
     */
    private String userAgent;

    // ========== 安全信息 ==========

    /**
     * 浏览器类型（通过 User-Agent 解析）
     * <ul>
     * <li>0 = 其它</li>
     * <li>1 = Chrome</li>
     * <li>2 = Edge</li>
     * <li>3 = Safari</li>
     * <li>4 = Firefox</li>
     * <li>5 = IE</li>
     * </ul>
     */
    private Integer browser;

    /**
     * 操作系统类型（通过 User-Agent 解析）
     * <ul>
     * <li>0 = 其它</li>
     * <li>1 = Windows</li>
     * <li>2 = macOS</li>
     * <li>3 = Linux</li>
     * <li>4 = iOS</li>
     * <li>5 = Android</li>
     * </ul>
     */
    private Integer os;

    /**
     * 链路追踪ID
     */
    private String traceId;

    // ========== 操作结果 ==========

    /**
     * 操作状态
     * <ul>
     * <li>0 = 正常（成功）</li>
     * <li>1 = 错误（业务异常，如权限不足）</li>
     * <li>2 = 异常（系统异常，如 NullPointerException）</li>
     * </ul>
     * <p>
     * 便于快速筛选异常操作，支持聚合统计与告警。
     * </p>
     */
    private Integer isSuccess;

    /**
     * 错误消息（仅当 isSuccess ≠ 0 时有效）
     * <p>
     * 记录用户可见的错误描述（如 "无权删除管理员账户"），<br>
     * <b>禁止</b> 记录堆栈跟踪或内部技术细节，防止信息泄露。
     * </p>
     */
    private String errorMsg;

    /**
     * 操作耗时（毫秒）
     * <p>
     * 用于性能监控，识别慢接口（如 >1000ms 可标记为慢操作）。
     * </p>
     */
    private Long durationMs;

    // ========== 业务信息 ==========

    /**
     * 操作描述（如"登录系统"、"删除用户"、"授权角色"等）
     * <p>
     * 记录操作的简要说明，用于日志查询和审计追踪。
     * </p>
     */
    private String operDesc;

    /**
     * 业务类型
     * <ul>
     * <li>0 = 其它</li>
     * <li>1 = 新增</li>
     * <li>2 = 修改</li>
     * <li>3 = 删除</li>
     * <li>4 = 查询</li>
     * <li>5 = 导出</li>
     * <li>6 = 导入</li>
     * <li>7 = 授权</li>
     * <li>8 = 强退</li>
     * <li>9 = 清空</li>
     * </ul>
     */
    private Integer bizType;

    /**
     * 调用方法全限定名
     * <p>
     * 格式：com.example.service.UserService.create
     * </p>
     */
    private String callMethod;

    /**
     * 请求参数（JSON格式）
     * <p>
     * 记录原始请求体或参数，用于复现操作场景。<br>
     * <b>安全要求：</b> 必须在记录前对敏感字段进行脱敏处理。
     * </p>
     */
    private String requestParams;

    // ========== 响应信息 ==========

    /**
     * HTTP响应状态码
     * <p>
     * 如 200, 400, 401, 403, 500 等
     * </p>
     */
    private Integer responseStatus;

    /**
     * 业务响应码
     * <p>
     * 如 "SUCCESS", "ERROR", "USER_NOT_FOUND" 等
     * </p>
     */
    private String responseCode;
}
