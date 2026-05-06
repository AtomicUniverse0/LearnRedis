package com.yl.service.impl;

import com.github.benmanes.caffeine.cache.Cache;
import com.yl.common.response.Response;
import com.yl.dao.IVoucherDao;
import com.yl.domain.po.SeckillVoucher;
import com.yl.domain.po.Voucher;
import com.yl.service.ISeckillVoucherService;
import com.yl.service.IVoucherService;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.yl.common.constants.RedisConstants.SECKILL_STOCK_KEY;

/**
 *
 * @author 虎哥
 * @since 2021-12-22
 */
@Service
public class VoucherServiceImpl implements IVoucherService {

    @Resource
    private ISeckillVoucherService seckillVoucherService;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource(name = "voucherCache")
    private Cache<Long, SeckillVoucher> voucherCache;
    @Resource
    private IVoucherDao voucherDao;

    @Override
    public Response queryVoucherOfShop(Long shopId) {
        // 查询优惠券信息
        List<Voucher> vouchers = voucherDao.queryVoucherByShopId(shopId);
        // 返回结果
        return Response.ok(vouchers);
    }

    /**
     * 往DB中添加一个秒杀券，同时也在Redis中保存它的信息
     * @param voucher
     */
    @Override
    @Transactional
    public void addSeckillVoucher(Voucher voucher) {
        // 保存优惠券
        voucherDao.insert(voucher);
        // 保存秒杀信息
        SeckillVoucher seckillVoucher = SeckillVoucher.builder()
                        .voucherId( voucher.getId() )
                                .stock( voucher.getStock() )
                                        .beginTime(voucher.getBeginTime())
                                                .endTime(voucher.getEndTime())
                                                        .build();

        seckillVoucherService.addNewSeckillVoucher(seckillVoucher);
        // 保存秒杀库存到Redis中，将时间保存到本地缓存中
        stringRedisTemplate.opsForValue().set(SECKILL_STOCK_KEY + voucher.getId(), voucher.getStock().toString());
        seckillVoucher.setStock(null);
        voucherCache.put(seckillVoucher.getVoucherId(), seckillVoucher);

    }

    @Override
    public void insertNewVoucher(Voucher voucher) {
        voucherDao.insert(voucher);
    }
}
