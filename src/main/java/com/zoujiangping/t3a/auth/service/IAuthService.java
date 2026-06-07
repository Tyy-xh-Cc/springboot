package com.zoujiangping.t3a.auth.service;

import com.zoujiangping.t3a.common.rest.ApiResponse;
import com.zoujiangping.t3a.system.domain.dto.EncryptedLoginQuery;
import com.zoujiangping.t3a.system.domain.dto.LoginUserDTO;
import jakarta.servlet.http.HttpServletRequest;

public interface IAuthService {

    /**
     * 用户名密码登录
     */
    ApiResponse<LoginUserDTO> login(EncryptedLoginQuery loginRequest, HttpServletRequest request);

    /**
     * 退出登录
     */
    ApiResponse<Void> logout(HttpServletRequest request);

    /**
     *  refresh token 刷新接口
     */
    ApiResponse<LoginUserDTO> refreshToken(String refreshToken);
}
