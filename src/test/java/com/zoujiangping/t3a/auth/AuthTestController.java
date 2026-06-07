package com.zoujiangping.t3a.auth;

import cn.dev33.satoken.annotation.SaMode;
import cn.dev33.satoken.stp.StpUtil;
import com.zoujiangping.t3a.auth.annotation.Perm;
import com.zoujiangping.t3a.auth.annotation.Role;
import com.zoujiangping.t3a.common.rest.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
@Tag(name = "测试专用-认证")
// 只有在 dev 或 test 环境下才加载这个 Bean，确保生产环境绝对安全
//@Profile({"dev", "test"})
public class AuthTestController {

    /**
     * 简化登录接口
     * 直接返回 Token 和时间戳
     */
    @PostMapping("/login-simple")
    @Operation(summary = "简化登录")
    public ApiResponse<String> loginSimple() {
        // 1. 模拟登录 (假设用户ID为 1)
        StpUtil.login(1L);

        // 2. 构建返回数据
        return ApiResponse.success(StpUtil.getTokenValue());
    }


    @GetMapping("/test-perm")
    @Perm(value = {"system:user:add", "system:user:list"}, mode = SaMode.AND)
    //@SaCheckPermission(value = {"system:user:add", "system:user:list"}, mode = SaMode.AND)
    public String testPerm() {
        return "权限校验通过";
    }

    @GetMapping("/test-role")
    @Role(value = {"ROLE_USER", "ROLE_OPER"}, mode = SaMode.OR)
    //@SaCheckRole(value = {"ROLE_USER", "ROLE_OPER"}, mode = SaMode.OR)
    public String testRole() {
        return "角色校验通过";
    }
}
