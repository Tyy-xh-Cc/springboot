package com.zoujiangping.t3a.auth.spi;

import com.zoujiangping.t3a.system.domain.vo.MenuTreeVO;

import java.util.List;

/**
 * 认证专用接口 (SPI扩展点)
 * 数据模型层,数据模型接口，不是服务
 *  实体类、接口定义、值对象
 *  <p>
 *  此接口定义了认证模块所需的用户信息，由外部业务模块实现（如 system 模块）
 *  </p>
 */
public interface IAuthSysUser {
    /**
     * 获取用户ID
     */
    Long getId();

    /**
     * 获取用户名
     */
    String getUsername();

    /**
     * 获取加密后的密码
     */
    String getPassword();

    /**
     * 是否启用
     */
    Boolean getIsEnabled();

    /**
     * 获取角色列表
     */
    List<String> getRoles();

    /**
     * 获取权限列表
     */
    List<String> getPermissions();

    /**
     * 获取用户的菜单树 (对应前端路由)
     */
    List<MenuTreeVO> getMenus();
}
