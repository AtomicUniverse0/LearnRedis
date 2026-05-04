package com.yl.test.common;


import com.yl.common.utils.RedisUniqueIdGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@SpringBootTest
public class RedisUniqueIdGeneratorTest {
    @Autowired
    RedisUniqueIdGenerator redisUniqueIdGenerator;

    private static final int TEST_THREAD_NUM = 300;

    private static final ExecutorService pool = Executors.newFixedThreadPool(TEST_THREAD_NUM);

    @Test
    public void nextIdTest() throws InterruptedException {
        CountDownLatch countDownLatch = new CountDownLatch(TEST_THREAD_NUM);

        Runnable func = () -> {
            long array[] = new long[100];
            for(int i = 0; i < 100; i++){
                long id = redisUniqueIdGenerator.nextId("redisUniqueIdGeneratorTest");
                array[i] = id;
            }
            System.out.println( Arrays.toString(array) );

            countDownLatch.countDown();
        };

        LocalDateTime start = LocalDateTime.now();
        for(int i = 0; i < TEST_THREAD_NUM; i++){
            pool.submit(func);
        }

        countDownLatch.await();
        LocalDateTime end = LocalDateTime.now();

        System.out.printf("耗时：%s 微秒\n",ChronoUnit.MILLIS.between( start, end) ) ;
    }
}
