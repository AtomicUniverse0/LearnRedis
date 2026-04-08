package com.yl.dao;

import com.yl.domain.po.Shop;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface IShopDao {
    Shop selectById(@Param("id") Long id);

    void updateById(Shop shop);

    List<Shop> selectByTypeid(Integer typeId);

    List<Shop> selectByIdsWithOrder(@Param("ids") List<Long> ids, @Param("idStr") String idStr);

    void insert(Shop shop);

    List<Shop> queryShopByLikeName(@Param("name") String name);
}
