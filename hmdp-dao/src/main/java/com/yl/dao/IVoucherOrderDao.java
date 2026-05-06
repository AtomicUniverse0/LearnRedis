package com.yl.dao;

import com.yl.domain.po.VoucherOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface IVoucherOrderDao {
    boolean insert(VoucherOrder voucherOrder);

    int countByUserIdAndVoucherId(@Param("userId") Long userId, @Param("voucherId") Long voucherId);
}
