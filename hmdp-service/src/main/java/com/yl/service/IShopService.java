package com.yl.service;

import com.yl.common.response.Response;
import com.yl.domain.po.Shop;

import java.util.List;

public interface IShopService {

    Response queryById(Long id);

    Response update(Shop shop);

    Response queryShopByType(Integer typeId, Integer current, Double x, Double y);

    Response queryShopByName(String name, Integer current);

    void save(Shop shop);

}
