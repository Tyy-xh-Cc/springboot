package com.zoujiangping.t3a.common.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.zoujiangping.t3a.common.constant.BizConstant;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.cache.support.CompositeCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.Collections;

/**
 * Redis 配置类，支持二级缓存
 * 作用：统一配置 RedisTemplate 的序列化方式，确保 Key 明文可读，Value JSON 格式存储
 */
@Configuration
public class RedisConfig {

    @Bean
    @SuppressWarnings("all")
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // 1. 配置 Key 的序列化器 (String) , String 序列化器（用于 Key）
        StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();

        // key 采用 String 的序列化方式
        template.setKeySerializer(stringRedisSerializer);
        // hash 的 key 也采用 String 的序列化方式
        template.setHashKeySerializer(stringRedisSerializer);

        // 2. 配置 Value 的序列化器 (Jackson JSON)
        Jackson2JsonRedisSerializer<Object> jackson2JsonRedisSerializer =
                new Jackson2JsonRedisSerializer<>(Object.class);

        // 调用封装好的 getObjectMapper 方法获取统一的 ObjectMapper
        ObjectMapper om = getObjectMapper();
        jackson2JsonRedisSerializer.setObjectMapper(om);

        // 5. value 序列化方式采用 Jackson
        template.setValueSerializer(jackson2JsonRedisSerializer);
        // 6. hash 的 value 序列化方式采用 Jackson
        template.setHashValueSerializer(jackson2JsonRedisSerializer);

        template.afterPropertiesSet();
        return template;
    }

    // 如果目前的系统并发量不是特别巨大（比如 QPS 没到几千上万），保持现状的单级 Redis 缓存完全足够，架构简单且不容易出现数据一致性问题。
    // 只有当发现 Redis 的网络开销成为了瓶颈，或者想要极致地减少 Redis 的访问压力时，才需要考虑引入 Caffeine 升级为二级缓存。

    // 专门为 @Cacheable 等注解提供支持的 CacheManager
    //
    //@Bean
    //public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
    //    // 同样调用封装好的方法，保证 CacheManager 和 RedisTemplate 的序列化规则完全一致
    //    ObjectMapper om = getObjectMapper();
    //    // 使用配置好的 ObjectMapper 创建序列化器
    //    GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(om);
    //
    //    // 1. 制定全局的“默认规则” (比如：所有缓存都存JSON，默认过期时间1小时)
    //    RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
    //            .entryTtl(Duration.ofHours(1))
    //            .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
    //            .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(jsonSerializer))
    //            .disableCachingNullValues();
    //
    //    // 2. 直接构建 CacheManager，只设置默认配置即可
    //    return RedisCacheManager.builder(connectionFactory)
    //            .cacheDefaults(defaultConfig)
    //            .build();
    //}

    /**
     * 支持二级缓存的组合缓存管理器
     */
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        ObjectMapper om = getObjectMapper();
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(om);

        // --- 1. 配置一级缓存 (Caffeine 本地缓存) ---
        CaffeineCacheManager caffeineCacheManager = new CaffeineCacheManager();
        caffeineCacheManager.setCaffeine(Caffeine.newBuilder()
                // 初始容量
                .initialCapacity(BizConstant.CAFFEINE_INITIAL_CAPACITY)
                // 最大缓存条目数，防止内存溢出
                .maximumSize(BizConstant.CAFFEINE_MAXIMUM_SIZE)
                // 本地缓存过期时间通常比 Redis 短
                .expireAfterWrite(Duration.ofMinutes(BizConstant.CAFFEINE_EXPIRE_MINUTES)));
        // 显式指定缓存名，避免动态创建时的异常
        caffeineCacheManager.setCacheNames(Collections.singletonList("system"));

        // --- 2. 配置二级缓存 (Redis 分布式缓存) ---
        RedisCacheConfiguration redisConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofHours(1))
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(jsonSerializer))
                .disableCachingNullValues();

        RedisCacheManager redisCacheManager = RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(redisConfig)
                .build();

        // --- 3. 组合两个缓存管理器 (核心！) ---
        // 注意顺序：Caffeine 在前（优先查），Redis 在后（兜底）
        CompositeCacheManager compositeCacheManager = new CompositeCacheManager(caffeineCacheManager, redisCacheManager);
        // 如果都没找到，不报错
        compositeCacheManager.setFallbackToNoOpCache(true);

        return compositeCacheManager;
    }

    /**
     * 获取公共的 ObjectMapper 配置，避免代码重复
     */
    private ObjectMapper getObjectMapper(){
        ObjectMapper om = new ObjectMapper();
        // 指定要序列化的域，field、get和set，以及修饰符范围，ANY是都有包括private和public
        om.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        // 开启默认类型识别，解决多态反序列化问题
        om.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, ObjectMapper.DefaultTyping.NON_FINAL);

        // 注册 Java 8 时间模块，让 Jackson 能够识别 LocalDateTime 等类型
        om.registerModule(new JavaTimeModule());
        // 禁用将日期序列化为时间戳（数组形式），改为标准的 ISO-8601 字符串格式
        om.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return om;
    }
}
