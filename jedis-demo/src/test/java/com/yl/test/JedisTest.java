package com.yl.test;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.util.Map;

@Slf4j
@SpringBootTest
public class JedisTest {
    @Autowired
    private JedisPool jedisPool;
    private Jedis jedis;

    private static String ip = "127.0.0.1";
    private static Integer port = 6379;

    private static String REDIS_KEY = "test:";

    private static String warpKey(String key){
        return REDIS_KEY + key;
    }

    @BeforeEach
    void init(){
        jedis = jedisPool.getResource();
        jedis.select(0);
    }

    @Test
    void testString(){
        jedis.set(warpKey("mamba"), "out");
        log.info(jedis.get(warpKey("mamba")));
    }

    @Test
    void testHash(){
        jedis.hset(warpKey("kobe"), "id", "24");
        jedis.hset(warpKey("kobe"), "sleep", "yes");
        Map<String, String> map = jedis.hgetAll(warpKey("kobe"));

        log.info("哈希结果：{}", map);
    }

    @AfterEach
    void tearDown(){
        if(jedis != null){
            jedis.close();
        }
    }
}
