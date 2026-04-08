package com.yl.controller;


import com.yl.common.response.Response;
import com.yl.domain.po.ShopType;
import com.yl.service.IShopTypeService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/shop-type")
public class ShopTypeController {
    @Resource
    private IShopTypeService typeService;

    @GetMapping("list")
    public Response queryTypeList() {
        List<ShopType> typeList = typeService.queryAllShopTypes();
        return Response.ok(typeList);
    }
}
