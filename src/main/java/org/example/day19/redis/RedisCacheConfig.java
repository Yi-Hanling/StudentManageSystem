package org.example.day19.redis;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class RedisCacheConfig {
    @Bean
    public RedisCacheManager cacheManager(
            RedisConnectionFactory factory) {

        RedisCacheConfiguration defaultConfig =
                RedisCacheConfiguration.defaultCacheConfig()
                        .entryTtl(Duration.ofMinutes(30))
                        .disableCachingNullValues();

        Map<String, RedisCacheConfiguration> configs =
                new HashMap<>();

        configs.put(
                RedisKeyConstant.STUDENT_INFO,
                defaultConfig.entryTtl(
                        Duration.ofSeconds(
                                RedisKeyConstant.STUDENT_INFO_TTL
                        )
                )
        );

        configs.put(
                RedisKeyConstant.STUDENT_LIST,
                defaultConfig.entryTtl(
                        Duration.ofSeconds(
                                RedisKeyConstant.STUDENT_LIST_TTL
                        )
                )
        );

        configs.put(
                RedisKeyConstant.STUDENT_STAT,
                defaultConfig.entryTtl(
                        Duration.ofSeconds(
                                RedisKeyConstant.STUDENT_STAT_TTL
                        )
                )
        );

        return RedisCacheManager.builder(factory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(configs)
                .build();
    }
}
