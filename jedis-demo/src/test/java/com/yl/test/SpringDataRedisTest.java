package com.yl.test;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;

@SpringBootTest
@Slf4j
public class SpringDataRedisTest {
    @Resource(name = "configedRedisTemplate")
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Test
    void basicTest(){
        redisTemplate.opsForValue().set("lly", "bad");
        log.info("result: {}", redisTemplate.opsForValue().get("lly"));
    }

    @Test
    void basicTest2(){
        redisTemplate.opsForValue().set("name", "虎哥");
        log.info("result: {}", redisTemplate.opsForValue().get("name"));

    }

    @Test
    void testStringTemplate(){
        log.info("懒得测试了，总之 stringRedisTemplate 是用来让jsonUser来");
    }
}
