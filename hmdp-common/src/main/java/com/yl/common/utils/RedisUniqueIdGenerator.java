package com.yl.common.utils;

import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.regex.Pattern;

@Component
public class RedisUniqueIdGenerator {
    @Resource
    StringRedisTemplate stringRedisTemplate;
    // redis 的启始 时间戳对应的日期如下
    private static final LocalDateTime START_TIME = LocalDateTime.of(2026, 5, 1, 8 ,0, 0);

    private static final int SERIAL_ID_BIT_COUNT = 32;

    // keyPrefix 是业务ID
    public long nextId(String keyPrefix){
        // 生成时间戳
        LocalDateTime now = LocalDateTime.now();
        long timeStamp = ChronoUnit.SECONDS.between(START_TIME, now);
        // 从Redis获取到序列号
        String suffix = now.format(DateTimeFormatter.ofPattern(":yyyy:MM:dd") );
        long serialId = stringRedisTemplate.opsForValue().increment("serialId:" + keyPrefix + suffix);
        // 拼接，返回
        return timeStamp << SERIAL_ID_BIT_COUNT | serialId;
    }
};