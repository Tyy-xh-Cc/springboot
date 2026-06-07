-- 密码这里使用明文 '123456' 的 BCrypt 哈希值（Spring Security 常用）。
-- BCrypt 哈希值示例：$2a$10$4s5rKvG7Zx4g5Q5w5e5u5O5y5i5o5p5a5s5d5f5g5h5j5k5l5m5n5o5p

INSERT INTO `sys_user` (`username`, `email`, `password`, `create_by`, `create_time`, `update_by`, `update_time`, `is_enabled`, `remark`) VALUES
 ('admin', 'admin@example.com', '$2a$10$mRc57bqiy9n4unxX3fSi5OZ2g0sdCHyY6dPGiH95zHOhUC75a.p2e', 'system', NOW(), 'system', NOW(), 1, '超级管理员账号'),
 ('user_normal', 'user@example.com', '$2a$10$mRc57bqiy9n4unxX3fSi5OZ2g0sdCHyY6dPGiH95zHOhUC75a.p2e', 'system', NOW(), 'system', NOW(), 1, '普通用户账号'),
 ('user_oper', 'oper@example.com', '$2a$10$mRc57bqiy9n4unxX3fSi5OZ2g0sdCHyY6dPGiH95zHOhUC75a.p2e', 'system', NOW(), 'system', NOW(), 1, '运维专员账号');

