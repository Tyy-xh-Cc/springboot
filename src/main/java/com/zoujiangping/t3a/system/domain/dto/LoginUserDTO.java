package com.zoujiangping.t3a.system.domain.dto;

import com.zoujiangping.t3a.system.domain.vo.MenuTreeVO;
import lombok.Data;

import java.util.List;

/**
 * “一次登录，全盘交付”
 */
@Data
public class LoginUserDTO {
    // 访问令牌
    private String accessToken;
    // accessToken 过期时间戳（毫秒）
    private Long  accessTokenExpire;
    // refreshToken 过期时间戳（毫秒）
    private Long refreshTokenExpire;
    // 刷新令牌（双Token机制）
    private String refreshToken;

    // 用户ID
    private Long userId;
    // 用户名
    private String username;

    // 角色标识集合（用于粗粒度控制）
    private List<String> roles;
    // 权限码集合（用于按钮级细粒度控制）
    private List<String> permissions;
    // 动态菜单树（用于前端生成路由表）
    private List<MenuTreeVO> menus;
}
