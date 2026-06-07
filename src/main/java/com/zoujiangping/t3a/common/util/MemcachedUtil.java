package com.zoujiangping.t3a.common.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;
import net.spy.memcached.*;
import net.spy.memcached.internal.OperationFuture;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.*;

/**
 * Memcached 工具类（JSON 版，彻底解决 set 成功但 get 为 null 的问题）
 *
 * 1. 使用 Jackson JSON 替代 Java 原生序列化
 * 2. 显式配置超时时间
 * 3. 异步操作指定自定义线程池
 * 4. 二级缓存（Caffeine）保持不变
 */
@Slf4j
public class MemcachedUtil {

    private static volatile MemcachedClient client;

    /** Jackson JSON 序列化器（全局唯一） */
    private static final ObjectMapper objectMapper = new ObjectMapper();

    // 本地二级缓存
    private static final Cache<String, Object> localCache = Caffeine.newBuilder()
            .maximumSize(1000)
            .expireAfterWrite(5, TimeUnit.SECONDS)
            .build();

    // 自定义线程池，专门处理 Memcached 的异步回调，避免阻塞业务线程
    private static final ExecutorService asyncExecutor = new ThreadPoolExecutor(
            5, 20, 60L, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(100),
            r -> {
                Thread t = new Thread(r, "Memcached-Async-Thread");
                t.setDaemon(true);
                return t;
            });

    /**
     * 初始化 (单节点)
     */
    public static void init(String host, int port) {
        initCluster(Arrays.asList(new InetSocketAddress(host, port)));
    }

    /**
     * 初始化 (支持集群多节点)
     */
    public static void initCluster(List<InetSocketAddress> addresses) {
        if (client == null) {
            synchronized (MemcachedUtil.class) {
                if (client == null) {
                    try {
                        ConnectionFactoryBuilder builder = new ConnectionFactoryBuilder()
                                .setProtocol(ConnectionFactoryBuilder.Protocol.TEXT)
                                .setTimeoutExceptionThreshold(2000)
                                .setDaemon(true);

                        client = new MemcachedClient(builder.build(), addresses);
                        log.info("Memcached 客户端初始化成功, 节点数: {}", addresses.size());
                    } catch (IOException e) {
                        log.error("Memcached 客户端初始化失败", e);
                    }
                }
            }
        }
    }

    private static MemcachedClient getClient() {
        if (client == null) {
            throw new IllegalStateException("MemcachedClient 未初始化");
        }
        return client;
    }

    // ================== 内部 JSON 工具方法 ==================

    private static byte[] toJsonBytes(Object value) {
        try {
            return objectMapper.writeValueAsBytes(value);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Memcached JSON 序列化失败", e);
        }
    }

    private static <T> T fromJsonBytes(byte[] bytes, Class<T> clazz) {
        if (bytes == null) {
            return null;
        }
        try {
            return objectMapper.readValue(bytes, clazz);
        } catch (IOException e) {
            throw new RuntimeException("Memcached JSON 反序列化失败", e);
        }
    }

    // ================== 同步操作 ==================

    public static boolean set(String key, Object value, int expireTime) {
        try {
            // 1. 序列化为 JSON 字节数组
            byte[] bytes = toJsonBytes(value);

            // 2. 写入 Memcached
            OperationFuture<Boolean> future = getClient().set(key, expireTime, bytes);

            // 3. 等待结果
            Boolean result = future.get(1, TimeUnit.SECONDS);

            boolean success = (result != null) && result;

            if (success) {
                // 写入成功后，清除本地缓存
                localCache.invalidate(key);
            }
            return success;

        } catch (Exception e) {
            log.error("Memcached set 失败, key: {}", key, e);
            return false;
        }
    }

    public static <T> T get(String key, Class<T> clazz) {
        // 1. 查本地
        Object localValue = localCache.getIfPresent(key);
        if (localValue != null) {
            return (T) localValue;
        }

        try {
            // 2. 查远程（直接取 byte[]）
            byte[] bytes = (byte[]) getClient().get(key);

            if (bytes != null) {
                T value = fromJsonBytes(bytes, clazz);
                localCache.put(key, value);
                return value;
            }
        } catch (Exception e) {
            log.error("Memcached get 失败: {}", key, e);
        }
        return null;
    }

    public static boolean delete(String key) {
        try {
            OperationFuture<Boolean> future = getClient().delete(key);
            Boolean result = future.get(1, TimeUnit.SECONDS);
            return (result != null) && result;
        } catch (Exception e) {
            log.error("Memcached delete 失败: {}", key, e);
            return false;
        } finally {
            localCache.invalidate(key);
        }
    }

    // ================== 异步操作 ==================

    public static CompletableFuture<Boolean> setAsync(String key, Object value, int expireTime) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                byte[] bytes = toJsonBytes(value);
                OperationFuture<Boolean> future = getClient().set(key, expireTime, bytes);
                Boolean result = future.get(1, TimeUnit.SECONDS);
                return (result != null) && result;
            } catch (Exception e) {
                log.error("Memcached asyncSet 异常: {}", key, e);
                return false;
            }
        }, asyncExecutor).whenComplete((success, ex) -> {
            if (ex == null && Boolean.TRUE.equals(success)) {
                localCache.invalidate(key);
            }
        });
    }

    public static <T> CompletableFuture<T> getAsync(String key, Class<T> clazz) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                byte[] bytes = (byte[]) getClient().get(key);
                if (bytes != null) {
                    T value = fromJsonBytes(bytes, clazz);
                    localCache.put(key, value);
                    return value;
                }
                return null;
            } catch (Exception e) {
                log.error("Memcached asyncGet 异常: {}", key, e);
                return (T) localCache.getIfPresent(key);
            }
        }, asyncExecutor);
    }

    public static void shutdown() {
        if (client != null) {
            client.shutdown();
        }
        asyncExecutor.shutdown();
        log.info("Memcached 资源已释放");
    }
}
