package com.yl.service.support.cache.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.yl.service.support.cache.ICacheService;
import com.yl.service.support.cache.impl.entity.RedisData;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.data.redis.domain.geo.GeoReference;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import com.yl.common.constants.RedisConstants;

@Slf4j
@Component
public class CacheServiceRedisImpl implements ICacheService {

    private final StringRedisTemplate stringRedisTemplate;

    private static final ExecutorService CACHE_REBUILD_EXECUTOR = Executors.newFixedThreadPool(10);

    public CacheServiceRedisImpl(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

// **************以下是非crud的逻辑 *******************//
    /*用逻辑过期代替物理过期*/
    public void setWithLogicalExpire(String key, Object value, Long time, TimeUnit unit) {
        // 设置逻辑过期
        RedisData redisData = RedisData.builder()
                        .data(value)
                                .expireTime(LocalDateTime.now().plusSeconds(unit.toSeconds(time)))
                                        .build();
        // 写入Redis
        stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(redisData)); // 物理上永不过期，所以不会发生缓存击穿
    }

    // 存在物理过期的，如果没查到，就从数据库中读，然后写入
    public <R,ID> R queryWithPassThrough(
            String keyPrefix, ID id, Class<R> type, Function<ID, R> dbFallback, Long time, TimeUnit unit){
        String key = keyPrefix + id;
        // 1.从redis查询商铺缓存
        String json = stringRedisTemplate.opsForValue().get(key);
        // 2.判断是否存在
        if (StringUtils.isNotBlank(json)) {
            // 3.存在，直接返回
            return JSON.parseObject(json, type);
        }
        // 判断命中的是否是空值
        if (json != null) {
            // 返回一个错误信息
            return null;
        }

        // 4.不存在，根据id查询数据库
        R r = dbFallback.apply(id);
        // 5.不存在，返回错误
        if (r == null) {
            // 将空值写入redis
            stringRedisTemplate.opsForValue().set(key, "", RedisConstants.CACHE_NULL_TTL, TimeUnit.MINUTES);
            // 返回错误信息
            return null;
        }
        // 6.存在，写入redis
        this.set(key, r, time, unit);
        return r;
    }

    // 如果已过期，则起一个线程获取分布式锁重建，并返回旧值
    public <R, ID> R queryWithLogicalExpire(
            String keyPrefix, ID id, Class<R> type, Function<ID, R> dbFallback, Long time, TimeUnit unit) {
        String key = keyPrefix + id;
        // 1.从redis查询商铺缓存
        String json = stringRedisTemplate.opsForValue().get(key);
        // 2.判断是否存在
        if ( StringUtils.isBlank(json) ) {
            // 3.存在，直接返回
            return null;
        }
        // 4.命中，需要先把json反序列化为对象
        RedisData redisData = JSON.parseObject(json, RedisData.class);
        JSONObject jsonObject = (JSONObject) redisData.getData();
        R r = jsonObject.to(type);
        LocalDateTime expireTime = redisData.getExpireTime();
        // 5.判断是否过期
        if(expireTime.isAfter(LocalDateTime.now())) {
            // 5.1.未过期，直接返回店铺信息
            return r;
        }
        // 5.2.已过期，需要缓存重建
        // 6.缓存重建
        // 6.1.获取互斥锁
        String lockKey = RedisConstants.LOCK_SHOP_KEY + id;
        boolean successLock = tryLock(lockKey);
        // 6.2.判断是否获取锁成功
        if (successLock){
            // 6.3.成功，开启独立线程，实现缓存重建
            CACHE_REBUILD_EXECUTOR.submit(() -> {
                try {
                    // 查询数据库
                    R newR = dbFallback.apply(id);
                    // 重建缓存
                    this.setWithLogicalExpire(key, newR, time, unit);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }finally {
                    // 释放锁
                    unlock(lockKey);
                }
            });
        }
        // 6.4.返回过期的商铺信息
        return r;
    }

