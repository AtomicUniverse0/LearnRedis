package com.yl.service;

import com.yl.domain.po.SeckillVoucher;

/**
 * <p>
 * 秒杀优惠券表，与优惠券是一对一关系 服务类
 * </p>
 *
 * @author 虎哥
 * @since 2022-01-04
 */
public interface ISeckillVoucherService {

    void addNewSeckillVoucher(SeckillVoucher seckillVoucher);

    SeckillVoucher querySeckillVoucherByVoucherId(Long voucherId);

    boolean decrStockByVoucherId(Long voucherId);
}
