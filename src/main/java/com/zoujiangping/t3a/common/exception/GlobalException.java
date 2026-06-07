package com.zoujiangping.t3a.common.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import com.zoujiangping.t3a.common.rest.ApiCode;
import com.zoujiangping.t3a.common.rest.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Arrays;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalException {
   // 1. 业务异常（预期内的错误）
    @ExceptionHandler(BizException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusiness(BizException ex) {
        log.warn("业务异常 | code: {}, message: {}", ex.getApiCode().getCode(), ex.getMessage());
        // ✅ 完全标准化：使用 ApiCode 枚举
        ApiResponse<Void> response = ApiResponse.error(ex.getApiCode());
        return ResponseEntity.badRequest().body(response);
    }
    // 2. 请求体参数校验失败（@Valid + @RequestBody + DTO）
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining("; "));
        log.warn("请求体参数校验失败: {}", msg);
        //  最佳实践：允许 msg 动态拼接（因字段错误不可预知），但 code 必须为预定义枚举
        ApiResponse<Void> response = ApiResponse.error(ApiCode.VALIDATION_FAILED, msg);
        return ResponseEntity.badRequest().body(response);
    }
    // 3. 路径/请求参数校验失败（@PathVariable / @RequestParam + @Valid）
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraint(ConstraintViolationException ex) {
        String msg = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; "));
        log.warn("路径/请求参数校验失败: {}", msg);
        //  最佳实践：动态消息用于路径参数校验
        ApiResponse<Void> response = ApiResponse.error(ApiCode.CONSTRAINT_VIOLATION, msg);
        return ResponseEntity.badRequest().body(response);
    }

    // 4. 参数类型不匹配（如：Long字段传了字符串 "abc"）
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String msg = String.format("参数 '%s' 类型错误，应为 %s", ex.getName(), ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "指定类型");
        log.warn("参数类型错误: {}", msg);
        // 使用通用的参数错误码，或者你可以新增一个 TYPE_MISMATCH 枚举
        ApiResponse<Void> response = ApiResponse.error(ApiCode.PARAM_SERIAL_ERROR, msg);
        return ResponseEntity.badRequest().body(response);
    }

    // 5. JSON 解析失败（如格式错误、字段未加引号等）
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        // 提取关键错误信息（避免日志过长），但不返回给前端
        String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
        log.warn("非法 JSON 请求: {}", msg != null ? msg.substring(0, Math.min(200, msg.length())) : "无详情");

        // 返回标准化错误：INVALID_JSON + 错误信息
        ApiResponse<Void> response = ApiResponse.error(ApiCode.INVALID_JSON,msg);
        return ResponseEntity.badRequest().body(response);
    }

     // 6. 不支持的请求方法
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex) {

        ApiCode errorCode = ApiCode.REQUEST_METHOD_NOT_ALLOWED;

        String message = errorCode.getMessage() + "！请使用 " +
                String.join(", ", ex.getSupportedMethods()) +
                " 访问此接口。";

        log.warn("请求方法不支持 | 支持的方法: {}, 实际方法: {}",
                Arrays.toString(ex.getSupportedMethods()),
                ex.getMethod());

        ApiResponse<Void> response = ApiResponse.error(errorCode,message);
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(response);
    }

    // 7. 处理安全模块自定义异常
    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<ApiResponse<Void>> handleSecurity(SecurityException ex) {
        log.warn("安全校验异常: {}", ex.getMessage());

        // 注意：这里直接使用 ex.getApiCode() 获取拦截器里传入的错误码
        ApiResponse<Void> response = ApiResponse.error(ex.getApiCode());

        // HTTP 状态码直接取自枚举
        return ResponseEntity.status(ex.getApiCode().getHttpStatus()).body(response);
    }

    // 8. 兜底：未预期的系统异常
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleSystem(Exception ex) {
        // ⚠️ 不记录 ex.getMessage() 到响应（防信息泄露）
        // 完整堆栈仅记录，不返回
        log.error("系统异常:", ex);
        ApiResponse<Void> response = ApiResponse.error(ApiCode.INTERNAL_ERROR);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    // ==================== Sa-Token 异常处理 ====================
    /**
     * 1. Sa-Token 认证与授权异常, 处理 Sa-Token 未登录异常
     * 场景：未提供 Token、Token 无效、Token 过期、被踢下线等
     */
    @ExceptionHandler(NotLoginException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotLoginException(NotLoginException ex, HttpServletRequest request) {

        String uri = request.getRequestURI();
        String method = request.getMethod();
        String token = request.getHeader("Authorization");
        String type = ex.getType();

        // 根据 Sa-Token 类型映射到具体的 ApiCode
        ApiCode apiCode = switch (type) {
            case NotLoginException.TOKEN_TIMEOUT -> ApiCode.TOKEN_EXPIRED;
            case NotLoginException.INVALID_TOKEN -> ApiCode.TOKEN_INVALID;
            case NotLoginException.BE_REPLACED -> ApiCode.TOKEN_BE_REPLACE;
            case NotLoginException.KICK_OUT -> ApiCode.TOKEN_KICK_OUT;
            default -> ApiCode.UNAUTHORIZED;
        };

        log.warn("Sa-Token 认证失败: {}", apiCode.getMessage());

        log.error("用户未登录拦截详情:");
        log.error("   URI: {}", uri);
        log.error("   Method: {}", method);
        log.error("   Token: {}", token);
        log.error("   NotLoginException: {}", ex.getMessage());

        ApiResponse<Void> response = ApiResponse.error(apiCode);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    /**
     * 2. Sa-Token 认证与授权异常, 处理 Sa-Token 角色不足异常
     * 场景：用户没有指定角色（已登录但角色不够）
     */
    @ExceptionHandler(NotRoleException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotRoleException(NotRoleException ex) {
        log.warn("用户缺少角色: {}", ex.getRole());
        ApiCode code = ApiCode.NO_PERMS_ACCESS;
        ApiResponse<Void> response = ApiResponse.error(code, "缺少角色：" + ex.getRole());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    /**
     * 3. Sa-Token 认证与授权异常,处理 Sa-Token 权限不足异常
     * 场景：用户没有指定权限（已登录但权限不够）
     */
    @ExceptionHandler(NotPermissionException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotPermissionException(NotPermissionException ex) {
        log.warn("用户缺少权限: {}", ex.getPermission());
        ApiCode code = ApiCode.NO_PERMS_ACCESS;
        ApiResponse<Void> response = ApiResponse.error(code);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }
}
