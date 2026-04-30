package com.example.SecondStore.controller;

import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import com.example.SecondStore.config.AuthRequired;
import com.example.SecondStore.entity.Shop;
import com.example.SecondStore.service.ShopService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;

@Slf4j
@RestController
@RequestMapping("shop")
public class ShopController extends ApiController {
    @Autowired
    private ShopService shopService;

    @GetMapping("/shopId/{id}")
    public R selectOne(@PathVariable Serializable id) {
        return success(this.shopService.getById(id));
    }

    @PostMapping
    @AuthRequired(roles = {"admin"})
    public R insert(@RequestBody Shop shop) {
        return success(this.shopService.save(shop));
    }
}
