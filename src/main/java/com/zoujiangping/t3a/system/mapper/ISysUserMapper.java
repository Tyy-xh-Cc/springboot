package com.zoujiangping.t3a.system.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zoujiangping.t3a.system.domain.po.SysUser;
import com.zoujiangping.t3a.system.domain.vo.MenuTreeVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ISysUserMapper extends BaseMapper<SysUser> {
    void batchInsert(List<SysUser> userList);
    /**
     * 根据用户ID查询拥有的角色标识 (role_code)
     * 利用中间表 sys_user_role 和 sys_role 进行关联
     */
    //@Select("""
    //    SELECT r.role_code
    //    FROM sys_role r
    //    INNER JOIN sys_user_role ur ON r.id = ur.role_id
    //    WHERE ur.user_id = #{userId}
    //    AND r.is_deleted = 0
    //    AND r.is_enabled = 1
    //""")
    List<String> selectRoleCodesByUserId(Long userId);

    /**
     * 根据用户ID查询拥有的权限标识 (perms)
     * 利用中间表 sys_user_role -> sys_role_menu -> sys_menu 进行关联
     */
    //@Select("""
    //    SELECT DISTINCT m.perms
    //    FROM sys_menu m
    //    INNER JOIN sys_role_menu rm ON m.id = rm.menu_id
    //    INNER JOIN sys_user_role ur ON rm.role_id = ur.role_id
    //    WHERE ur.user_id = #{userId}
    //    AND m.is_deleted = 0
    //    AND m.is_enabled = 1
    //    AND m.perms IS NOT NULL
    //    AND m.perms != ''
    //""")
    List<String> selectPermsByUserId(Long userId);


    /**
     * 根据用户ID查询拥有的菜单列表 (树形结构数据)
     * 关联表：sys_user_role -> sys_role_menu -> sys_menu
     * 这里查询的是所有菜单基础信息，前端会根据 parent_id 组装成树
     */
    List<MenuTreeVO> selectMenuTreeByUserId(Long userId);
}
