package com.example.SecondStore.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.SecondStore.config.AuthRequired;
import com.example.SecondStore.entity.Shop;
import com.example.SecondStore.entity.ShopEvaluation;
import com.example.SecondStore.service.ShopEvaluationService;
import com.example.SecondStore.service.ShopService;
import com.example.SecondStore.util.AuthContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.Serializable;

@Slf4j
@RestController
@RequestMapping("shopEvaluation")
public class ShopEvaluationController extends ApiController {
    @Autowired
    private ShopEvaluationService shopEvaluationService;
    @Autowired
    private ShopService shopService;

    @PostMapping
    @AuthRequired(roles = {"user"})
    @Transactional(rollbackFor = Exception.class)
    public R insert(@RequestBody ShopEvaluation shopEvaluation, HttpServletRequest request) {
        AuthContextUtil.requireSelfOrAdmin(request, shopEvaluation.getUserId(), "无权替其他用户评价店铺");
        boolean save = this.shopEvaluationService.save(shopEvaluation);
        if (!save) {
            return failed("评论失败");
        }
        Shop shop = shopService.getById(shopEvaluation.getShopId());
        if (shop == null) {
            return failed("店铺不存在");
        }
        shop.setScore(shopEvaluationService.calculateScore(shopEvaluation.getShopId()));
        shopService.updateById(shop);
        return success(true);
    }

    @GetMapping("{shopId}")
    public R getShopEvaluation(@PathVariable Serializable shopId, @RequestParam("page") long page) {
        return success(this.shopEvaluationService.page(new Page<>(page, 15),
                new LambdaQueryWrapper<ShopEvaluation>().eq(ShopEvaluation::getShopId, shopId)));
    }
}
