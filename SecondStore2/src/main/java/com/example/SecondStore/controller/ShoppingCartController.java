package com.example.SecondStore.controller;

import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.SecondStore.config.AuthRequired;
import com.example.SecondStore.entity.Commodity;
import com.example.SecondStore.entity.Orders;
import com.example.SecondStore.entity.ShoppingCart;
import com.example.SecondStore.service.CommodityService;
import com.example.SecondStore.service.OrderService;
import com.example.SecondStore.service.ShoppingCartService;
import com.example.SecondStore.util.AuthContextUtil;
import com.example.SecondStore.util.OrderStatusUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("shoppingCart")
public class ShoppingCartController extends ApiController {
    @Autowired
    private ShoppingCartService shoppingCartService;
    @Autowired
    private CommodityService commodityService;
    @Autowired
    private OrderService orderService;

    @GetMapping("{userId}")
    @AuthRequired(roles = {"user"})
    public R getShopCraftById(@PathVariable Integer userId, @RequestParam("page") long page, HttpServletRequest request) {
        AuthContextUtil.requireSelfOrAdmin(request, userId, "无权查看其他用户购物车");
        return success(this.shoppingCartService.page(new Page<>(page, 10), userId));
    }

    @PostMapping
    @AuthRequired(roles = {"user"})
    public R insert(@RequestBody ShoppingCart shoppingCart, HttpServletRequest request) {
        AuthContextUtil.requireSelfOrAdmin(request, shoppingCart.getUserId(), "无权操作其他用户购物车");
        ShoppingCart oldShoppingCart = shoppingCartService.getShoppingCartByCommodityId(shoppingCart);
        Commodity commodity = commodityService.getById(shoppingCart.getCommodityId());
        if (commodity == null) {
            return failed("商品不存在");
        }
        if (oldShoppingCart == null) {
            return success(this.shoppingCartService.save(shoppingCart));
        }

        int quantity = shoppingCart.getQuantity() + oldShoppingCart.getQuantity();
        oldShoppingCart.setQuantity(quantity);
        return update(oldShoppingCart, request);
    }

    @PostMapping("update")
    @AuthRequired(roles = {"user"})
    public R update(@RequestBody ShoppingCart shoppingCart, HttpServletRequest request) {
        ShoppingCart current = shoppingCartService.getById(shoppingCart.getId());
        AuthContextUtil.requireCondition(current != null, "购物车记录不存在");
        AuthContextUtil.requireSelfOrAdmin(request, current.getUserId(), "无权修改其他用户购物车");
        if (shoppingCart.getQuantity() <= 0) {
            return success(this.shoppingCartService.removeById(shoppingCart.getId()));
        }
        shoppingCart.setUserId(current.getUserId());
        return success(this.shoppingCartService.updateById(shoppingCart));
    }

    @PostMapping("delete")
    @AuthRequired(roles = {"user"})
    public R delete(@RequestBody List<ShoppingCart> shoppingCarts, HttpServletRequest request) {
        if (shoppingCarts.size() > 0) {
            for (ShoppingCart shoppingCart : shoppingCarts) {
                ShoppingCart current = shoppingCartService.getById(shoppingCart.getId());
                AuthContextUtil.requireCondition(current != null, "购物车记录不存在");
                AuthContextUtil.requireSelfOrAdmin(request, current.getUserId(), "无权删除其他用户购物车记录");
                this.shoppingCartService.removeById(current.getId());
            }
            return success(true);
        }
        return failed("操作失败");
    }

    @PostMapping("checkOut")
    @AuthRequired(roles = {"user"})
    @Transactional(rollbackFor = Exception.class)
    public R checkOutShoppingCart(@RequestBody List<ShoppingCart> shoppingCarts, HttpServletRequest request) {
        List<Orders> orders = new ArrayList<>();
        List<Commodity> commodities = new ArrayList<>();
        List<Integer> shoppingCartIds = new ArrayList<>();
        for (ShoppingCart shoppingCart : shoppingCarts) {
            ShoppingCart current = shoppingCartService.getById(shoppingCart.getId());
            AuthContextUtil.requireCondition(current != null, "购物车记录不存在");
            AuthContextUtil.requireSelfOrAdmin(request, current.getUserId(), "无权结算其他用户购物车");
            Commodity commodity = commodityService.getById(current.getCommodityId());
            AuthContextUtil.requireCondition(commodity != null, "商品不存在");
            int inventory = commodity.getInventory() - current.getQuantity();
            if (inventory < 0) {
                return failed("库存不足");
            }
            commodity.setInventory(inventory);
            Orders order = new Orders();
            order.setCommodityId(commodity.getId());
            order.setQuantity(current.getQuantity());
            if (commodity.getDiscount() == null || commodity.getDiscount() == 0.0) {
                order.setAmount(commodity.getPrice() * current.getQuantity());
            } else {
                double amount = commodity.getDiscount() * commodity.getPrice() * current.getQuantity();
                amount = new BigDecimal(amount).setScale(3, BigDecimal.ROUND_HALF_UP).doubleValue();
                order.setAmount(amount);
            }
            order.setUserId(current.getUserId());
            order.setShopId(commodity.getShopId());
            order.setStatus(OrderStatusUtil.PENDING_PAYMENT);
            order.setCanReturn(0);
            orders.add(order);
            commodities.add(commodity);
            shoppingCartIds.add(current.getId());
        }
        orderService.saveBatch(orders);
        commodityService.updateBatchById(commodities);
        shoppingCartService.removeByIds(shoppingCartIds);
        log.info("购物车结算完成: userId={}, orderCount={}", orders.get(0).getUserId(), orders.size());
        return success(orders);
    }
}
