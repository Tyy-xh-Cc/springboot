-- ----------------------------
-- 审计日志表
-- ----------------------------
DROP TABLE IF EXISTS sys_audit_log;
CREATE TABLE `sys_audit_log` (
     `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',

    -- ========== 基础信息 ==========
     `user_id` bigint DEFAULT NULL COMMENT '用户ID',
     `user_name` varchar(100) DEFAULT NULL COMMENT '用户名',

    -- ========== 请求信息 ==========
     `request_url` varchar(500) NOT NULL COMMENT '请求URL',
     `request_method` varchar(10) NOT NULL COMMENT 'HTTP方法',
     `request_ip` varchar(50) DEFAULT NULL COMMENT '客户端IP',
     `request_location` varchar(200) DEFAULT NULL COMMENT '地理位置',
     `request_source` tinyint DEFAULT '0' COMMENT '请求来源(0=未知,1=Web,2=API,3=移动端)',
     `user_agent` text COMMENT '原始User-Agent',

    -- ========== 操作信息 ==========
     `oper_desc` varchar(500) DEFAULT NULL COMMENT '操作描述',
     `biz_type` tinyint NOT NULL DEFAULT '0' COMMENT '业务类型(0=其它,1=新增,2=修改,3=删除,4=查询,5=导出,6=导入,7=授权,8=强退,9=清空)',
     `call_method` varchar(200) DEFAULT NULL COMMENT '调用方法全限定名',
     `request_params` text COMMENT '请求参数(JSON)',

    -- ========== 响应信息 ==========
     `response_status` int DEFAULT NULL COMMENT 'HTTP响应状态码',
     `response_code` varchar(50) DEFAULT NULL COMMENT '响应结果码',
     `is_success` tinyint NOT NULL DEFAULT '0' COMMENT '操作状态(0=成功,1=业务错误,2=系统异常)',
     `error_msg` varchar(1000) DEFAULT NULL COMMENT '错误信息',

    -- ========== 性能信息 ==========
     `duration_ms` bigint NOT NULL COMMENT '执行耗时(毫秒)',

    -- ========== 安全信息 ==========
     `browser` tinyint DEFAULT '0' COMMENT '浏览器类型(0=未知,1=Chrome,2=Edge,3=Safari,4=Firefox,5=IE)',
     `os` tinyint DEFAULT '0' COMMENT '操作系统(0=未知,1=Windows,2=macOS,3=Linux,4=iOS,5=Android)',
     `trace_id` varchar(64) DEFAULT NULL COMMENT '链路追踪ID',

    -- ========== 继承字段 ==========
     `create_by` varchar(100) DEFAULT NULL COMMENT '创建者',
     `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
     `update_by` varchar(100) DEFAULT NULL COMMENT '更新者',
     `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
     `remark` varchar(500) DEFAULT NULL COMMENT '备注',

     PRIMARY KEY (`id`),
     KEY `idx_user_id` (`user_id`),
     KEY `idx_create_time` (`create_time`),
     KEY `idx_trace_id` (`trace_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审计日志表';

-- ----------------------------
-- 操作日志表
-- ----------------------------
DROP TABLE IF EXISTS sys_oper_log;
CREATE TABLE `sys_oper_log` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志主键ID',

    -- ========== 模块信息 ==========
    `module_title` varchar(100) NOT NULL COMMENT '模块标题',
    `oper_desc` varchar(500) NOT NULL COMMENT '操作描述',
    `biz_type` tinyint NOT NULL DEFAULT '0' COMMENT '业务类型(0=其它,1=新增,2=修改,3=删除,4=查询,5=导出,6=导入,7=授权,8=强退,9=清空)',

    -- ========== 用户信息 ==========
    `user_id` bigint DEFAULT NULL COMMENT '操作人ID',
    `user_name` varchar(100) DEFAULT NULL COMMENT '操作人员',

    -- ========== 请求信息 ==========
    `request_url` varchar(500) NOT NULL COMMENT '请求URL',
    `request_method` varchar(10) NOT NULL COMMENT 'HTTP方法',
    `request_ip` varchar(50) DEFAULT NULL COMMENT '客户端IP',
    `request_location` varchar(200) DEFAULT NULL COMMENT '地理位置',
    `request_source` tinyint DEFAULT '0' COMMENT '请求来源(0=未知,1=Web,2=API,3=移动端)',
    `user_agent` text COMMENT '原始User-Agent',

    -- ========== 操作信息 ==========
    `call_method` varchar(200) DEFAULT NULL COMMENT '调用方法全限定名',
    `request_params` text COMMENT '请求参数(JSON)',
    `response_result` text COMMENT '响应结果(JSON)',
    `permission_keys` varchar(500) DEFAULT NULL COMMENT '涉及权限标识',

    -- ========== 响应信息 ==========
    `response_status` int DEFAULT NULL COMMENT 'HTTP响应状态码',
    `response_code` varchar(50) DEFAULT NULL COMMENT '响应结果码',
    `is_success` tinyint NOT NULL DEFAULT '0' COMMENT '操作状态(0=成功,1=业务错误,2=系统异常)',
    `error_msg` varchar(1000) DEFAULT NULL COMMENT '错误消息',

    -- ========== 性能信息 ==========
    `duration_ms` bigint NOT NULL COMMENT '操作耗时(毫秒)',

    -- ========== 安全信息 ==========
    `browser` tinyint DEFAULT '0' COMMENT '浏览器类型',
    `os` tinyint DEFAULT '0' COMMENT '操作系统',
    `trace_id` varchar(64) DEFAULT NULL COMMENT '链路追踪ID',

    -- ========== 继承字段 ==========
    `create_by` varchar(100) DEFAULT NULL COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar(100) DEFAULT NULL COMMENT '更新者',
    `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',

    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_module_title` (`module_title`),
    KEY `idx_trace_id` (`trace_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';


-- ----------------------------
-- 系统访问日志记录表
-- ----------------------------
DROP TABLE IF EXISTS sys_login_log;
CREATE TABLE sys_login_log (
    id              BIGINT(20)     NOT NULL AUTO_INCREMENT   COMMENT '访问ID',
    user_id         BIGINT(20)     DEFAULT NULL              COMMENT '用户ID',
    user_name       VARCHAR(50)    NOT NULL                  COMMENT '用户账号',
    request_ip        VARCHAR(45)    DEFAULT ''                COMMENT '登录IP地址',
    request_location  VARCHAR(255)   DEFAULT ''                COMMENT '登录地点',
    browser         VARCHAR(50)    DEFAULT ''                COMMENT '浏览器类型(0=未知,1=Chrome,2=Edge,3=Safari,4=Firefox,5=IE)',
    os              VARCHAR(50)    DEFAULT ''                COMMENT '操作系统(0=未知,1=Windows,2=macOS,3=Linux,4=iOS,5=Android)',
    biz_type        TINYINT DEFAULT 10 COMMENT '业务类型(10=登录,11=登出)',
    is_success      TINYINT(1)     DEFAULT 0                 COMMENT '登录状态（0失败 1成功）',
    tip_msg         VARCHAR(255)   DEFAULT ''                COMMENT '提示消息',
    login_time      TIMESTAMP      DEFAULT CURRENT_TIMESTAMP COMMENT '访问时间',
    create_by       VARCHAR(64)    DEFAULT ''                COMMENT '创建者',
    create_time     TIMESTAMP      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    remark          VARCHAR(255)   DEFAULT NULL              COMMENT '备注',
    PRIMARY KEY (id),
    KEY idx_login_user_time (user_name, login_time),
    KEY idx_login_success_time (is_success, login_time)
) ENGINE=InnoDB AUTO_INCREMENT=0 COMMENT='系统访问记录';


-- 审计日志表模拟数据
INSERT INTO `sys_audit_log` (`user_id`, `user_name`, `request_url`, `request_method`, `request_ip`, `request_location`, `request_source`, `user_agent`, `oper_desc`, `biz_type`, `call_method`, `request_params`, `response_status`, `response_code`, `is_success`, `error_msg`, `duration_ms`, `browser`, `os`, `trace_id`, `create_time`) VALUES
-- 1. 用户登录成功
(1, 'admin', '/api/auth/login', 'POST', '192.168.1.100', '北京市', 1, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0.0.0', '用户登录', 4, 'com.zoujiangping.t3a.auth.controller.AuthController.login', '{"username":"admin","password":"***"}', 200, 'SUCCESS', 0, NULL, 156, 1, 1, 'trace-20240101-001', NOW()),
-- 2. 查询用户列表
(1, 'admin', '/api/system/user/list', 'GET', '192.168.1.100', '北京市', 1, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0.0.0', '查询用户列表', 4, 'com.zoujiangping.t3a.system.controller.UserController.list', '{"pageNum":1,"pageSize":10}', 200, 'SUCCESS', 0, NULL, 89, 1, 1, 'trace-20240101-002', NOW()),
-- 3. 新增用户成功
(1, 'admin', '/api/system/user', 'POST', '192.168.1.100', '北京市', 1, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0.0.0', '新增用户', 1, 'com.zoujiangping.t3a.system.controller.UserController.create', '{"username":"testuser","nickName":"测试用户","email":"test@example.com"}', 200, 'SUCCESS', 0, NULL, 234, 1, 1, 'trace-20240101-003', NOW()),
-- 4. 删除用户失败（业务错误）
(1, 'admin', '/api/system/user/2', 'DELETE', '192.168.1.100', '北京市', 1, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0.0.0', '删除用户', 3, 'com.zoujiangping.t3a.system.controller.UserController.delete', '{"id":2}', 400, 'VALIDATION_FAILED', 1, '无法删除管理员账户', 67, 1, 1, 'trace-20240101-004', NOW()),
-- 5. 查询角色列表（移动端）
(2, 'user_normal', '/api/system/role/list', 'GET', '10.0.0.1', '内网', 3, 'Mozilla/5.0 (Linux; Android 13; SM-S918B) Chrome/120.0.0.0', '查询角色列表', 4, 'com.zoujiangping.t3a.system.controller.RoleController.list', '{"pageNum":1,"pageSize":20}', 200, 'SUCCESS', 0, NULL, 112, 1, 5, 'trace-20240101-005', NOW()),
-- 6. 系统异常（空指针）
(1, 'admin', '/api/system/menu/export', 'POST', '192.168.1.100', '北京市', 1, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0.0.0', '导出菜单', 5, 'com.zoujiangping.t3a.system.controller.MenuController.export', '{}', 500, 'SYSTEM_ERROR', 2, 'NullPointerException: menuService is null', 45, 1, 1, 'trace-20240101-006', NOW());

-- 操作日志表模拟数据
INSERT INTO `sys_oper_log` (`module_title`, `oper_desc`,`biz_type`, `user_id`, `user_name`, `request_url`, `request_method`, `request_ip`, `request_location`, `request_source`, `user_agent`, `call_method`, `request_params`, `response_result`, `permission_keys`, `response_status`, `response_code`, `is_success`, `error_msg`, `duration_ms`, `browser`, `os`, `trace_id`, `create_time`) VALUES
-- 1. 用户管理 - 查询
('用户管理', '查询用户',4, 1, 'admin', '/api/system/user/list', 'GET', '192.168.1.100', '北京市', 1, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0.0.0', 'com.zoujiangping.t3a.system.controller.UserController.list', '{"pageNum":1,"pageSize":10}', '{"code":200,"data":{"total":100,"list":[...]}}', 'PERM:system:user:list', 200, 'SUCCESS', 0, NULL, 89, 1, 1, 'trace-20240101-001', NOW()),
-- 2. 用户管理 - 新增
('用户管理', '新增用户',1, 1, 'admin', '/api/system/user', 'POST', '192.168.1.100', '北京市', 1, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0.0.0', 'com.zoujiangping.t3a.system.controller.UserController.create', '{"username":"newuser","nickName":"新用户","email":"new@example.com"}', '{"code":200,"data":{"id":101}}', 'PERM:system:user:add', 200, 'SUCCESS', 0, NULL, 156, 1, 1, 'trace-20240101-002', NOW()),
-- 3. 角色管理 - 修改
('角色管理', '修改角色',2, 1, 'admin', '/api/system/role/1', 'PUT', '192.168.1.100', '北京市', 1, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0.0.0', 'com.zoujiangping.t3a.system.controller.RoleController.update', '{"id":1,"roleName":"管理员","roleCode":"ROLE_ADMIN"}', '{"code":200,"data":true}', 'PERM:system:role:update', 200, 'SUCCESS', 0, NULL, 123, 1, 1, 'trace-20240101-003', NOW()),
-- 4. 菜单管理 - 删除
('菜单管理', '删除菜单',3, 1, 'admin', '/api/system/menu/5', 'DELETE', '192.168.1.100', '北京市', 1, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0.0.0', 'com.zoujiangping.t3a.system.controller.MenuController.delete', '{"id":5}', '{"code":200,"data":true}', 'PERM:system:menu:delete', 200, 'SUCCESS', 0, NULL, 78, 1, 1, 'trace-20240101-004', NOW()),
-- 5. 用户管理 - 导入
('用户管理', '导入用户',6, 1, 'admin', '/api/system/user/import', 'POST', '192.168.1.100', '北京市', 1, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0.0.0', 'com.zoujiangping.t3a.system.controller.UserController.importData', '{"file":"users.xlsx"}', '{"code":200,"data":{"success":10,"fail":2}}', 'PERM:system:user:import', 200, 'SUCCESS', 0, NULL, 567, 1, 1, 'trace-20240101-005', NOW()),
-- 6. 用户管理 - 导出
('用户管理', '导出用户',5, 1, 'admin', '/api/system/user/export', 'POST', '192.168.1.100', '北京市', 1, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0.0.0', 'com.zoujiangping.t3a.system.controller.UserController.export', '{"ids":[1,2,3]}', '{"code":200,"data":"users_20240101.xlsx"}', 'PERM:system:user:export', 200, 'SUCCESS', 0, NULL, 345, 1, 1, 'trace-20240101-006', NOW()),
-- 7. 角色管理 - 授权
('角色管理', '角色授权',7, 1, 'admin', '/api/system/role/1/permission', 'POST', '192.168.1.100', '北京市', 1, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0.0.0', 'com.zoujiangping.t3a.system.controller.RoleController.grantPermission', '{"roleId":1,"permissionIds":[1,2,3,4]}', '{"code":200,"data":true}', 'PERM:system:role:grant', 200, 'SUCCESS', 0, NULL, 189, 1, 1, 'trace-20240101-007', NOW()),
-- 8. 监控管理 - 查询在线用户（失败）
('监控管理', '查询监控',4, 1, 'admin', '/api/monitor/online/list', 'GET', '192.168.1.100', '北京市', 1, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0.0.0', 'com.zoujiangping.t3a.monitor.controller.OnlineController.list', '{}', '{"code":500,"msg":"Redis连接异常"}', 'PERM:monitor:online:list', 500, 'SYSTEM_ERROR', 2, 'RedisConnectionException: Connection timeout', 3000, 1, 1, 'trace-20240101-008', NOW());

-- 系统访问记录表模拟数据
INSERT INTO sys_login_log (user_id, user_name, request_ip, request_location, browser, os, biz_type,is_success, tip_msg, login_time) VALUES
-- 1. admin登录成功
(1, 'admin', '192.168.1.100', '北京市', '1', '1', 10,1, '登录成功', NOW()),
-- 2. admin登录失败（密码错误）
(1, 'admin', '192.168.1.101', '北京市', '1', '1', 10,0, '密码错误', NOW()),
-- 3. user_normal登录成功
(2, 'user_normal', '10.0.0.1', '内网', '3', '2', 10,1, '登录成功', NOW()),
-- 4. 未知用户登录失败
(NULL, 'unknown', '192.168.1.200', '未知', '2', '3', 10,0, '用户不存在', NOW()),
-- 5. admin移动端登录成功
(1, 'admin', '192.168.1.100', '北京市', '1', '5', 10,1, '登录成功', NOW());

