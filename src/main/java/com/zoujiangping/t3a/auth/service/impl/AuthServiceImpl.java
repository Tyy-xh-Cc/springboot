package com.zoujiangping.t3a.auth.service.impl;

import cn.dev33.satoken.jwt.SaJwtUtil;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.jwt.JWT;
import com.anji.captcha.model.common.ResponseModel;
import com.anji.captcha.model.vo.CaptchaVO;
import com.anji.captcha.service.CaptchaService;
import com.zoujiangping.t3a.auth.service.IAuthService;
import com.zoujiangping.t3a.auth.service.ISysLoginLogService;
import com.zoujiangping.t3a.auth.spi.IAuthSysUser;
import com.zoujiangping.t3a.auth.spi.IAuthSysUserService;
import com.zoujiangping.t3a.common.constant.BizConstant;
import com.zoujiangping.t3a.common.constant.CryptoConstant;

import com.zoujiangping.t3a.common.exception.BizException;
import com.zoujiangping.t3a.common.rest.ApiCode;
import com.zoujiangping.t3a.common.rest.ApiResponse;
import com.zoujiangping.t3a.common.util.AuthUtil;
import com.zoujiangping.t3a.common.util.DecryptUtil;
import com.zoujiangping.t3a.common.util.WebUtil;
import com.zoujiangping.t3a.common.util.JsonUtil;
import com.zoujiangping.t3a.common.util.RedisUtil;
import com.zoujiangping.t3a.system.domain.dto.EncryptedLoginQuery;
import com.zoujiangping.t3a.system.domain.dto.LoginUserDTO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证服务实现类
 * 负责处理登录、刷新Token、登出等核心认证逻辑
 * 单一职责原则：每个私有方法只负责一个明确的功能，使主流程更加清晰。
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    // SPI服务
    private final IAuthSysUserService authSysUserService;
    private final PasswordEncoder passwordEncoder;
    private final CaptchaService captchaService;
    private final ISysLoginLogService loginLogService;

    /**
     * 用户名密码登录接口
     *
     * @param loginRequest 加密的登录请求对象
     * @param request      HTTP请求对象
     * @return ApiResponse<LoginUserDTO> 包含 Token 和用户信息的响应
     */
    @Override
    public ApiResponse<LoginUserDTO> login(EncryptedLoginQuery loginRequest, HttpServletRequest request) {
        // 1. 直接从 HttpServletRequest 获取请求信息（避免从 RequestContextHolder 获取可能为空）
        String ip = WebUtil.getClientIp(request);
        String location = WebUtil.resolveLocation(ip);
        
        // 解析 User-Agent
        String userAgent = request.getHeader("User-Agent");
        WebUtil.UserAgentInfo uaInfo = WebUtil.parseUserAgent(userAgent);
        
        String username = null;

        try {
            // 2. 解密请求数据，获取明文信息
            Map<String, String> userInfo = decryptLoginRequest(loginRequest);
            username = userInfo.get("username");
            String password = userInfo.get("password");
            String captchaVerification = userInfo.get("captchaVerification");
            boolean rememberMe = Boolean.parseBoolean(userInfo.getOrDefault("rememberMe", "false"));

            // 3. 验证图形验证码
            checkCaptcha(captchaVerification);

            // 4. 校验用户身份（存在性、密码正确性、启用状态）
            IAuthSysUser authSysUser = validateUserAndCredentials(username, password);

            // 5. 记录登录成功日志
            loginLogService.recordLoginSuccess(
                    authSysUser.getId(),
                    authSysUser.getUsername(),
                    ip,
                    location,
                    uaInfo.getBrowser(),
                    uaInfo.getOs()
            );

            // 6. 处理登录成功后的逻辑（生成Token、设置会话）
            return processLoginSuccess(authSysUser, rememberMe);

        } catch (BizException e) {
            // 登录失败 → 记录失败日志
            loginLogService.recordLoginFailure(
                    username != null ? username : "unknown",
                    ip,
                    location,
                    uaInfo.getBrowser(),
                    uaInfo.getOs(),
                    e.getMessage()
            );
            throw e;
        }
    }

    /**
     * 刷新访问令牌 (Refresh Token)
     *
     * @param refreshToken 有效的刷新令牌
     * @return ApiResponse<LoginUserDTO> 返回新的访问令牌和刷新令牌
     */
    @Override
    public ApiResponse<LoginUserDTO> refreshToken(String refreshToken) {
        try {
            // 1. 核心变更：将复杂的校验逻辑抽离，只返回有效的用户对象
            // 这一步会验证 Token 签名、Redis 映射以及用户状态
            IAuthSysUser authSysUser = validateRefreshToken(refreshToken);

            // 2. 解析出用户的登录偏好 (RememberMe)
            boolean rememberMe = extractRememberMeFromToken(refreshToken);

            // 3. 复用登录成功逻辑，生成新的 Token 对
            return processLoginSuccess(authSysUser, rememberMe);

        } catch (Exception e) {
            // 捕获所有异常，统一返回未授权错误
            throw new BizException(ApiCode.EXPIRED_UNAUTHORIZED);
        }
    }

    /**
     * 用户登出
     *
     * @param request HTTP 请求 (虽然 SaToken 能自动获取，但保留参数符合接口规范)
     * @return 响应结果
     */
    @Override
    public ApiResponse<Void> logout(HttpServletRequest request) {
        // 1. 获取当前登录的用户ID (如果未登录，getLoginIdAsLong 会抛出异常或被框架拦截)
        String token = request.getHeader(BizConstant.TOKEN_NAME);
        if (token == null || token.isEmpty()) {
            return ApiResponse.error(ApiCode.UNAUTHORIZED);
        }
        long userId = StpUtil.getLoginIdAsLong();
        
        // 2. 在登出前获取用户名（因为登出后会话会被清除）
        String username = AuthUtil.getCurrentUsername();
        
        // 3. 直接从 HttpServletRequest 获取请求信息（避免从 RequestContextHolder 获取可能为空）
        String ip = WebUtil.getClientIp(request);
        String location = WebUtil.resolveLocation(ip);

        // 4. 清除 Redis 中存储的 Refresh Token，防止被再次使用
        String redisKey = BizConstant.REFRESH_TOKEN_REDIS_KEY_PREFIX + userId;
        String refreshToken = (String) RedisUtil.get(redisKey);
        if (refreshToken != null) {
            // 删除 userId -> refreshToken 映射
            RedisUtil.delete(redisKey);
            // 删除 refreshToken -> userId 映射
            RedisUtil.delete(BizConstant.REFRESH_TOKEN_REVERSE_KEY_PREFIX + refreshToken);
        }

        // 5. 调用 Sa-Token 原生登出，清除 Access Token 和 Session 信息
        StpUtil.logout();

        // 6. 记录登出日志（必须在登出前获取用户名和请求信息）
        loginLogService.recordLogout(
                userId,
                username,
                ip,
                location
        );

        return ApiResponse.success();
    }

    // 私有辅助方法：业务逻辑处理
    /**
     * 处理登录/刷新成功的通用逻辑
     * 设置会话数据、生成 JWT Payload、更新 Redis 中的 RefreshToken
     *
     * @param authSysUser    认证用户实体
     * @param rememberMe 是否记住我
     * @return ApiResponse<LoginUserDTO>
     */
    private ApiResponse<LoginUserDTO> processLoginSuccess(IAuthSysUser authSysUser, Boolean rememberMe) {
        // 1. Access Token 始终固定 30 分钟
        long accessTokenTimeout = BizConstant.ACCESS_TOKEN_TIMEOUT;
        // 2. Refresh Token 根据是否记住我来设置
        long refreshTokenTimeout = rememberMe ? BizConstant.REFRESH_TOKEN_TIMEOUT : BizConstant.ACCESS_TOKEN_TIMEOUT;

        // 3. 执行 Sa-Token 登录，生成 Access Token
        StpUtil.login(authSysUser.getId(), BizConstant.LOGIN_ACCOUNT_TYPE);

        // 4. 设置 Session 数据 (权限、角色、JWT 载荷) - 使用 Access Token 的超时
        setupUserSessionData(authSysUser, rememberMe, accessTokenTimeout);

        // 5. 生成新的 Refresh Token - 使用 Refresh Token 的超时
        String newRefreshToken = generateRefreshToken(authSysUser.getId(), rememberMe, refreshTokenTimeout);

        // 6. 更新 Redis 存储 (旧 Token 会被覆盖)
        storeRefreshTokenInRedis(authSysUser.getId(), newRefreshToken, refreshTokenTimeout);

        // 7. 组装返回结果 - 使用两个不同的超时时间
        LoginUserDTO result = buildLoginUserDTO(authSysUser, newRefreshToken, accessTokenTimeout, refreshTokenTimeout);
        return ApiResponse.success(result);
    }

    /**
     * 专门用于校验 Refresh Token 的合法性
     *
     * @param refreshToken 前端传来的 Refresh Token
     * @return 校验通过的用户实体
     */
    private IAuthSysUser validateRefreshToken(String refreshToken) {
        // 1. 解析 JWT，验证签名
        JWT jwt = SaJwtUtil.parseToken(refreshToken, BizConstant.LOGIN_ACCOUNT_TYPE, CryptoConstant.RSA_PRIVATE_KEY_S,
                false);
        Long userId = Long.parseLong(String.valueOf(jwt.getPayload("uid")));

        // 2. 双重校验：检查 Redis 中存储的 Token 是否与传入的一致 (防止 Token 被盗用或已登出)
        String redisKey = BizConstant.REFRESH_TOKEN_REDIS_KEY_PREFIX + userId;
        String storedToken = (String) RedisUtil.get(redisKey);
        if (!refreshToken.equals(storedToken)) {
            throw new BizException(ApiCode.CREDENTIALS_INVALID);
        }

        // 3. 获取用户信息并校验状态
        IAuthSysUser authSysUser = authSysUserService.loadSysUserById(userId);
        if (authSysUser == null || !authSysUser.getIsEnabled()) {
            throw new BizException(ApiCode.USER_NOT_FOUND_OR_DISABLED);
        }

        return authSysUser;
    }

    /**
     * 从 Refresh Token 中提取 RememberMe 状态
     *
     * @param refreshToken Refresh Token 字符串
     * @return boolean
     */
    private boolean extractRememberMeFromToken(String refreshToken) {
        JWT jwt = SaJwtUtil.parseToken(refreshToken, BizConstant.LOGIN_ACCOUNT_TYPE, CryptoConstant.RSA_PRIVATE_KEY_S,
                false);
        return Boolean.parseBoolean(String.valueOf(jwt.getPayload("rememberMe")));
    }

    // 私有辅助方法：数据组装与存储
    /**
     * 设置用户会话数据 (JWT Payload 和 Session Attributes)
     */
    private void setupUserSessionData(IAuthSysUser authSysUser, Boolean rememberMe, long timeout) {
        // 1. 设置 JWT Payload
        Map<String, Object> payload = new HashMap<>();
        payload.put("uid", authSysUser.getId());
        payload.put("username", authSysUser.getUsername());
        payload.put("loginTime", System.currentTimeMillis());
        payload.put("rememberMe", rememberMe);
        StpUtil.getTokenSession().set("jwtPayload", payload);

        // 2. 更新 Session 超时时间
        StpUtil.getSession().updateTimeout(timeout * 1000);

        // 3. 存储权限角色信息 (防止 Null 指针)
        // 从 Session 中取出时，Sa-Token 底层会使用Jackson 自动把它反序列化回 List<String>
        // 如果用户没有任何角色或权限，存入空列表，防止 Redis 报 NullPointerException
        // 这里的 getList() 是 Lombok 生成的，如果字段是 null，就返回一个新的空列表
        // 将权限数据存入 Sa-Token Session (如果前端不存localStorage，依赖后端Session校验)
        // 注意：菜单通常不需要存入 Session，因为数据量较大，前端拿到后一般存入 Vuex/Pinia 即可。
        StpUtil.getSession().set("roles", CollUtil.emptyIfNull(authSysUser.getRoles()));
        StpUtil.getSession().set("permissions", CollUtil.emptyIfNull(authSysUser.getPermissions()));
    }

    /**
     * 生成 Refresh Token
     */
    private String generateRefreshToken(Long userId, Boolean rememberMe, long timeout) {
        Map<String, Object> refreshPayload = new HashMap<>();
        refreshPayload.put("uid", userId);
        refreshPayload.put("rememberMe", rememberMe);
        refreshPayload.put("expireTime", System.currentTimeMillis() + timeout * 1000);
        refreshPayload.put("loginType", BizConstant.LOGIN_ACCOUNT_TYPE);
        return SaJwtUtil.createToken(refreshPayload, CryptoConstant.RSA_PRIVATE_KEY_S);
    }

    /**
     * 存储 Refresh Token 到 Redis (双向映射)
     */
    private void storeRefreshTokenInRedis(Long userId, String refreshToken, long timeout) {
        String key = BizConstant.REFRESH_TOKEN_REDIS_KEY_PREFIX + userId;
        RedisUtil.set(key, refreshToken, timeout);
        // 反向索引，用于根据 Token 快速删除 (登出时)
        RedisUtil.set(BizConstant.REFRESH_TOKEN_REVERSE_KEY_PREFIX + refreshToken, String.valueOf(userId), timeout);
    }

    /**
     * 组装返回给前端的用户数据 DTO
     */
    private LoginUserDTO buildLoginUserDTO(IAuthSysUser authSysUser, String refreshToken, long accessTokenTimeout,
            long refreshTokenTimeout) {
        LoginUserDTO result = new LoginUserDTO();
        // Sa-Token 当前的 Token
        result.setAccessToken(StpUtil.getTokenValue());
        result.setRefreshToken(refreshToken);

        // 设置过期时间戳（当前时间 + 超时秒数 * 1000）
        long currentTime = System.currentTimeMillis();
        result.setAccessTokenExpire(currentTime + accessTokenTimeout * 1000);
        result.setRefreshTokenExpire(currentTime + refreshTokenTimeout * 1000);

        result.setUserId(authSysUser.getId());
        result.setUsername(authSysUser.getUsername());
        result.setRoles(authSysUser.getRoles());
        result.setPermissions(authSysUser.getPermissions());
        result.setMenus(authSysUser.getMenus());
        return result;
    }

    /**
     * 验证极验验证码
     * 前端取（获取）：页面加载或点击验证时，前端调用后端的“获取验证码”接口，后端返回一张带有缺口的底图和对应的 token。
     * 前端滑（交互）：用户在滑块上完成拼图。
     * 前端查（校验）：前端将滑动轨迹、坐标等加密信息连同第一步拿到的 token，一起传给后端的“校验验证码”接口。
     * 后端验（确认）：后端确认无误后，前端才允许发起真正的“账号密码登录”。
     */
    private void checkCaptcha(String captchaVerification) {
        CaptchaVO captchaVO = new CaptchaVO();
        captchaVO.setCaptchaType(BizConstant.CAPTCHA_TYPE);
        captchaVO.setCaptchaVerification(captchaVerification);
        ResponseModel result = captchaService.verification(captchaVO);
        if (!result.isSuccess()) {
            throw new BizException(ApiCode.CAPTCHA_AUTH_FAILED, result.getRepMsg());
        }
    }

    /**
     * 解密登录请求数据 (RSA + AES)
     */
    private Map<String, String> decryptLoginRequest(EncryptedLoginQuery loginRequest) {
        System.out.println("1--->Key：" + loginRequest.getKey());
        System.out.println("2--->Data:" + loginRequest.getData());
        String plainJson = DecryptUtil.decrypt(
                CryptoConstant.RSA_PRIVATE_KEY_S,
                loginRequest.getKey(),
                CryptoConstant.BASE64_IV,
                loginRequest.getData());
        return JsonUtil.toMap(plainJson);
    }

    /**
     * 校验用户名和密码
     */
    private IAuthSysUser validateUserAndCredentials(String username, String password) {
        IAuthSysUser authSysUser = authSysUserService.loadSysUserByUsername(username);
        if (authSysUser == null) {
            throw new BizException(ApiCode.LOGIN_FAILED);
        }
        if (!passwordEncoder.matches(password, authSysUser.getPassword())) {
            throw new BizException(ApiCode.LOGIN_FAILED);
        }
        if (!authSysUser.getIsEnabled()) {
            throw new BizException(ApiCode.FORBIDDEN);
        }
        return authSysUser;
    }
}
