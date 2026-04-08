package com.yl.service.impl;

import com.yl.dao.IShopTypeDao;
import com.yl.domain.po.ShopType;
import com.yl.service.IShopTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ShopTypeServiceImpl implements IShopTypeService {
    @Autowired
    IShopTypeDao shopTypeDao;

    @Override
    public List<ShopType> queryAllShopTypes() {
        return shopTypeDao.selectShopTypeAsync();
    }
}