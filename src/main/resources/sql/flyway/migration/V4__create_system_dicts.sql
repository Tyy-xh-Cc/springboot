CREATE TABLE IF NOT EXISTS sys_dict_type (
   dict_id     bigint(20) NOT NULL AUTO_INCREMENT COMMENT '字典主键',
   dict_name   varchar(100) DEFAULT '' COMMENT '字典名称',
   dict_type   varchar(100) DEFAULT '' COMMENT '字典类型（唯一标识）',
   is_enabled   tinyint(1) DEFAULT 1 COMMENT '启用状态（1已启用 0已停用）',
   is_deleted  tinyint(1)  DEFAULT 0  COMMENT '删除状态（1已删除 0未删除）',
   create_by   varchar(64) DEFAULT '' COMMENT '创建者',
   create_time datetime DEFAULT NULL COMMENT '创建时间',
   update_by   varchar(64) DEFAULT '' COMMENT '更新者',
   update_time datetime DEFAULT NULL COMMENT '更新时间',
   remark      varchar(500) DEFAULT NULL COMMENT '备注',
   PRIMARY KEY (dict_id),
   UNIQUE KEY dict_type (dict_type) -- 确保字典类型唯一
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='字典类型表';


INSERT INTO sys_dict_type(dict_name,dict_type,is_enabled,is_deleted,create_by,create_time,update_by,update_time,remark) VALUES
('用户性别', 'sys_user_sex', 1, 0,'admin', NOW(), '', NULL, '用户性别列表'),
('账户状态', 'sys_user_status', 1, 0,'admin', NOW(), '', NULL, '账户状态列表'),
('显隐状态', 'sys_show_hide', 1, 0,'admin', NOW(), '', NULL, '显隐状态列表'),
('系统开关', 'sys_enable_disable', 1, 0,'admin', NOW(), '', NULL, '系统开关列表'),
('系统是否', 'sys_yes_no', '1', 0,'admin', NOW(), '', NULL, '系统是否列表'),
('操作类型', 'sys_oper_type', '1', 0,'admin', NOW(), '', NULL, '操作类型列表'),
('操作状态', 'sys_oper_status', '1', 0,'admin', NOW(), '', NULL, '操作状态列表'),
('删除状态', 'sys_deleted_status', '1', 0,'admin', NOW(), '', NULL, '删除状态列表');

CREATE TABLE IF NOT EXISTS sys_dict_data (
  dict_code   bigint(20) NOT NULL AUTO_INCREMENT,
  dict_sort   int(4) DEFAULT 0,
  dict_label  varchar(100) DEFAULT '' COMMENT '字典标签',
  dict_value  varchar(100) DEFAULT '' COMMENT '字典键值',
  dict_type   varchar(100) DEFAULT '' COMMENT '字典类型',
  css_class   varchar(100) DEFAULT NULL,
  list_class  varchar(100) DEFAULT NULL COMMENT '表格回显样式',
  is_default  tinyint(1) DEFAULT 0 COMMENT '是否默认（0否 1是）',
  is_enabled  tinyint(1) DEFAULT 0 COMMENT '状态（1已启用 0已禁用）',
  is_deleted  tinyint(1)  DEFAULT 0  COMMENT '删除状态（1已删除 0未删除）',
  create_by   varchar(64) DEFAULT '',
  create_time datetime DEFAULT NULL,
  update_by   varchar(64) DEFAULT '',
  update_time datetime DEFAULT NULL,
  remark      varchar(500) DEFAULT NULL,
  PRIMARY KEY (dict_code)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci  COMMENT='字典数据表';

-- 1. 用户性别 (sys_user_sex)
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, is_enabled, is_deleted, create_by, create_time, remark) VALUES
(1, '男', '0', 'sys_user_sex', '', 'primary', 1, 1, 0, 'admin', NOW(), '性别男'),
(2, '女', '1', 'sys_user_sex', '', 'danger', 0, 1, 0, 'admin', NOW(), '性别女'),
(3, '未知', '2', 'sys_user_sex', '', 'info', 0, 1, 0, 'admin', NOW(), '未知');

-- 2. 账户状态 (sys_user_status)
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, is_enabled, is_deleted, create_by, create_time, remark) VALUES
(1, '正常', '1', 'sys_user_status', '', 'success', 1, 1, 0, 'admin', NOW(), '正常状态'),
(2, '停用', '0', 'sys_user_status', '', 'danger', 0, 1, 0, 'admin', NOW(), '停用状态'),
(3, '冻结', '2', 'sys_user_status', '', 'danger', 0, 1, 0, 'admin', NOW(), '停用状态');
-- 3. 菜单显隐状态 (sys_show_hide)
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, is_enabled, is_deleted, create_by, create_time, remark) VALUES
(1, '显示', '0', 'sys_show_hide', '', 'primary', 1, 1, 0, 'admin', NOW(), '显示菜单'),
(2, '隐藏', '1', 'sys_show_hide', '', 'danger', 0, 1, 0, 'admin', NOW(), '隐藏菜单');

