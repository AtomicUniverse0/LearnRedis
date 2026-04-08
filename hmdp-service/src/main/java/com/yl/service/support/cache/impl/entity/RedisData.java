package com.yl.service.support.cache.impl.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/*
* 通过逻辑过期来实现缓存击穿，这个类只应该对CacheServiceRedisImpl可见
* */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RedisData {
    private LocalDateTime expireTime;
    private Object data;
}
