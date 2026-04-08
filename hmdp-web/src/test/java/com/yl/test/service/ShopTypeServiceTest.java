package com.yl.test.service;

import com.yl.domain.po.ShopType;
import com.yl.service.IShopTypeService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@Slf4j
@SpringBootTest
public class ShopTypeServiceTest {
    @Autowired
    IShopTypeService shopTypeService;

    @Test
    void testQueryAllShopTypes(){
        List<ShopType> shopTypes = shopTypeService.queryAllShopTypes();
        log.info("查询结果:{}", shopTypes);
    }
}
