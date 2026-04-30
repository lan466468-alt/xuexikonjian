package com.example.SecondStore.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.SecondStore.config.AuthRequired;
import com.example.SecondStore.entity.Commodity;
import com.example.SecondStore.entity.MiddleCount;
import com.example.SecondStore.entity.Orders;
import com.example.SecondStore.entity.Shop;
import com.example.SecondStore.entity.User;
import com.example.SecondStore.entity.vo.OrdersInfo;
import com.example.SecondStore.service.CommodityService;
import com.example.SecondStore.service.MiddleCountService;
import com.example.SecondStore.service.OrderService;
import com.example.SecondStore.service.ShopService;
import com.example.SecondStore.service.UserService;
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
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("order")
public class OrderController extends ApiController {
    private static final Date DISPLAY_ORDER_START_TIME = buildDisplayOrderStartTime();

    @Autowired
    private OrderService orderService;
    @Autowired
    private UserService userService;
    @Autowired
    private ShopService shopService;
    @Autowired
    private MiddleCountService middleCountService;
    @Autowired
    private CommodityService commodityService;

    @GetMapping("{id}")
    @AuthRequired(roles = {"user", "sell", "admin"})
    public R selectOne(@PathVariable Integer id, HttpServletRequest request) {
        Orders order = orderService.getById(id);
        AuthContextUtil.requireCondition(order != null, "订单不存在");
        assertOrderAccess(request, order);
        return success(order);
    }

    @GetMapping("user/{userId}")
    @AuthRequired(roles = {"user"})
    public R selectByUserID(@RequestParam("page") long page, @PathVariable Integer userId, HttpServletRequest request) {
        AuthContextUtil.requireSelfOrAdmin(request, userId, "无权查看其他用户订单");
        Page<OrdersInfo> orderPage = new Page<>(page, 20);
        return success(this.orderService.pageByUserId(orderPage, userId));
    }

    @GetMapping("shop/{shopId}")
    @AuthRequired(roles = {"sell"})
    public R selectByShopID(@RequestParam("page") long page, @PathVariable Integer shopId, HttpServletRequest request) {
        assertSellerOwnsShop(request, shopId, "无权查看其他店铺订单");
        return success(this.orderService.page(new Page<>(page, 20),
                new LambdaQueryWrapper<Orders>()
                        .eq(Orders::getShopId, shopId)
                        .ge(Orders::getCreatTime, DISPLAY_ORDER_START_TIME)
                        .le(Orders::getCreatTime, new Date())
                        .and(wrapper -> wrapper.isNull(Orders::getEndTime).or()
                                .ge(Orders::getEndTime, DISPLAY_ORDER_START_TIME).le(Orders::getEndTime, new Date()))
                        .between(Orders::getStatus, OrderStatusUtil.PENDING_SHIPMENT, OrderStatusUtil.COMPLETED)));
    }

    @GetMapping("seller/current")
    @AuthRequired(roles = {"sell"})
    public R selectCurrentSellerOrders(@RequestParam("page") long page, HttpServletRequest request) {
        Integer sellerId = AuthContextUtil.getUserId(request);
        Shop shop = shopService.getOne(new LambdaQueryWrapper<Shop>().eq(Shop::getSellerId, sellerId).last("limit 1"));
        AuthContextUtil.requireCondition(shop != null, "店铺不存在");
        return success(this.orderService.page(new Page<>(page, 20),
                new LambdaQueryWrapper<Orders>()
                        .eq(Orders::getShopId, shop.getId())
                        .ge(Orders::getCreatTime, DISPLAY_ORDER_START_TIME)
                        .le(Orders::getCreatTime, new Date())
                        .and(wrapper -> wrapper.isNull(Orders::getEndTime).or()
                                .ge(Orders::getEndTime, DISPLAY_ORDER_START_TIME).le(Orders::getEndTime, new Date()))
                        .between(Orders::getStatus, OrderStatusUtil.PENDING_SHIPMENT, OrderStatusUtil.COMPLETED)));
    }

