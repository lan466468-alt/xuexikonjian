package com.example.SecondStore.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.SecondStore.config.AuthRequired;
import com.example.SecondStore.entity.Commodity;
import com.example.SecondStore.entity.Shop;
import com.example.SecondStore.service.CommodityService;
import com.example.SecondStore.service.ShopService;
import com.example.SecondStore.util.AuthContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.Serializable;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("commodity")
public class CommodityController extends ApiController {
    @Autowired
    private CommodityService commodityService;
    @Autowired
    private ShopService shopService;

    @GetMapping
    public R selectAll(@RequestParam(value = "page", required = false, defaultValue = "1") long page) {
        return success(this.commodityService.page(new Page<>(page, 10), new QueryWrapper<Commodity>().eq("status", 1)));
    }

    @PostMapping("audit")
    @AuthRequired(roles = {"admin"})
    public R selectBy(@RequestBody Map<String, String> map) {
        return success(this.commodityService.list(new QueryWrapper<Commodity>().allEq(map)));
    }

    @PostMapping("searchOrder")
    public R searchOrder(@RequestBody Map<String, String[]> map) {
        int page = 1;
        int status = 1;
        if (mapExist(map, "status")) {
            status = Integer.parseInt(map.get("status")[0]);
        }
        QueryWrapper<Commodity> wrapper = new QueryWrapper<Commodity>().eq("status", status);
        if (mapExist(map, "page")) {
            page = Integer.parseInt(map.get("page")[0]);
        }
        if (mapExist(map, "shop_id")) {
            wrapper.eq("shop_id", map.get("shop_id")[0]);
        }
        if (mapExist(map, "kind_id")) {
            wrapper.eq("kind_id", map.get("kind_id")[0]);
        }
        if (mapExist(map, "keyword")) {
            for (String keyword : map.get("keyword")) {
                wrapper.like("name", keyword);
            }
        }
        if (mapExist(map, "asc")) {
            wrapper.orderByAsc(map.get("asc"));
        }
        if (mapExist(map, "desc")) {
            wrapper.orderByDesc(map.get("desc"));
        }
        return success(this.commodityService.page(new Page<>(page, 10), wrapper));
    }

    private Boolean mapExist(Map<String, String[]> map, String key) {
        return map.containsKey(key) && map.get(key).length != 0;
    }

    @GetMapping("{id}")
    public R selectOne(@PathVariable Serializable id) {
        return success(this.commodityService.getById(id));
    }

    @GetMapping("shop/status/{status}")
    @AuthRequired(roles = {"sell", "admin"})
    public R selectByStatus(@RequestParam(value = "page", required = false, defaultValue = "1") long pageNum,
                            @RequestParam(value = "size", required = false, defaultValue = "10") long pageSize,
                            Commodity commodity, @PathVariable Serializable status, HttpServletRequest request) {
        if (!AuthContextUtil.isAdmin(request) && commodity.getShopId() != null) {
            assertSellerOwnsShop(request, commodity.getShopId(), "无权查看其他店铺商品");
        }
        Page<Commodity> page = new Page<>(pageNum, pageSize);
        return success(this.commodityService.page(page, new QueryWrapper<>(commodity).eq("status", status)));
    }

    @PostMapping
    @AuthRequired(roles = {"sell"})
    public R insert(@RequestBody Commodity commodity, HttpServletRequest request) {
        assertSellerOwnsShop(request, commodity.getShopId(), "无权发布其他店铺商品");
        Shop shop = shopService.getById(commodity.getShopId());
        commodity.setShopName(shop.getName());
        if (this.commodityService.save(commodity)) {
            return success(commodity.getId());
        }
        return failed("商品创建失败");
    }

    @PostMapping("update")
    @AuthRequired(roles = {"sell", "admin"})
    public R update(@RequestBody Commodity commodity, HttpServletRequest request) {
        Commodity current = commodityService.getById(commodity.getId());
        AuthContextUtil.requireCondition(current != null, "商品不存在");
        if (!AuthContextUtil.isAdmin(request)) {
            assertSellerOwnsShop(request, current.getShopId(), "无权修改其他店铺商品");
        }
        commodity.setShopId(current.getShopId());
        return success(this.commodityService.updateById(commodity));
    }

    private void assertSellerOwnsShop(HttpServletRequest request, Integer shopId, String message) {
        Shop shop = shopService.getById(shopId);
        AuthContextUtil.requireCondition(shop != null, "店铺不存在");
        AuthContextUtil.requireSelfOrAdmin(request, shop.getSellerId(), message);
    }
}
