package com.yl.service.impl;

import com.github.benmanes.caffeine.cache.Cache;
import com.yl.common.constants.RedisConstants;
import com.yl.common.response.Response;
import com.yl.common.utils.RedisLock;
import com.yl.common.utils.RedisUniqueIdGenerator;
import com.yl.common.utils.UserHolder;
import com.yl.dao.IVoucherOrderDao;
import com.yl.domain.po.SeckillVoucher;
import com.yl.domain.po.VoucherOrder;
import com.yl.service.ISeckillVoucherService;
import com.yl.service.IVoucherOrderService;
import com.yl.service.support.cache.IRedisService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.stream.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

@Slf4j
@Service
public class VoucherOrderServiceImpl implements IVoucherOrderService {
    @Resource
    private IVoucherOrderDao voucherOrderDao;

    @Resource
    private ISeckillVoucherService seckillVoucherService;

    @Resource
    private RedisUniqueIdGenerator redisUniqueIdGenerator;

    //symotion-prefix) 本地缓存和Redis相关
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource(name = "voucherCache")
    private Cache<Long, SeckillVoucher> voucherCache;
    @Resource
    private IRedisService redisService;

    // 异步地将订单插入数据库
    private BlockingQueue<VoucherOrder> orderTasks = new ArrayBlockingQueue<>(1024 * 1024);

    private class voucherOrderHandler implements Runnable{
        @Override
        public void run() {
            try{
                while (true){
                    // 1.获取队列中的订单信息
                    VoucherOrder voucherOrder = orderTasks.take();
                    // 2.创建订单
                    insertVoucherOrder(voucherOrder);
                }
            }catch (Exception e){
                log.error("异步处理订单异常:", e);
            }
        }
    }


    @Override
    public Response seckillVoucher(Long voucherId) {
        // 从本地缓存中 校验秒杀券是否过期
        // 但本地缓存有致命缺陷：分布式情况下不可见，只好先作废了
//        SeckillVoucher voucherTime = voucherCache.getIfPresent(voucherId);
//        if(voucherTime == null){
//            log.error("错误：本地缓存中没有找到秒杀券的信息，检查一下，是不是你忘了添加了？");
//            return Response.fail("秒杀券不存在！");
//        }
//
//        LocalDateTime now = LocalDateTime.now();
//        if(voucherTime.getBeginTime().isAfter(now) || voucherTime.getEndTime().isBefore(now)){
//            return Response.fail("秒杀券未在秒杀时间内！");
//        }

        // 执行lua脚本，进行库存判断，一人一单判断，如果都通过，则扣件库存
        /* 1. 检查：
            库存是否充足
            是否超过了一人一单的限制
        */
        Long result = redisService.atomicCheckAndDecrStock(UserHolder.getUser().getId(), voucherId);
        if(result == 1){
            return Response.fail("库存不足");
        }else if(result == 2){
            return Response.fail("不能重复下单");
        }

        // 异步地创建订单，并插入数据库
        long orderId = redisUniqueIdGenerator.nextId(RedisConstants.SECKILL_STOCK_KEY);

        VoucherOrder voucherOrder = VoucherOrder.builder()
                .id(orderId)
                .userId(UserHolder.getUser().getId())
                .voucherId(voucherId)
                .status(1)
                .payType(1)
                .build();
        orderTasks.add(voucherOrder);

        return Response.ok(orderId);
    }

    // TODO: 这里需要支持事务
    private void insertVoucherOrder(VoucherOrder voucherOrder) {
        Long voucherId = voucherOrder.getVoucherId();
        boolean success = seckillVoucherService.decrStockByVoucherId(voucherId);
        if (!success) {
            log.error("异常情况，在执行扣减库存时，库存不足！");
        }

       success = voucherOrderDao.insert(voucherOrder);
        if (!success) {
            log.error("异常情况，在执行插入订单时，数据库插入失败！");
        }
    }
}

//    @Override
//    public Response seckillVoucher(Long voucherId) {
//        // 检查：优惠券是否过期，是否充足
//        SeckillVoucher seckillVoucher = seckillVoucherService.querySeckillVoucherByVoucherId(voucherId);
//        if(seckillVoucher == null){
//            return Response.fail("秒杀券不存在！");
//        }
//
//        LocalDateTime now = LocalDateTime.now();
//        if(seckillVoucher.getBeginTime().isAfter(now) || seckillVoucher.getEndTime().isBefore(now)){
//            return Response.fail("秒杀券未在秒杀时间内！");
//        }
//
//        if(seckillVoucher.getStock() < 1){
//            return Response.fail("秒杀券库存不足！");
//        }
//
//        // 分布式锁
//        RedisLock redisLock = new RedisLock("lock:voucher_order:", stringRedisTemplate);
//        String lockKey = UserHolder.getUser().getId().toString();
//        boolean isLock = redisLock.tryLock(lockKey,1200);
//        if(!isLock){
//            return Response.fail("未能顺利加分布式锁");
//        }
//
//        try{
//            return createVoucherOrder(seckillVoucher);
//        } finally {
//            redisLock.unLock(lockKey);
//        }
//
//    }

//    @Transactional
//    public Response createVoucherOrder(SeckillVoucher seckillVoucher) {
//        // 一人一单
//        Long voucherId = seckillVoucher.getVoucherId();
//        int count = voucherOrderDao.countByUserIdAndVoucherId(UserHolder.getUser().getId(), voucherId);
//        if (count > 0) {
//            return Response.fail("用户已经购买过一次了！");
//        }
//
//        // 生成订单的Id
//        long orderId = redisUniqueIdGenerator.nextId(RedisConstants.SECKILL_STOCK_KEY);
//
//        // 扣件库存
//        boolean success = seckillVoucherService.decrStockByVoucherId(voucherId);
//        if (!success) {
//            log.error("异常情况，在执行扣减库存时，库存不足！");
//            return Response.fail("扣减库存失败，库存不足！");
//        }
//        // 插入数据库
//        VoucherOrder voucherOrder = VoucherOrder.builder()
//                .id(orderId)
//                .userId(UserHolder.getUser().getId())
//                .voucherId(voucherId)
//                .status(1)
//                .payType(1)
//                .build();
//        success = voucherOrderDao.insert(voucherOrder);
//        if (!success) {
//            log.error("异常情况，在执行插入订单时，数据库插入失败！");
//            return Response.fail("创建订单失败！");
//        }
//        // 成功，返回
//        return Response.ok(orderId);
//    }
//}
//


//    @Override
//    public Result seckillVoucher(Long voucherId) {
//        Long userId = UserHolder.getUser().getId();
//        long orderId = redisIdWorker.nextId("order");
//        // 1.执行lua脚本
//        Long result = stringRedisTemplate.execute(
//                SECKILL_SCRIPT,
//                Collections.emptyList(),
//                voucherId.toString(), userId.toString(), String.valueOf(orderId)
//        );
//        int r = result.intValue();
//        // 2.判断结果是否为0
//        if (r != 0) {
//            // 2.1.不为0 ，代表没有购买资格
//            return Result.fail(r == 1 ? "库存不足" : "不能重复下单");
//        }
//        // 3.返回订单id
//        return Result.ok(orderId);
//    }
