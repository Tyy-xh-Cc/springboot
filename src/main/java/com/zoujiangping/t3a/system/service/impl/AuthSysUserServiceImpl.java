package com.zoujiangping.t3a.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zoujiangping.t3a.auth.spi.IAuthSysUser;
import com.zoujiangping.t3a.auth.spi.IAuthSysUserService;
import com.zoujiangping.t3a.common.util.TreeUtil;
import com.zoujiangping.t3a.system.domain.po.SysUser;
import com.zoujiangping.t3a.system.domain.vo.MenuTreeVO;
import com.zoujiangping.t3a.system.mapper.ISysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 认证用户服务,SPI实现
 */
@Service
@RequiredArgsConstructor
public class AuthSysUserServiceImpl implements IAuthSysUserService {

    private final ISysUserMapper sysUserMapper;

    @Override
    public IAuthSysUser loadSysUserByUsername(String username) {
        SysUser sysUser = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        return populateUserInfo(sysUser);
    }

    @Override
    public IAuthSysUser loadSysUserById(Long userId) {
        SysUser sysUser = sysUserMapper.selectById(userId);
        return populateUserInfo(sysUser);
    }

    /**
     * 填充用户的角色、权限、菜单信息
     */
    private IAuthSysUser populateUserInfo(SysUser sysUser) {
        if (sysUser == null) {
            return null;
        }

        Long userId = sysUser.getId();

        // 2. 查询角色 (基于中间表sys_user_role -> sys_role )
        List<String> roles = sysUserMapper.selectRoleCodesByUserId(sysUser.getId());
        sysUser.setRoles(roles);
        // 3. 查询权限 (基于中间表 sys_user_role -> sys_role_menu -> sys_menu )
        List<String> perms = sysUserMapper.selectPermsByUserId(sysUser.getId());
        sysUser.setPermissions(perms);
        // 添加日志验证
        System.out.println(">>> 用户 [" + sysUser.getUsername() + "] 的角色: " + roles);
        System.out.println(">>> 用户 [" + sysUser.getUsername() + "] 的权限: " + perms);

        sysUser.setRoles(roles);
        sysUser.setPermissions(perms);
        // 4. 查询并组装菜单树
        List<MenuTreeVO> menuList = sysUserMapper.selectMenuTreeByUserId(userId);
        // 使用工具类将平铺的列表组装成树形结构 (顶级节点 parentId = 0)
        sysUser.setMenus(TreeUtil.buildTree(menuList, 0L));

        return sysUser;
    }
}