    /* * 与上面的相比，不同点在于阻塞式的
    * */
    public <R, ID> R queryWithMutex(
            String keyPrefix, ID id, Class<R> type, Function<ID, R> dbFallback, Long time, TimeUnit unit) {
        String key = keyPrefix + id;
        // 1.从redis查询商铺缓存
        String shopJson = stringRedisTemplate.opsForValue().get(key);
        // 2.判断是否存在
        if (StringUtils.isNotBlank(shopJson)) {
            // 3.存在，直接返回
            return JSON.parseObject(shopJson, type);
        }
        // 判断命中的是否是空值
        if (shopJson != null) {
            // 返回一个错误信息
            return null;
        }

        // 4.实现缓存重建
        // 4.1.获取互斥锁
        String lockKey = RedisConstants.LOCK_SHOP_KEY + id;
        R r = null;
        try {
            boolean successLock = tryLock(lockKey);
            // 4.2.判断是否获取成功
            if (!successLock) {
                // 4.3.获取锁失败，休眠并重试
                Thread.sleep(50);
                return queryWithMutex(keyPrefix, id, type, dbFallback, time, unit);
            }
            // 4.4.获取锁成功，根据id查询数据库
            r = dbFallback.apply(id);
            // 5.不存在，返回错误
            if (r == null) {
                // 将空值写入redis
                stringRedisTemplate.opsForValue().set(key, "", RedisConstants.CACHE_NULL_TTL, TimeUnit.MINUTES);
                // 返回错误信息
                return null;
            }
            // 6.存在，写入redis
            this.set(key, r, time, unit);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }finally {
            // 7.释放锁
            unlock(lockKey);
        }
        // 8.返回
        return r;
    }

    @Override
    public GeoResults<RedisGeoCommands.GeoLocation<String>> searchGeoByCoordinateAndKey(String key, Double x, Double y, Double distance, Integer limit) {
            return stringRedisTemplate.opsForGeo().search(
                    key,
                    GeoReference.fromCoordinate(x, y),
                    new Distance(distance),
                    RedisGeoCommands.GeoSearchCommandArgs.newGeoSearchArgs().includeDistance().limit(limit)
            );
    }

    private boolean tryLock(String key) {
        // 可能返回null
        Boolean flag = stringRedisTemplate.opsForValue().setIfAbsent(key, "1", 10, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(flag);
    }

    private void unlock(String key) {
        stringRedisTemplate.delete(key);
    }

// *****************************以下是crud的逻辑****************************
    @Override
    public void addToSet(String key, String value) {
        stringRedisTemplate.opsForSet().add(key, value);
    }

    @Override
    public void rmFromSet(String key, String value) {
        stringRedisTemplate.opsForSet().remove(key, value);
    }

    @Override
    public Set<String> setIntersect(String key1, String key2) {
        return stringRedisTemplate.opsForSet().intersect(key1, key2);
    }

    @Override
    public Double zsetScore(String key, String value) {
        return stringRedisTemplate.opsForZSet().score(key, value);
    }

    @Override
    public void zsetAdd(String key, String value, long score) {
        stringRedisTemplate.opsForZSet().add(key, value, score);
    }

    @Override
    public void zsetRemove(String key, String value) {
        stringRedisTemplate.opsForZSet().remove(key, value);
    }

    @Override
    public Set<String> zsetRange(String key, int begin, int end) {
        return stringRedisTemplate.opsForZSet().range(key, begin, end);
    }

    @Override
    public Set<ZSetOperations.TypedTuple<String>> zsetGetTopnWithOffset(String key, Long min, Long max, Integer offset, int count) {
        return stringRedisTemplate.opsForZSet().reverseRangeByScoreWithScores(key, 0, max, offset, 2);

    }

    @Override
    public void set(String key, Object value, Long time, TimeUnit unit) {
        String strValue;
        if(! (value instanceof String)){
            strValue = JSON.toJSONString(value);
        }else{
            strValue = (String) value;
        }

        stringRedisTemplate.opsForValue().set(key, strValue, time, unit);
    }

    @Override
    public void delete(String key) {
        stringRedisTemplate.delete(key);
    }

    @Override
    public <R>  R get(String key, Class<R> type){
        String jsonValue = stringRedisTemplate.opsForValue().get(key);
        if(jsonValue == null){
            return null;
        }

        if(type.equals(String.class) ){
            return (R) jsonValue;
        }

        return JSON.parseObject(jsonValue, type);
    }

    @Override
    public void hashSet(String key, Map<String, Object> map){
        stringRedisTemplate.opsForHash().putAll(key, map);
    }

    @Override
    public Map<Object, Object> hashGet(String key){
        return stringRedisTemplate.opsForHash().entries(key);
    }

    @Override
    public void expire(String key, Long time, TimeUnit timeUnit) {
        stringRedisTemplate.expire(key, time, timeUnit);
    }

}
