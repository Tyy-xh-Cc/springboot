package com.zoujiangping.t3a.auth.spi;

/**
 * 认证用户服务接口 (SPI扩展点)
 * <p>
 * 此接口定义了认证模块所需的用户查询能力，由外部业务模块实现
 * </p>
 * 业务逻辑层,服务接口/实现类、业务方法
 * 接口解耦,依赖倒置
 */
public interface IAuthSysUserService {
    /**
     * 根据用户名查询用户（包含角色和权限）
     *
     * @param username 用户名
     * @return 用户信息，不存在返回 null
     */
    IAuthSysUser loadSysUserByUsername(String username);

    /**
     * 根据用户ID查询用户（包含角色和权限）
     *
     * @param userId 用户ID
     * @return 用户信息，不存在返回 null
     */
    IAuthSysUser loadSysUserById(Long userId);
}

