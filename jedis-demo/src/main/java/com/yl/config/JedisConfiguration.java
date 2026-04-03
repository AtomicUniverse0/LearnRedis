package com.yl.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.time.Duration;

@Configuration public class JedisConfiguration {
    private String ip = "127.0.0.1";
    private Integer port = 6379;
    private Integer timeout = 1000;

    @Bean
    JedisPoolConfig createJedisPoolConfig(){
        JedisPoolConfig jedisPoolConfig = new JedisPoolConfig();
        jedisPoolConfig.setMaxTotal(8);
        jedisPoolConfig.setMaxIdle(8);
        jedisPoolConfig.setMinIdle(2);
        jedisPoolConfig.setMaxWait(Duration.ofMillis(1000));
        return jedisPoolConfig;
    }

    @Bean
    JedisPool createJedisPool(JedisPoolConfig jedisPoolConfig){
        return new JedisPool(jedisPoolConfig, ip, port, timeout);
    }
}
