package com.yl.common.constants;

import org.springframework.data.redis.core.StringRedisTemplate;

public class RedisConstants {
    public static final String LOGIN_CODE_KEY = "login:code:";
    public static final Long LOGIN_CODE_TTL = 5L;
    public static final String LOGIN_USER_KEY = "login:token:";
    public static final Long LOGIN_USER_TTL = 30L; // 单位,分钟：

    public static final Long CACHE_NULL_TTL = 2L; // 为何要两分钟？随便配的嘛

    public static final Long CACHE_SHOP_TTL = 30L;
    public static final String CACHE_SHOP_KEY = "cache:shop:";
    public static final Long CACHE_SHOPID_TTL = 30L;
    public static final String CACHE_SHOPID_KEY = "cache:shop:id";

    public static final String LOCK_SHOP_KEY = "lock:shop:";
    public static final Long LOCK_SHOP_TTL = 10L;

    /**---------------下面这俩，实际上在lua脚本里被用到了，在这里改，是没用的--------------------**/
    // 秒杀库存的key前缀
    public static final String SECKILL_STOCK_KEY = "seckill:stock:";
    // 秒杀一人一单的key前缀
    public static final String SECKILL_ORDER_KEY = "seckill:order:";

    public static final String BLOG_LIKED_KEY = "blog:liked:";
    public static final String FEED_KEY = "feed:";
    public static final String SHOP_GEO_KEY = "shop:geo:";
    public static final String USER_SIGN_KEY = "sign:";
    public static final String SCKILL_ORDER_KEY = "seckill:order:";
}
