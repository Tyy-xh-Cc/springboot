package com.zoujiangping.t3a.common.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zoujiangping.t3a.common.exception.BizException;
import com.zoujiangping.t3a.common.rest.ApiCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Redis 工具类 (静态调用版)
 * 说明：依赖 RedisConfig 中的配置，提供静态方法调用，无需在业务层注入
 */
@Component
public class RedisUtil {

    // ObjectMapper 是线程安全的，可以被定义为 static 全局共享
    private static final ObjectMapper objectMapper = new ObjectMapper();

    // 静态变量，用于存储 Spring 容器注入的 Bean
    private static RedisTemplate<String, Object> redisTemplate;

    // 通过 setter 注入（或者构造器），并赋值给静态变量
    @Autowired
    public void setRedisTemplate(RedisTemplate<String, Object> redisTemplate) {
        RedisUtil.redisTemplate = redisTemplate;
    }

    // ==================== 通用操作 ====================

    /**
     * 设置过期时间
     */
    public static boolean expire(String key, long time) {
        try {
            if (time > 0) {
                redisTemplate.expire(key, time, TimeUnit.SECONDS);
            }
            return true;
        } catch (Exception e) {
            throw new BizException(ApiCode.REDIS_EXPIRE_ERROR);
        }
    }

    /**
     * 获取过期时间
     */
    public static long getExpire(String key) {
        try {
            return redisTemplate.getExpire(key, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new BizException(ApiCode.REDIS_GET_EXPIRE_ERROR);
        }
    }

    /**
     * 判断Key是否存在
     */
    public static boolean hasKey(String key) {
        try {
            return redisTemplate.hasKey(key);
        } catch (Exception e) {
            throw new BizException(ApiCode.REDIS_HAS_KEY_ERROR);
        }
    }

    /**
     * 删除指定的Key
     */
    public static boolean delete(String... key) {
        try {
            if (key != null && key.length > 0) {
                if (key.length == 1) {
                    redisTemplate.delete(key[0]);
                } else {
                    redisTemplate.delete(Arrays.asList(key));
                }
                return true;
            }
            return false;
        } catch (Exception e) {
            throw new BizException(ApiCode.REDIS_DEL_KEY_ERROR);
        }
    }

    // ==================== String 相关 ====================

    /**
     * 普通缓存获取
     */
    public static Object get(String key) {
        try {
            return key == null ? null : redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            throw new BizException(ApiCode.REDIS_GET_CACHE_ERROR);
        }
    }

    /**
     *  泛型安全获取方法（解决类型转换问题）
     */
    public static <T> T getObject(String key, Class<T> clazz) {
        Object obj = get(key);
        if (obj == null) {
            return null;
        }

        // 1. 类型直接匹配（例如存的是 String 或 已经是目标类型）
        if (clazz.isInstance(obj)) {
            return clazz.cast(obj);
        }

        // 2. 处理 Jackson 默认反序列化产生的 LinkedHashMap
        // 当 RedisTemplate 使用 Jackson2JsonRedisSerializer 且未指定具体泛型时，
        // 读取出来的对象通常是 LinkedHashMap。
        // 此时不能直接强转，需要重新序列化为 JSON 字符串，再反序列化为目标对象。
        try {
            // 将 LinkedHashMap 转为 JSON 字符串
            String json = objectMapper.writeValueAsString(obj);
            // 再转为目标对象
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Jackson 转换对象失败: " + clazz.getName(), e);
        }
    }

    /**
     * 普通缓存放入
     */
    public static boolean set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
            return true;
        } catch (Exception e) {
            throw new BizException(ApiCode.REDIS_SET_CACHE_ERROR);
        }
    }

    /**
     * 普通缓存放入并设置时间
     */
    public static boolean set(String key, Object value, long time) {
        try {
            if (time > 0) {
                redisTemplate.opsForValue().set(key, value, time, TimeUnit.SECONDS);
            } else {
                set(key, value);
            }
            return true;
        } catch (Exception e) {
            throw new BizException(ApiCode.REDIS_SET_CACHE_ERROR);
        }
    }

    /**
     * 递增
     */
    public static long increment(String key, long delta) {
        try {
            if (delta < 0) {
                throw new BizException(ApiCode.VALIDATION_FAILED, "递增因子必须大于0");
            }
            Long result = redisTemplate.opsForValue().increment(key, delta);
            return result == null ? 0L : result;
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException(ApiCode.REDIS_INCREMENT_ERROR);
        }
    }

    // ==================== Hash 相关 ====================

    /**
     * HashGet - 获取存储在哈希表中指定字段的值
     */
    public static Object hGet(String key, String field) {
        try {
            return redisTemplate.opsForHash().get(key, field);
        } catch (Exception e) {
            throw new BizException(ApiCode.REDIS_HASH_GET_ERROR);
        }
    }

    /**
     * HashSet - 将哈希表中的字段设置为指定的值
     */
    public static boolean hSet(String key, String field, Object value) {
        try {
            redisTemplate.opsForHash().put(key, field, value);
            return true;
        } catch (Exception e) {
            throw new BizException(ApiCode.REDIS_HASH_SET_ERROR);
        }
    }

    /**
     * 获取 key 对应的所有键值对
     */
    public static List<Object> hValues(String key) {
        return redisTemplate.opsForHash().values(key);
    }

    // ==================== List 相关 ====================

    /**
     * 将值放入列表左侧 (头部)
     */
    public static long lLeftPush(String key, Object value) {
        return Optional.ofNullable(redisTemplate.opsForList().leftPush(key, value)).orElse(0L);
    }

    /**
     * 将值放入列表右侧 (尾部) - 常用于消息队列的生产者
     */
    public static long lRightPush(String key, Object value) {
        return Optional.ofNullable(redisTemplate.opsForList().rightPush(key, value)).orElse(0L);
    }

    /**
     * 从列表左侧弹出元素 - 常用于消息队列的消费者
     */
    public static Object lLeftPop(String key) {
        return redisTemplate.opsForList().leftPop(key);
    }

    /**
     * 获取列表指定范围内的元素 (start=0, end=-1 代表获取所有)
     */
    public static List<Object> lRange(String key, long start, long end) {
        return redisTemplate.opsForList().range(key, start, end);
    }

    /**
     * 获取列表长度 (空指针拆箱风险)
     */
    public static long lSize(String key) {
        return Optional.ofNullable(redisTemplate.opsForList().size(key)).orElse(0L);
    }

    /**
     * 通过索引获取列表中的元素
     */
    public static Object lIndex(String key, long index) {
        return redisTemplate.opsForList().index(key, index);
    }

    /**
     * 移除列表中指定数量的匹配值 (count>0从头删, count<0从尾删, count=0删所有)
     */
    public static long lRemove(String key, long count, Object value) {
        return Optional.ofNullable(redisTemplate.opsForList().remove(key, count, value)).orElse(0L);
    }

    // ==================== Set 相关 ====================

    /**
     * 向集合添加一个或多个成员
     */
    public static long sAdd(String key, Object... values) {
        return Optional.ofNullable(redisTemplate.opsForSet().add(key, values)).orElse(0L);
    }

    /**
     * 获取集合的所有成员
     */
    public static Set<Object> sMembers(String key) {
        return redisTemplate.opsForSet().members(key);
    }

    /**
     * 判断 value 是否是集合的成员
     */
    public static boolean sIsMember(String key, Object value) {
        Boolean result = redisTemplate.opsForSet().isMember(key, value);
        return result != null && result;
    }

    /**
     * 获取集合的大小 (优化空指针拆箱风险)
     */
    public static long sSize(String key) {
        return Optional.ofNullable(redisTemplate.opsForSet().size(key)).orElse(0L);
    }

    /**
     * 随机弹出一个成员
     */
    public static Object sPop(String key) {
        return redisTemplate.opsForSet().pop(key);
    }

    /**
     * 移除集合中一个或多个成员 (修复拆箱空指针风险)
     */
    public static long sRemove(String key, Object... values) {
        return Optional.ofNullable(redisTemplate.opsForSet().remove(key, values)).orElse(0L);
    }

    // ==================== ZSet 有序集合操作封装 (常用于排行榜) ====================

    /**
     * 添加元素到有序集合
     * @param score 分数/权重，用于排序
     */
    public static boolean zAdd(String key, Object value, double score) {
        return Boolean.TRUE.equals(redisTemplate.opsForZSet().add(key, value, score));
    }

    /**
     * 增加元素的分数 (如果元素不存在会自动创建) - 核心用于实时排行加分
     */
    public static Double zIncrementScore(String key, Object value, double delta) {
        return redisTemplate.opsForZSet().incrementScore(key, value, delta);
    }

    /**
     * 获取元素的分数
     */
    public static Double zScore(String key, Object value) {
        return redisTemplate.opsForZSet().score(key, value);
    }

    /**
     * 获取元素在集合中的排名 (从小到大，0为第一名)
     */
    public static Long zRank(String key, Object value) {
        return redisTemplate.opsForZSet().rank(key, value);
    }

    /**
     * 获取元素在集合中的倒序排名 (从大到小，0为第一名) - 适合高分在前的排行榜
     */
    public static Long zReverseRank(String key, Object value) {
        return redisTemplate.opsForZSet().reverseRank(key, value);
    }

    /**
     * 获取有序集合的大小 (优化空指针拆箱风险)
     */
    public static long zSize(String key) {
        return Optional.ofNullable(redisTemplate.opsForZSet().size(key)).orElse(0L);
    }

    /**
     * 按排名正序获取指定范围的元素 (带分数)
     * @param start 起始位置 (0开始)
     * @param end 结束位置 (-1表示到最后)
     */
    public static Set<Object> zRangeWithScores(String key, long start, long end) {
        return redisTemplate.opsForZSet().range(key, start, end);
    }

    /**
     * 按排名倒序获取指定范围的元素 (带分数) - 核心用于获取 Top N 排行榜
     * @return 包含元素和分数的 TypedTuple 集合
     */
    public static Set<ZSetOperations.TypedTuple<Object>> zReverseRangeWithScores(String key, long start, long end) {
        return redisTemplate.opsForZSet().reverseRangeWithScores(key, start, end);
    }

    /**
     * 移除有序集合中的一个或多个成员
     */
    public static long zRemove(String key, Object... values) {
        // 使用 Optional 规避自动拆箱导致的 NullPointerException
        return Optional.ofNullable(redisTemplate.opsForZSet().remove(key, values)).orElse(0L);
    }
}
