package com.zoujiangping.t3a.auth.controller;

import com.zoujiangping.t3a.auth.service.IAuthService;
import com.zoujiangping.t3a.common.rest.ApiResponse;
import com.zoujiangping.t3a.system.domain.dto.EncryptedLoginQuery;
import com.zoujiangping.t3a.system.domain.dto.LoginUserDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "用户认证")
@RequiredArgsConstructor
public class AuthController {
    private final IAuthService authService;

    /**
     * 用户登录接口
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public ApiResponse<LoginUserDTO> login(@Validated @RequestBody EncryptedLoginQuery loginRequest, HttpServletRequest request) {

        return authService.login(loginRequest, request);
    }

    /**
     * 用户退出接口
     */
    @PostMapping("/logout")
    @Operation(summary = "用户退出")
    public ApiResponse<Void> logout(HttpServletRequest request) {
        return authService.logout(request);
    }

    /**
     *  刷新 Token 接口
     */
    @PostMapping("/refresh")
    @Operation(summary = "刷新Token")
    public ApiResponse<LoginUserDTO> refreshToken(@RequestBody String refreshToken) {
        return authService.refreshToken(refreshToken);
    }

}
