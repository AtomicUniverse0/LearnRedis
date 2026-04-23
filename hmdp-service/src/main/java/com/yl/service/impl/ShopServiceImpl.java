package com.yl.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yl.common.constants.RedisConstants;
import com.yl.common.constants.SystemConstants;
import com.yl.common.response.Response;
import com.yl.dao.IShopDao;
import com.yl.domain.po.Shop;
import com.yl.service.IShopService;
import com.yl.service.support.cache.ICacheService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResult;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
public class ShopServiceImpl implements IShopService {

    @Resource
    private ICacheService cacheService;

    @Resource
    private IShopDao shopDao;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Response queryById(Long id) {
        // 解决缓存穿透，其实就是，如果数据库里没有的话，那就往缓存里写个空字符串，以示没有
        Shop shop = cacheService
                .queryWithPassThrough(RedisConstants.CACHE_SHOP_KEY, id, Shop.class, shopDao::selectById, RedisConstants.CACHE_SHOP_TTL, TimeUnit.MINUTES);

        // 互斥锁解决缓存击穿
        // Shop shop = cacheClient
        //         .queryWithMutex(CACHE_SHOP_KEY, id, Shop.class, this::getById, CACHE_SHOP_TTL, TimeUnit.MINUTES);

        // 逻辑过期解决缓存击穿
        // Shop shop = cacheClient
        //         .queryWithLogicalExpire(CACHE_SHOP_KEY, id, Shop.class, this::getById, 20L, TimeUnit.SECONDS);

        if (shop == null) {
            return Response.fail("店铺不存在！");
        }
        // 7.返回
        return Response.ok(shop);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Response update(Shop shop) {
        Long id = shop.getId();
        if (id == null) {
            return Response.fail("店铺id不能为空");
        }
        // 1.更新数据库
        shopDao.updateById(shop);
        // 2.删除缓存
        cacheService.delete(RedisConstants.CACHE_SHOP_KEY + id);
        return Response.ok();
    }

    @Override
    public Response queryShopByType(Integer typeId, Integer current, Double x, Double y) {
        String cacheKey = RedisConstants.CACHE_SHOP_KEY + "_" + current + "_" + typeId;
        Shop[] shopArray= cacheService.get(cacheKey, Shop[].class);
        if(shopArray!= null){
            return Response.ok(List.of(shopArray));
        }

        PageHelper.startPage(current, SystemConstants.DEFAULT_PAGE_SIZE);
        List<Shop> list = shopDao.selectByTypeid(typeId);
        PageInfo<Shop> pageInfo = new PageInfo<>(list);

        cacheService.set(cacheKey, list, RedisConstants.CACHE_SHOP_TTL, TimeUnit.MINUTES);

        return Response.ok(list);

        // 看起来像是后期的内容，先注释掉，
//        // 2.计算分页参数
//        int from = (current - 1) * SystemConstants.DEFAULT_PAGE_SIZE;
//        int end = current * SystemConstants.DEFAULT_PAGE_SIZE;
//
//        // 3.查询redis、按照距离排序、分页。结果：shopId、distance
//        String key = RedisConstants.SHOP_GEO_KEY + typeId;
//        GeoResults<RedisGeoCommands.GeoLocation<String>> results =
//                cacheService.searchGeoByCoordinateAndKey(key, x, y, 5000.0, end);
//        // 4.解析出id
//        if (results == null) {
//            return Response.ok(Collections.emptyList());
//        }
//        List<GeoResult<RedisGeoCommands.GeoLocation<String>>> list = results.getContent();
//        if (list.size() <= from) {
//            // 没有下一页了，结束
//            return Response.ok(Collections.emptyList());
//        }
//        // 4.1.截取 from ~ end的部分
//        List<Long> ids = new ArrayList<>(list.size());
//        Map<String, Distance> distanceMap = new HashMap<>(list.size());
//        list.stream().skip(from).forEach(result -> {
//            // 4.2.获取店铺id
//            String shopIdStr = result.getContent().getName();
//            ids.add(Long.valueOf(shopIdStr));
//            // 4.3.获取距离
//            Distance distance = result.getDistance();
//            distanceMap.put(shopIdStr, distance);
//        });
//        // 5.根据id查询Shop
//        String idStr = StringUtils.join(ids, ",");
//        List<Shop> shops = shopDao.selectByIdsWithOrder(ids, idStr);
//        for (Shop shop : shops) {
//            shop.setDistance(distanceMap.get(shop.getId().toString()).getValue());
//        }
//        // 6.返回
//        return Response.ok(shops);
    }

    /*
    * name 可能为空或null，此时不要进行模糊查询
    * */
    @Override
    public Response queryShopByName(String name, Integer current) {

        PageHelper.startPage(current, SystemConstants.DEFAULT_PAGE_SIZE);
        List<Shop> shops = shopDao.queryShopByLikeName(name);
        PageInfo<Shop> pageInfo = new PageInfo<>(shops);

        return Response.ok(pageInfo.getList());
    }

    @Override
    public void save(Shop shop) {
        shopDao.insert(shop);
    }
}
