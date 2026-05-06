package com.yl.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.yl.domain.po.SeckillVoucher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CaffeineConfig {

    @Bean("voucherCache")
    Cache<Long, SeckillVoucher> createVoucherCache(){
        Cache<Long, SeckillVoucher> voucherCache = Caffeine.newBuilder()
                .initialCapacity(100)
                .maximumSize(200)
                .build();

        return voucherCache;
    }
}
