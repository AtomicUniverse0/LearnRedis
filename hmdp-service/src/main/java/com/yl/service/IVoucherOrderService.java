package com.yl.service;

import com.yl.common.response.Response;
import com.yl.domain.po.VoucherOrder;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
public interface IVoucherOrderService {

    Response seckillVoucher(Long voucherId);

}