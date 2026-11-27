package org.example.day19.redis;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class RedisService {

    private final StringRedisTemplate redisTemplate;

    public RedisService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // 保存字符串
    public void set(String key, String value) {
        redisTemplate.opsForValue().set(key, value);
    }

    // 保存字符串并设置过期时间
    public void setWithExpire(String key, String value, long seconds) {
        redisTemplate.opsForValue()
                .set(key, value, seconds, TimeUnit.SECONDS);
    }

    // 获取字符串
    public String get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    // 删除数据
    public Boolean delete(String key) {
        return redisTemplate.delete(key);
    }

    // 判断 key 是否存在
    public Boolean exists(String key) {
        return redisTemplate.hasKey(key);
    }

    // 设置过期时间
    public Boolean expire(String key, long seconds) {
        return redisTemplate.expire(key, seconds, TimeUnit.SECONDS);
    }
}