    @GetMapping
    @AuthRequired(roles = {"admin"})
    public R selectAll(@RequestParam("page") long page) {
        return success(this.orderService.pageByStatus(new Page<>(page, 20), OrderStatusUtil.COMPLETED));
    }

    @PostMapping("update")
    @AuthRequired(roles = {"user", "sell", "admin"})
    @Transactional(rollbackFor = Exception.class)
    public R update(@RequestBody Orders orders, HttpServletRequest request) {
        Orders current = orderService.getById(orders.getId());
        AuthContextUtil.requireCondition(current != null, "订单不存在");
        assertOrderAccess(request, current);

        Integer targetStatus = orders.getStatus();
        AuthContextUtil.requireCondition(targetStatus != null, "订单状态不能为空");
        validateStatusTransition(request, current, targetStatus);

        Orders updated = new Orders();
        updated.setId(current.getId());
        updated.setUserId(current.getUserId());
        updated.setShopId(current.getShopId());
        updated.setCommodityId(current.getCommodityId());
        updated.setQuantity(current.getQuantity());
        updated.setAmount(current.getAmount());
        updated.setCreatTime(current.getCreatTime());
        updated.setCanReturn(current.getCanReturn());
        updated.setStatus(targetStatus);
        updated.setEndTime(current.getEndTime());

        if (targetStatus == OrderStatusUtil.RETURN_REVIEWING && current.getCanReturn() == 1) {
            return failed("订单已超过可退货时间");
        }

        if (targetStatus == OrderStatusUtil.CANCELED) {
            restoreInventory(current);
            updated.setEndTime(new Date());
        } else if (targetStatus == OrderStatusUtil.REFUNDED) {
            refundOrder(current);
            restoreInventory(current);
            updated.setEndTime(new Date());
        } else if (targetStatus == OrderStatusUtil.COMPLETED) {
            updated.setEndTime(new Date());
        }

        log.info("订单状态更新: orderId={}, from={}, to={}, role={}",
                current.getId(),
                OrderStatusUtil.getLabel(current.getStatus()),
                OrderStatusUtil.getLabel(targetStatus),
                AuthContextUtil.getRole(request));
        return success(this.orderService.updateById(updated));
    }

    @PostMapping("pay")
    @AuthRequired(roles = {"user"})
    @Transactional(rollbackFor = Exception.class)
    public R payOrders(@RequestBody List<Orders> orders, HttpServletRequest request) {
        AuthContextUtil.requireCondition(!orders.isEmpty(), "订单不能为空");
        User user = userService.getById(orders.get(0).getUserId());
        AuthContextUtil.requireCondition(user != null, "用户不存在");
        AuthContextUtil.requireSelfOrAdmin(request, user.getId(), "无权支付其他用户订单");
        double sum = 0;
        for (Orders order : orders) {
            Orders current = orderService.getById(order.getId());
            AuthContextUtil.requireCondition(current != null, "订单不存在");
            AuthContextUtil.requireSelfOrAdmin(request, current.getUserId(), "无权支付其他用户订单");
            AuthContextUtil.requireCondition(current.getStatus() == OrderStatusUtil.PENDING_PAYMENT, "仅待支付订单可以付款");
            sum += current.getAmount();
        }
        if (user.getWallet() < sum) {
            return failed("余额不足");
        }
        for (Orders order : orders) {
            Orders current = orderService.getById(order.getId());
            MiddleCount middleCount = new MiddleCount();
            middleCount.setOrderId(current.getId());
            middleCount.setUserId(user.getId());
            middleCount.setAmount(current.getAmount());
            middleCount.setSellerId(shopService.getById(current.getShopId()).getSellerId());
            if (middleCountService.getMiddleCountByOrderId(current.getId()) == null) {
                middleCountService.save(middleCount);
            }
            user.setWallet(user.getWallet() - current.getAmount());
            current.setStatus(OrderStatusUtil.PENDING_SHIPMENT);
            orderService.updateById(current);
        }
        log.info("订单支付完成: userId={}, orderCount={}, amount={}", user.getId(), orders.size(), sum);
        return success(userService.updateById(user));
    }

