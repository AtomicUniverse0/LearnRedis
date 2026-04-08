package com.yl.dao;

import jdk.jfr.MemoryAddress;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

import com.yl.domain.po.ShopType;
import org.springframework.stereotype.Component;

@Mapper
public interface IShopTypeDao {

    List<ShopType> selectShopTypeAsync();
}
