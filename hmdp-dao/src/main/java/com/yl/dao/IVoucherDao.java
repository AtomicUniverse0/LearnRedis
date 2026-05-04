package com.yl.dao;

import com.yl.domain.po.Voucher;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface IVoucherDao {

    List<Voucher> queryVoucherByShopId(Long shopId);

    void insert(Voucher voucher);
}
