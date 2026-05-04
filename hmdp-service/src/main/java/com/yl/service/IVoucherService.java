package com.yl.service;

import com.yl.common.response.Response;
import com.yl.domain.po.Voucher;

/**
 * @author 虎哥
 * @since 2021-12-22
 */
public interface IVoucherService {

    Response queryVoucherOfShop(Long shopId);

    void addSeckillVoucher(Voucher voucher);

    void insertNewVoucher(Voucher voucher);
}