    private void assertOrderAccess(HttpServletRequest request, Orders order) {
        if (AuthContextUtil.isAdmin(request)) {
            return;
        }
        String role = AuthContextUtil.getRole(request);
        if ("user".equals(role)) {
            AuthContextUtil.requireSelfOrAdmin(request, order.getUserId(), "无权访问其他用户订单");
            return;
        }
        if ("sell".equals(role)) {
            assertSellerOwnsShop(request, order.getShopId(), "无权访问其他店铺订单");
            return;
        }
        throw new IllegalStateException("当前账号无权访问该订单");
    }

    private void assertSellerOwnsShop(HttpServletRequest request, Integer shopId, String message) {
        Shop shop = shopService.getById(shopId);
        AuthContextUtil.requireCondition(shop != null, "店铺不存在");
        AuthContextUtil.requireSelfOrAdmin(request, shop.getSellerId(), message);
    }

    private void validateStatusTransition(HttpServletRequest request, Orders current, Integer targetStatus) {
        if (AuthContextUtil.isAdmin(request)) {
            return;
        }
        String role = AuthContextUtil.getRole(request);
        Integer currentStatus = current.getStatus();
        if ("user".equals(role)) {
            boolean allowed = (currentStatus == OrderStatusUtil.PENDING_PAYMENT && targetStatus == OrderStatusUtil.CANCELED)
                    || ((currentStatus == OrderStatusUtil.IN_TRANSIT || currentStatus == OrderStatusUtil.RECEIVED)
                    && targetStatus == OrderStatusUtil.RETURN_REVIEWING)
                    || (currentStatus == OrderStatusUtil.RETURN_REVIEWING && targetStatus == OrderStatusUtil.COMPLETED)
                    || ((currentStatus == OrderStatusUtil.IN_TRANSIT
                    || currentStatus == OrderStatusUtil.RECEIVED
                    || currentStatus == OrderStatusUtil.RETURN_REJECTED
                    || currentStatus == OrderStatusUtil.REFUNDED)
                    && targetStatus == OrderStatusUtil.COMPLETED);
            AuthContextUtil.requireCondition(allowed, "当前订单状态不允许执行该操作");
            return;
        }
        if ("sell".equals(role)) {
            boolean allowed = (currentStatus == OrderStatusUtil.PENDING_SHIPMENT && targetStatus == OrderStatusUtil.IN_TRANSIT)
                    || (currentStatus == OrderStatusUtil.RETURN_REVIEWING
                    && (targetStatus == OrderStatusUtil.REFUNDED || targetStatus == OrderStatusUtil.RETURN_REJECTED));
            AuthContextUtil.requireCondition(allowed, "当前订单状态不允许执行该操作");
            return;
        }
        throw new IllegalStateException("当前账号无权修改该订单状态");
    }

    private void refundOrder(Orders current) {
        MiddleCount middleCount = middleCountService.getMiddleCountByOrderId(current.getId());
        if (middleCount != null) {
            User user = userService.getById(current.getUserId());
            AuthContextUtil.requireCondition(user != null, "用户不存在");
            user.setWallet(user.getWallet() + middleCount.getAmount());
            userService.updateById(user);
            middleCountService.removeById(middleCount.getId());
        }
    }

    private void restoreInventory(Orders current) {
        Commodity commodity = commodityService.getById(current.getCommodityId());
        AuthContextUtil.requireCondition(commodity != null, "商品不存在");
        commodity.setInventory(commodity.getInventory() + current.getQuantity());
        commodityService.updateById(commodity);
    }
    private static Date buildDisplayOrderStartTime() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2022, Calendar.JANUARY, 1, 0, 0, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }
}
