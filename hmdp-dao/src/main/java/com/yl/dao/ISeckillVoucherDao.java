package com.yl.dao;

import com.yl.domain.po.SeckillVoucher;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ISeckillVoucherDao {

    void insert(SeckillVoucher seckillVoucher);

    SeckillVoucher querySeckillVoucherByVoucherId(Long voucherId);

    boolean decrStockByVoucherId(Long voucherId);
}