-- 4. 系统开关 (sys_enable_disable)
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, is_enabled, is_deleted, create_by, create_time, remark) VALUES
(1, '启用', '0', 'sys_enable_disable', '', 'success', 1, 1, 0, 'admin', NOW(), '启用状态'),
(2, '停用', '1', 'sys_enable_disable', '', 'danger', 0, 1, 0, 'admin', NOW(), '停用状态');

-- 5. 系统是否 (sys_yes_no)
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, is_enabled, is_deleted, create_by, create_time, remark) VALUES
(1, '是', 'Y', 'sys_yes_no', '', 'success', 1, 1, 0, 'admin', NOW(), '系统默认是'),
(2, '否', 'N', 'sys_yes_no', '', 'danger', 0, 1, 0, 'admin', NOW(), '系统默认否');

-- 6. 操作类型 (sys_oper_type)
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, is_enabled, is_deleted, create_by, create_time, remark) VALUES
(1, '新增', '1', 'sys_oper_type', '', 'primary', 0, 1, 0, 'admin', NOW(), '新增操作'),
(2, '修改', '2', 'sys_oper_type', '', 'warning', 0, 1, 0, 'admin', NOW(), '修改操作'),
(3, '删除', '3', 'sys_oper_type', '', 'danger', 0, 1, 0, 'admin', NOW(), '删除操作'),
(4, '查询', '4', 'sys_oper_type', '', 'success', 0, 1, 0, 'admin', NOW(), '查询操作'),
(5, '授权', '5', 'sys_oper_type', '', 'danger', 0, 1, 0, 'admin', NOW(), '授权操作'),
(6, '导入', '6', 'sys_oper_type', '', 'danger', 0, 1, 0, 'admin', NOW(), '导入操作'),
(7, '导出', '7', 'sys_oper_type', '', 'danger', 0, 1, 0, 'admin', NOW(), '导出操作');

-- 7. 操作状态 (sys_oper_status)
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, is_enabled, is_deleted, create_by, create_time, remark) VALUES
(1, '成功', '0', 'sys_oper_status', '', 'success', 1, 1, 0, 'admin', NOW(), '操作成功'),
(2, '失败', '1', 'sys_oper_status', '', 'danger', 0, 1, 0, 'admin', NOW(), '操作失败'),
(3, '异常', '2', 'sys_oper_status', '', 'danger', 0, 1, 0, 'admin', NOW(), '操作异常');

-- 8. 删除状态 (sys_deleted_status)
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, is_enabled, is_deleted, create_by, create_time, remark) VALUES
(1, '未删除', '0', 'sys_deleted_status', '', 'success', 1, 1, 0, 'admin', NOW(), '未删除状态'),
(2, '已删除', '1', 'sys_deleted_status', '', 'danger', 0, 1, 0, 'admin', NOW(), '已删除状态');
