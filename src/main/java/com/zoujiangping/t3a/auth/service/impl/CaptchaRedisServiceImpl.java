package com.zoujiangping.t3a.auth.service.impl;

import com.anji.captcha.service.CaptchaCacheService;
import com.zoujiangping.t3a.common.util.RedisUtil;
import org.springframework.stereotype.Component;

@Component
public class CaptchaRedisServiceImpl implements CaptchaCacheService {

    /** ServiceLoader 必须 */
    public CaptchaRedisServiceImpl() {
    }

    @Override
    public void set(String key, String value, long expiresInSeconds) {
        RedisUtil.set(key, value, expiresInSeconds);
    }

    @Override
    public boolean exists(String key) {
        return RedisUtil.hasKey(key);
    }

    @Override
    public void delete(String key) {
        RedisUtil.delete(key);
    }

    @Override
    public String get(String key) {
        Object obj = RedisUtil.get(key);
        return obj != null ? String.valueOf(obj) : null;
    }

    @Override
    public String type() {
        // 这里必须返回 "redis"，对应配置文件里的 cache-type
        return "redis";
    }

    @Override
    public Long increment(String key, long val) {
        return CaptchaCacheService.super.increment(key, val);
    }

    public void setExpire(String key, long l) {
        RedisUtil.expire(key, l);
    }
}
