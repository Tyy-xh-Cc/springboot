package com.zoujiangping.t3a.system.controller;

import cn.dev33.satoken.annotation.SaMode;
import com.zoujiangping.t3a.auth.annotation.Audit;
import com.zoujiangping.t3a.auth.annotation.Perm;
import com.zoujiangping.t3a.auth.annotation.Role;
import com.zoujiangping.t3a.common.annotation.Log;
import com.zoujiangping.t3a.common.constant.BizConstant;
import com.zoujiangping.t3a.common.constant.BizType;
import com.zoujiangping.t3a.common.rest.ApiResponse;
import com.zoujiangping.t3a.common.util.RedisUtil;
import com.zoujiangping.t3a.system.domain.po.SysUser;
import com.zoujiangping.t3a.system.service.ISysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
@Tag(name = "用户管理")
public class TestController {

    private final ISysUserService sysUserService;

    @Audit(oper = "测试审计日志", bizType = BizType.GRANT)
    @GetMapping("/audit")
    public String testAudit() {
        return "audit test";
    }

    @Log(oper = "测试操作日志", module = "测试模块", bizType = BizType.OTHER, params = true)
    @GetMapping("/log")
    @Perm(value = "system:user:list", bizType = BizType.QUERY)
    public String testOperLog() {
        return "oper log test";
    }

    @Perm(value = "system:user:list", bizType = BizType.QUERY)
    @GetMapping("/permission")
    public String testPermission() {
        return "permission test";
    }

    @GetMapping("/test1")
    @Role(value = "ROLE_ADMIN", bizType = BizType.QUERY)
    public ApiResponse test() {
        SysUser sysUser = SysUser.of(8023L,
                "5555",
                "5555@qq.com",
                "12345678",
                true,
                false,
                "5555");

        // 1. 写入 Redis 缓存
        String redisKey = String.format(BizConstant.CACHE_KEY_LOGIN, sysUser.getId());
        RedisUtil.set(redisKey, sysUser, BizConstant.ACCESS_TOKEN_TIMEOUT);

        return ApiResponse.success();
    }

    @GetMapping("/test2")
    public ApiResponse test2() {
        Long userId = 8023L;
        String redisKey = String.format(BizConstant.CACHE_KEY_LOGIN, userId);

        // 2. 从 Redis 获取完整的用户信息
        SysUser sysUser = RedisUtil.getObject(redisKey, SysUser.class);

        return ApiResponse.success(sysUser);
    }

    @GetMapping("/test3")
    public ApiResponse test3() {
        Long userId = 8023L;
        // 3. 清理 Redis 缓存
        String redisKey = String.format(BizConstant.CACHE_KEY_LOGIN, userId);
        RedisUtil.delete(redisKey);

        return ApiResponse.success();
    }

    @GetMapping("/test4/{id}")
    public ApiResponse<SysUser> test4(@PathVariable Long id) {
        SysUser sysUser = sysUserService.selectSysUserById(id);
        return ApiResponse.success(sysUser);
    }

    @GetMapping("/getInfo")
    @Operation(summary = "查询用户信息")
    // 只有超级管理员角色才能访问
    @Perm(value = { "system:user:add", "system:user:list" }, mode = SaMode.AND)
    // @SaCheckPermission("system:user:add")
    public ApiResponse getInfo() {
        String userId = "1";
        String redisKey = BizConstant.CACHE_KEY_LOGIN + userId;

        // 2. 从 Redis 获取完整的用户信息
        SysUser sysUser = RedisUtil.getObject(redisKey, SysUser.class);

        return ApiResponse.success(sysUser);
    }
}