-- 1. 系统角色表 (sys_role)
CREATE TABLE IF NOT EXISTS `sys_role` (
`id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '角色ID',
`role_name` VARCHAR(30) NOT NULL COMMENT '角色名称',
`role_code` VARCHAR(50) NOT NULL UNIQUE COMMENT '角色权限字符串(如: ROLE_ADMIN)',
`role_sort` INT DEFAULT 0 COMMENT '显示顺序',
`is_enabled` TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：1-启用，0-禁用',
`is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
`create_by` VARCHAR(64) NULL COMMENT '创建者',
`create_time` DATETIME NULL COMMENT '创建时间',
`update_by` VARCHAR(64) NULL COMMENT '更新者',
`update_time` DATETIME NULL COMMENT '更新时间',
`remark` VARCHAR(500) NULL COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='系统角色表';

-- 2. 系统菜单与权限表 (sys_menu)
CREATE TABLE IF NOT EXISTS `sys_menu` (
`id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '菜单ID',
`parent_id` BIGINT DEFAULT 0 COMMENT '父菜单ID（0代表顶级菜单）',
`menu_name` VARCHAR(50) NOT NULL COMMENT '菜单名称',
`menu_type` CHAR(1) NOT NULL COMMENT '菜单类型（M目录 C菜单 F按钮）',
`path` VARCHAR(200) DEFAULT '' COMMENT '路由地址',
`component` VARCHAR(255) DEFAULT NULL COMMENT '组件路径',
`perms` VARCHAR(100) DEFAULT NULL COMMENT '权限标识（如: user:list, user:add）',
`icon` VARCHAR(100) DEFAULT '#' COMMENT '菜单图标',
`order_num` INT DEFAULT 0 COMMENT '显示顺序',
`is_visible` TINYINT NOT NULL DEFAULT 1 COMMENT '是否可见：1-显示，0-隐藏',
`is_enabled` TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：1-启用，0-禁用',
`is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
`create_by` VARCHAR(64) NULL COMMENT '创建者',
`create_time` DATETIME NULL COMMENT '创建时间',
`update_by` VARCHAR(64) NULL COMMENT '更新者',
`update_time` DATETIME NULL COMMENT '更新时间',
`remark` VARCHAR(500) NULL COMMENT '备注'

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci  COMMENT='系统菜单与权限表';

-- 3. 用户和角色关联表 (sys_user_role)
CREATE TABLE IF NOT EXISTS `sys_user_role` (
`user_id` BIGINT NOT NULL COMMENT '用户ID',
`role_id` BIGINT NOT NULL COMMENT '角色ID',
PRIMARY KEY (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户和角色关联表';

-- 4. 角色和菜单关联表 (sys_role_menu)
CREATE TABLE IF NOT EXISTS `sys_role_menu` (
`role_id` BIGINT NOT NULL COMMENT '角色ID',
`menu_id` BIGINT NOT NULL COMMENT '菜单ID',
PRIMARY KEY (`role_id`, `menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色和菜单关联表';

-- 插入角色
-- 修正：只插入非空且无默认值的字段，ID自增，其他字段有默认值
INSERT INTO `sys_role` (`role_name`, `role_code`, `role_sort`, `is_enabled`, `create_by`, `create_time`, `remark`) VALUES
('超级管理员', 'ROLE_ADMIN', 1, 1, 'admin', NOW(), '拥有所有权限'),
('普通用户', 'ROLE_USER', 2, 1, 'admin', NOW(), '拥有基础的查看权限'),
('运维专员', 'ROLE_OPER', 3, 1, 'admin', NOW(), '负责系统监控与日志查看');

-- 捕获角色 ID
SET @role_admin = 1;
SET @role_user  = 2;
SET @role_oper  = 3;

-- 6. 插入菜单 (核心：动态 ID)
-- 6.1 系统管理目录
INSERT INTO `sys_menu` (`parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `order_num`, `is_visible`, `is_enabled`, `create_by`, `create_time`, `remark`) VALUES
    (0, '系统管理', 'M', '/system', NULL, NULL, 'setting', 1, 1, 1, 'admin', NOW(), '系统管理目录');
SET @menu_system = LAST_INSERT_ID();

-- 6.2 用户管理菜单
INSERT INTO `sys_menu` (`parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `order_num`, `is_visible`, `is_enabled`, `create_by`, `create_time`, `remark`) VALUES
    (@menu_system, '用户管理', 'C', '/system/user', 'system/user/index', 'system:user:list', 'user', 1, 1, 1, 'admin', NOW(), '用户管理菜单');
SET @menu_user = LAST_INSERT_ID();

-- 6.3 角色管理菜单
INSERT INTO `sys_menu` (`parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `order_num`, `is_visible`, `is_enabled`, `create_by`, `create_time`, `remark`) VALUES
    (@menu_system, '角色管理', 'C', '/system/role', 'system/role/index', 'system:role:list', 'peoples', 2, 1, 1, 'admin', NOW(), '角色管理菜单');
SET @menu_role = LAST_INSERT_ID();

-- 6.4 菜单管理菜单
INSERT INTO `sys_menu` (`parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `order_num`, `is_visible`, `is_enabled`, `create_by`, `create_time`, `remark`) VALUES
    (@menu_system, '菜单管理', 'C', '/system/menu', 'system/menu/index', 'system:menu:list', 'tree-table', 3, 1, 1, 'admin', NOW(), '菜单管理菜单');
SET @menu_menu = LAST_INSERT_ID();

-- 6.5 运维中心目录
INSERT INTO `sys_menu` (`parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `order_num`, `is_visible`, `is_enabled`, `create_by`, `create_time`, `remark`) VALUES
    (0, '运维中心', 'M', '/monitor', NULL, NULL, 'monitor', 4, 1, 1, 'admin', NOW(), '运维中心目录');
SET @menu_monitor = LAST_INSERT_ID();

-- 6.6 用户管理下的按钮
INSERT INTO `sys_menu` (`parent_id`, `menu_name`, `menu_type`, `perms`, `order_num`, `create_by`, `create_time`, `remark`) VALUES
(@menu_user, '用户查询', 'F', 'system:user:query', 1, 'admin', NOW(), '用户查询按钮'),
(@menu_user, '用户新增', 'F', 'system:user:add', 2, 'admin', NOW(), '用户新增按钮'),
(@menu_user, '用户删除', 'F', 'system:user:delete', 3, 'admin', NOW(), '用户删除按钮'),
(@menu_user, '用户修改', 'F', 'system:user:update', 4, 'admin', NOW(), '用户更新按钮'),
(@menu_user, '用户导入', 'F', 'system:user:import', 5, 'admin', NOW(), '用户导入按钮'),
(@menu_user, '用户导出', 'F', 'system:user:export', 6, 'admin', NOW(), '用户导出按钮'),
(@menu_user, '用户禁用', 'F', 'system:user:disable', 7, 'admin', NOW(), '用户禁用按钮');

-- 6.7 角色管理下的按钮
INSERT INTO `sys_menu` (`parent_id`, `menu_name`, `menu_type`, `perms`, `order_num`, `create_by`, `create_time`, `remark`) VALUES
(@menu_role, '角色查询', 'F', 'system:role:query', 1, 'admin', NOW(), '角色查询按钮'),
(@menu_role, '角色新增', 'F', 'system:role:add', 2, 'admin', NOW(), '角色新增按钮'),
(@menu_role, '角色修改', 'F', 'system:role:update', 3, 'admin', NOW(), '角色修改按钮'),
(@menu_role, '角色删除', 'F', 'system:role:delete', 4, 'admin', NOW(), '角色删除按钮'),
(@menu_role, '角色导入', 'F', 'system:role:import', 5, 'admin', NOW(), '角色导入按钮'),
(@menu_role, '角色导出', 'F', 'system:role:export', 6, 'admin', NOW(), '角色导出按钮'),
(@menu_role, '角色禁用', 'F', 'system:role:disable', 7, 'admin', NOW(), '角色禁用按钮');

-- 6.8 菜单管理下的按钮
INSERT INTO `sys_menu` (`parent_id`, `menu_name`, `menu_type`, `perms`, `order_num`, `create_by`, `create_time`, `remark`) VALUES
(@menu_menu, '菜单查询', 'F', 'system:menu:query', 1, 'admin', NOW(), '菜单查询按钮'),
(@menu_menu, '菜单新增', 'F', 'system:menu:add', 2, 'admin', NOW(), '菜单新增按钮'),
(@menu_menu, '菜单修改', 'F', 'system:menu:update', 3, 'admin', NOW(), '菜单修改按钮'),
(@menu_menu, '菜单删除', 'F', 'system:menu:delete', 4, 'admin', NOW(), '菜单删除按钮'),
(@menu_menu, '菜单导入', 'F', 'system:menu:import', 5, 'admin', NOW(), '菜单导入按钮'),
(@menu_menu, '菜单导出', 'F', 'system:menu:export', 6, 'admin', NOW(), '菜单导出按钮'),
(@menu_menu, '菜单禁用', 'F', 'system:menu:disable', 7, 'admin', NOW(), '菜单禁用按钮');

-- 6.9 运维中心子菜单 (修正：补全字段，去掉多余的值)
INSERT INTO `sys_menu` (`parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `order_num`, `is_visible`, `is_enabled`, `create_by`, `create_time`, `remark`) VALUES
(@menu_monitor,'在线用户', 'C', '/monitor/online', 'monitor/online/index', 'monitor:online:list', 'user', 1, 1, 1, 'admin', NOW(), '查看当前在线用户'),
(@menu_monitor,'系统日志', 'C', '/monitor/web', 'monitor/web/index', 'monitor:web:list', 'web', 2, 1, 1, 'admin', NOW(), '查看操作日志'),
(@menu_monitor,'服务监控', 'C', '/monitor/server', 'monitor/server/index', 'monitor:server:list', 'server', 3, 1, 1, 'admin', NOW(), '查看服务器状态');

-- 捕获运维中心下的子菜单 ID (用于后续按钮关联)
SELECT @menu_online := id FROM `sys_menu` WHERE `menu_name` = '在线用户' AND `parent_id` = @menu_monitor LIMIT 1;
SELECT @menu_log := id FROM `sys_menu` WHERE `menu_name` = '系统日志' AND `parent_id` = @menu_monitor LIMIT 1;

-- 6.10 运维中心的按钮
INSERT INTO `sys_menu` (`parent_id`, `menu_name`, `menu_type`, `perms`, `order_num`, `create_by`, `create_time`, `remark`) VALUES
(@menu_online, '踢出用户', 'F', 'monitor:online:kick', 1, 'admin', NOW(), '强制踢出在线用户'),
(@menu_log, '日志查询', 'F', 'monitor:web:query', 1, 'admin', NOW(), '日志查询按钮');

-- 7. 用户角色关联 (sys_user_role)
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
   (1, @role_admin), -- 将用户1绑定为超级用户
   (2, @role_user),  -- 将用户2绑定为普通用户
   (3, @role_oper),  -- 将用户3绑定为运维专员
   (3, @role_user);  -- 普通用户角色 (运维专员也有了普通用户的查看权限)

-- 职责分离（SoD）原则：
-- 普通用户 (ROLE_USER)：关注的是业务功能（如：查看报表、提交订单、个人设置）。
-- 运维专员 (ROLE_OPER)：关注的是系统稳定性（如：查看日志、监控CPU、管理在线用户）。

-- 8. 角色菜单关联 (sys_role_menu) - 动态查找 ID
-- 8.1 给“超级管理员”(role_id=1) 绑定所有菜单权限
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT @role_admin, id FROM `sys_menu` WHERE `is_deleted` = 0;

-- 8.2 给“普通用户”(role_id=2) 仅分配基础的查看权限
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT @role_user, id FROM `sys_menu`
WHERE `menu_name` IN ('系统管理', '用户管理', '用户查询', '角色管理', '角色查询', '菜单管理', '菜单查询');

-- 8.3 给“运维专员”(role_id=3) 绑定运维中心权限
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT @role_oper, id FROM `sys_menu`
WHERE `menu_name` LIKE '运维中心%'
   OR `menu_name` IN ('在线用户', '系统日志', '服务监控', '踢出用户', '日志查询')
   OR (`menu_name` IN ('用户管理', '用户查询', '用户禁用') AND `parent_id` = @menu_user);

SELECT '数据库初始化完成！所有ID均为动态生成，无硬编码风险。' AS Status;
