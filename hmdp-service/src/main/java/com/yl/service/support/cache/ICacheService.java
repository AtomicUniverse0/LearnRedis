package com.yl.service.support.cache;

import org.springframework.data.geo.GeoResults;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.ZSetOperations;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * 后悔把所有reids都抽象到一起了，感觉有点石山
 * 从现在开始，只有需要特殊操作的，才抽象成redis的Service，其余的算了
 *
 */
public interface ICacheService {
    void set(String key, Object value, Long time, TimeUnit unit);

    void delete(String key);

    void setWithLogicalExpire(String key, Object value, Long time, TimeUnit unit);

    <R,ID> R queryWithPassThrough(String keyPrefix, ID id, Class<R> type, Function<ID, R> dbFallback, Long time, TimeUnit unit);

    <R, ID> R queryWithLogicalExpire(String keyPrefix, ID id, Class<R> type, Function<ID, R> dbFallback, Long time, TimeUnit unit);

    <R, ID> R queryWithMutex(String keyPrefix, ID id, Class<R> type, Function<ID, R> dbFallback, Long time, TimeUnit unit);

    /*
    * 获取（x,y) 范围内 distance 的 地理位置，至多搜索 limit条
    * */
    GeoResults<RedisGeoCommands.GeoLocation<String>> searchGeoByCoordinateAndKey(String key, Double x, Double y, Double distance, Integer limit);

    // 限制查找区间为 [min, max]，跳过offset个分数等于 max 的内容
    Set<ZSetOperations.TypedTuple<String>> zsetGetTopnWithOffset(String key, Long min, Long max, Integer offset, int count);

    <R>  R get(String key, Class<R> type);

    void hashSet(String key, Map<String, Object> map);

    Map<Object, Object> hashGet(String key);

    void expire(String key, Long time, TimeUnit timeUnit);
}
