package com.zoujiangping.t3a.common.util;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.zoujiangping.t3a.auth.annotation.Perm;
import com.zoujiangping.t3a.auth.annotation.Role;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

public class AuthUtil {

    private AuthUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static String getCurrentUsername() {
        if (!StpUtil.isLogin()) {
            return "anonymous";
        }

        try {
            Object payload = StpUtil.getTokenSession().get("jwtPayload");
            if (payload instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> userInfo = (Map<String, Object>) payload;
                String username = (String) userInfo.get("username");
                if (username != null && !username.isEmpty()) {
                    return username;
                }
            }
            return StpUtil.getLoginIdAsString();
        } catch (Exception e) {
            return StpUtil.getLoginIdAsString();
        }
    }

    /**
     * 获取当前用户角色列表
     */
    @SuppressWarnings("unchecked")
    public static List<String> getCurrentRoles() {
        try {
            if (StpUtil.isLogin()) {
                Object roles = StpUtil.getSession().get("roles");
                if (roles instanceof List) {
                    return (List<String>) roles;
                }
            }
        } catch (Exception ignored) {
        }
        return List.of();
    }

    /**
     * 获取当前用户权限列表
     */
    @SuppressWarnings("unchecked")
    public static List<String> getCurrentPermissions() {
        try {
            if (StpUtil.isLogin()) {
                Object permissions = StpUtil.getSession().get("permissions");
                if (permissions instanceof List) {
                    return (List<String>) permissions;
                }
            }
        } catch (Exception ignored) {
        }
        return List.of();
    }

    /**
     * 获取当前用户权限标识（格式：ROLE:x,x|PERM:y,y）
     */
    public static String getCurrentPermissionKeys() {
        List<String> roles = getCurrentRoles();
        List<String> permissions = getCurrentPermissions();
        if (roles.isEmpty() && permissions.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        if (!roles.isEmpty()) {
            sb.append("ROLE:").append(String.join(",", roles));
        }
        if (!permissions.isEmpty()) {
            if (sb.length() > 0)
                sb.append("|");
            sb.append("PERM:").append(String.join(",", permissions));
        }
        return sb.toString();
    }

    /**
     * 获取方法上声明的权限标识（格式：ROLE:x,x|PERM:y,y）
     * <p>
     * 只记录方法注解上声明的权限，而非用户拥有的所有权限
     * </p>
     */
    public static String getMethodPermissionKeys(Method method) {
        StringBuilder sb = new StringBuilder();

        // 读取 @Perm / @SaCheckPermission
        Perm perm = method.getAnnotation(Perm.class);
        if (perm != null && perm.value().length > 0) {
            sb.append("PERM:").append(String.join(",", perm.value()));
        } else {
            SaCheckPermission saPerm = method.getAnnotation(SaCheckPermission.class);
            if (saPerm != null && saPerm.value().length > 0) {
                sb.append("PERM:").append(String.join(",", saPerm.value()));
            }
        }

        // 读取 @Role / @SaCheckRole
        Role role = method.getAnnotation(Role.class);
        if (role != null && role.value().length > 0) {
            if (sb.length() > 0)
                sb.append("|");
            sb.append("ROLE:").append(String.join(",", role.value()));
        } else {
            SaCheckRole saRole = method.getAnnotation(SaCheckRole.class);
            if (saRole != null && saRole.value().length > 0) {
                if (sb.length() > 0)
                    sb.append("|");
                sb.append("ROLE:").append(String.join(",", saRole.value()));
            }
        }

        return sb.toString();
    }

}
