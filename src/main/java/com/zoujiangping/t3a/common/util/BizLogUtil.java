package com.zoujiangping.t3a.common.util;

import com.zoujiangping.t3a.common.rest.ApiCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 业务日志工具类
 * 特点：
 * - 自动推断调用者类，无需传入 Logger
 * - 与 ApiCode 枚举无缝集成
 * - 支持带异常（Throwable）的安全日志记录
 * - 方法命名简洁：bizDebug / bizWarn / bizError
 * 使用示例：
 * <pre>
 * import static com.zoujiangping.t3a.common.util.BizLogUtil.*;
 *
 * bizWarn(ApiCode.UNDELETED_DB_DOC, path, e);
 * bizDebug(ApiCode.DELETED_DB_DOC, fileName);
 * </pre>
 */
public final class BizLogUtil {

    private BizLogUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * 获取调用 BizLogUtil 方法的业务类（跳过工具类自身）
     */
    private static Class<?> getCallerClass() {
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        // 栈帧说明：
        // [0] = Thread.getStackTrace
        // [1] = BizLogUtil.getCallerClass()
        // [2] = BizLogUtil.bizXxx()（静态方法）
        // [3] = 调用 BizLogUtil.bizXxx() 的业务类 ← 目标
        if (stack.length > 3) {
            String callerClassName = stack[3].getClassName();
            try {
                return Class.forName(callerClassName);
            } catch (ClassNotFoundException e) {
                // fallback: 使用当前工具类（理论上不会发生）
                return BizLogUtil.class;
            }
        }
        return BizLogUtil.class;
    }

    /**
     * 获取调用者的 Logger 实例
     */
    private static Logger getLogger() {
        return LoggerFactory.getLogger(getCallerClass());
    }

    // 公共 API（无 Logger 参数）
    public static void bizDebug(ApiCode code, Object param) {
        getLogger().debug("{}: {}", code.getMessage(), param);
    }

    public static void bizInfo(ApiCode code, Object param) {
        getLogger().info("{}: {}", code.getMessage(), param);
    }

    public static void bizWarn(ApiCode code, Object param) {
        getLogger().warn("{}: {}", code.getMessage(), param);
    }

    public static void bizError(ApiCode code, Object param) {
        getLogger().error("{}: {}", code.getMessage(), param);
    }

    // --- 带异常版本（关键！确保 Throwable 在最后） ---

    public static void bizWarn(ApiCode code, Object param, Throwable throwable) {
        getLogger().warn("{}: {}", code.getMessage(), param, throwable);
    }

    public static void bizError(ApiCode code, Object param, Throwable throwable) {
        getLogger().error("{}: {}", code.getMessage(), param, throwable);
    }

    // --- 无参数版本 ---
    public static void bizWarn(ApiCode code) {
        getLogger().warn(code.getMessage());
    }

    public static void bizError(ApiCode code, Throwable throwable) {
        getLogger().error(code.getMessage(), throwable);
    }
}
