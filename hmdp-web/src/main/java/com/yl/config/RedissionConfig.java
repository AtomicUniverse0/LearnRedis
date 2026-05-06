package com.yl.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedissionConfig {

    @Bean
    RedissonClient createRedissonClient() {
        Config redissonConfig = new Config();
        redissonConfig.useSingleServer()
                .setAddress("redis://localhost:6389")
                .setUsername("default")
                .setPassword("114514");

        return Redisson.create( redissonConfig );
    }
}
