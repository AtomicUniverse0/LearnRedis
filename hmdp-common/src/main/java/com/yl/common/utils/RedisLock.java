package com.yl.common.utils;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;

import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/*
 * 基于SetNx的Redis分布式锁，已经被Redisson取代了
 *
 */
public class RedisLock {
    private String keyPrefix;
    private StringRedisTemplate stringRedisTemplate;
    // 每个JVM分配一个ID，防止不同主机上的线程ID重复导致的锁误删
    private static final String ID_PREFIX = UUID.randomUUID().toString();

    private static final DefaultRedisScript<Long> UNLOCK_SCRIPT; // 类加载时执行，有利于提升性能，避免每次调用都加载脚本

    static{
        UNLOCK_SCRIPT = new DefaultRedisScript<Long>();
        UNLOCK_SCRIPT.setLocation(new ClassPathResource("redis/unlock.lua"));
        UNLOCK_SCRIPT.setResultType(Long.class);
    }

    public RedisLock(String keyPrefix, StringRedisTemplate stringRedisTemplate) {
        this.keyPrefix = keyPrefix;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public boolean tryLock(String key, long timeoutMillisSeconds) {
        long threadId = Thread.currentThread().getId();
        String value = ID_PREFIX + threadId;
        Boolean success = stringRedisTemplate.opsForValue()
                .setIfAbsent(
                        keyPrefix + key,
                        value,
                        timeoutMillisSeconds,
                        TimeUnit.SECONDS
                );
        return Boolean.TRUE.equals(success);
    }

    // 使用Lua脚本来确保释放锁的原子性
    public boolean unLock(String key){
        long threadId = Thread.currentThread().getId();
        key = keyPrefix + key;
        String exceptedValue = ID_PREFIX + threadId;

        stringRedisTemplate.execute(
                UNLOCK_SCRIPT,
                Collections.singletonList(key),
                exceptedValue
        );
        return false;
    }
}