package com.yl.service.impl;

import com.yl.dao.ISeckillVoucherDao;
import com.yl.domain.po.SeckillVoucher;
import com.yl.service.ISeckillVoucherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 秒杀优惠券表，与优惠券是一对一关系 服务实现类
 * </p>
 *
 * @author 虎哥
 * @since 2022-01-04
 */
@Service
public class SeckillVoucherServiceImpl implements ISeckillVoucherService {
    @Autowired
    private ISeckillVoucherDao seckillVoucherDao;

    @Override
    public void addNewSeckillVoucher(SeckillVoucher seckillVoucher) {
        seckillVoucherDao.insert(seckillVoucher);
    }

    @Override
    public SeckillVoucher querySeckillVoucherByVoucherId(Long voucherId) {
        return seckillVoucherDao.querySeckillVoucherByVoucherId(voucherId);
    }

    @Override
    public boolean decrStockByVoucherId(Long voucherId) {
        return seckillVoucherDao.decrStockByVoucherId(voucherId);
    }
}
