package com.zoujiangping.t3a.system.domain.vo;

import com.zoujiangping.t3a.common.base.TreeNode;
import lombok.Data;
import java.util.List;

@Data
// 实现 Node 接口，泛型<Long>对应你的ID类型
public class MenuTreeVO implements TreeNode<MenuTreeVO> {
    // 菜单ID
    private Long id;
    // 父菜单ID，用于树形组装
    private Long parentId;
    // 菜单名称（如：用户管理）
    private String menuName;
    // 路由路径（如：/system/user）
    private String path;
    // 前端组件路径（如：system/user/index）
    private String component;
    // 菜单图标
    private String icon;
    // 权重/排序
    private Integer sort;
    // 是否可见 1可见 0 不可见
    private Integer visible;
    // 子菜单列表（实现树形结构的关键）
    private List<MenuTreeVO> children;
}
