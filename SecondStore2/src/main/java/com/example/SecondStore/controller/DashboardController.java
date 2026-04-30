package com.example.SecondStore.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import com.example.SecondStore.config.AuthRequired;
import com.example.SecondStore.entity.Commodity;
import com.example.SecondStore.entity.Orders;
import com.example.SecondStore.entity.Sell;
import com.example.SecondStore.entity.Shop;
import com.example.SecondStore.entity.User;
import com.example.SecondStore.service.CommodityService;
import com.example.SecondStore.service.OrderService;
import com.example.SecondStore.service.SellService;
import com.example.SecondStore.service.ShopService;
import com.example.SecondStore.service.UserService;
import com.example.SecondStore.util.AuthContextUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Comparator;
import java.util.Calendar;
import java.util.Date;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("dashboard")
public class DashboardController extends ApiController {
    private static final Date DISPLAY_ORDER_START_TIME = buildDisplayOrderStartTime();

    @Autowired
    private UserService userService;
    @Autowired
    private SellService sellService;
    @Autowired
    private CommodityService commodityService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private ShopService shopService;

    @GetMapping("admin")
    @AuthRequired(roles = {"admin"})
    public R adminDashboard() {
        Map<String, Object> data = new HashMap<>();
        List<Orders> visibleOrders = filterVisibleOrders(orderService.list());

        long activeUserCount = userService.count(new QueryWrapper<User>().eq("status", 1));
        long pendingUserAuditCount = userService.count(new QueryWrapper<User>().eq("status", 0));
        long activeSellerCount = sellService.count(new QueryWrapper<Sell>().eq("status", 1));
        long pendingSellerAuditCount = sellService.count(new QueryWrapper<Sell>().eq("status", 0));
        long publishedCommodityCount = commodityService.count(new QueryWrapper<Commodity>().eq("status", 1));
        long pendingCommodityAuditCount = commodityService.count(new QueryWrapper<Commodity>().eq("status", 0));
        long completedOrderCount = visibleOrders.stream().filter(order -> Objects.equals(order.getStatus(), 8)).count();
        long refundOrderCount = visibleOrders.stream().filter(order -> Objects.equals(order.getStatus(), 6)).count();

        double grossMerchandiseVolume = visibleOrders.stream()
                .filter(order -> Arrays.asList(2, 3, 4, 5, 7, 8).contains(order.getStatus()))
                .mapToDouble(Orders::getAmount)
                .sum();

        List<Orders> recentOrders = visibleOrders.stream()
                .sorted(Comparator.comparing(Orders::getCreatTime, Comparator.nullsLast(Date::compareTo)).reversed())
                .limit(6)
                .collect(Collectors.toList());

        Map<String, Object> cards = new LinkedHashMap<>();
        cards.put("activeUserCount", activeUserCount);
        cards.put("pendingUserAuditCount", pendingUserAuditCount);
        cards.put("activeSellerCount", activeSellerCount);
        cards.put("pendingSellerAuditCount", pendingSellerAuditCount);
        cards.put("publishedCommodityCount", publishedCommodityCount);
        cards.put("pendingCommodityAuditCount", pendingCommodityAuditCount);
        cards.put("completedOrderCount", completedOrderCount);
        cards.put("refundOrderCount", refundOrderCount);
        cards.put("grossMerchandiseVolume", grossMerchandiseVolume);

        data.put("cards", cards);
        data.put("orderStatusSummary", buildStatusSummary(visibleOrders));
        data.put("sellerLevelSummary", buildSellerLevelSummary(sellService.list(new QueryWrapper<Sell>().eq("status", 1))));
        data.put("recentOrders", recentOrders);
        return success(data);
    }

    @GetMapping("seller")
    @AuthRequired(roles = {"sell"})
    public R sellerDashboard(HttpServletRequest request) {
        Integer sellerId = AuthContextUtil.getUserId(request);
        Shop shop = shopService.getOne(new QueryWrapper<Shop>().eq("seller_id", sellerId).last("limit 1"));
        AuthContextUtil.requireCondition(shop != null, "店铺不存在");

        Integer shopId = shop.getId();
        Map<String, Object> data = new HashMap<>();
        List<Orders> visibleOrders = filterVisibleOrders(orderService.list(new QueryWrapper<Orders>().eq("shop_id", shopId)));

        long publishedCommodityCount = commodityService.count(new QueryWrapper<Commodity>().eq("shop_id", shopId).eq("status", 1));
        long pendingCommodityCount = commodityService.count(new QueryWrapper<Commodity>().eq("shop_id", shopId).eq("status", 0));
        long soldOutCommodityCount = commodityService.count(new QueryWrapper<Commodity>().eq("shop_id", shopId).eq("status", 3));
        long orderCount = visibleOrders.size();
        long pendingShipmentCount = visibleOrders.stream().filter(order -> Objects.equals(order.getStatus(), 2)).count();
        long returnReviewCount = visibleOrders.stream().filter(order -> Objects.equals(order.getStatus(), 5)).count();
        long completedOrderCount = visibleOrders.stream().filter(order -> Objects.equals(order.getStatus(), 8)).count();

        double salesAmount = visibleOrders.stream()
                .filter(order -> Arrays.asList(2, 3, 4, 5, 7, 8).contains(order.getStatus()))
                .mapToDouble(Orders::getAmount)
                .sum();

        List<Orders> recentOrders = visibleOrders.stream()
                .sorted(Comparator.comparing(Orders::getCreatTime, Comparator.nullsLast(Date::compareTo)).reversed())
                .limit(6)
                .collect(Collectors.toList());

        Map<String, Object> cards = new LinkedHashMap<>();
        cards.put("publishedCommodityCount", publishedCommodityCount);
        cards.put("pendingCommodityCount", pendingCommodityCount);
        cards.put("soldOutCommodityCount", soldOutCommodityCount);
        cards.put("orderCount", orderCount);
        cards.put("pendingShipmentCount", pendingShipmentCount);
        cards.put("returnReviewCount", returnReviewCount);
        cards.put("completedOrderCount", completedOrderCount);
        cards.put("salesAmount", salesAmount);
        cards.put("shopName", shop.getName());

        data.put("cards", cards);
        data.put("commodityStatusSummary", buildCommodityStatusSummary(
                commodityService.list(new QueryWrapper<Commodity>().eq("shop_id", shopId))
        ));
        data.put("orderStatusSummary", buildStatusSummary(visibleOrders));
        data.put("recentOrders", recentOrders);
        return success(data);
    }

    private List<Orders> filterVisibleOrders(List<Orders> orders) {
        Date now = new Date();
        return orders.stream()
                .filter(order -> order.getCreatTime() == null || !order.getCreatTime().before(DISPLAY_ORDER_START_TIME))
                .filter(order -> order.getCreatTime() == null || !order.getCreatTime().after(now))
                .filter(order -> order.getEndTime() == null || !order.getEndTime().before(DISPLAY_ORDER_START_TIME))
                .filter(order -> order.getEndTime() == null || !order.getEndTime().after(now))
                .collect(Collectors.toList());
    }

    private static Date buildDisplayOrderStartTime() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2022, Calendar.JANUARY, 1, 0, 0, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    private List<Map<String, Object>> buildSellerLevelSummary(List<Sell> sellers) {
        return sellers.stream()
                .collect(Collectors.groupingBy(item -> String.valueOf(item.getLevel()), TreeMap::new, Collectors.counting()))
                .entrySet()
                .stream()
                .map(entry -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("label", "Lv." + entry.getKey());
                    item.put("value", entry.getValue());
                    return item;
                })
                .collect(Collectors.toList());
    }

    private List<Map<String, Object>> buildCommodityStatusSummary(List<Commodity> commodities) {
        Map<Integer, String> labels = new LinkedHashMap<>();
        labels.put(0, "待审核");
        labels.put(1, "已上架");
        labels.put(3, "已下架");

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<Integer, String> entry : labels.entrySet()) {
            long count = commodities.stream().filter(item -> Objects.equals(item.getStatus(), entry.getKey())).count();
            Map<String, Object> item = new HashMap<>();
            item.put("label", entry.getValue());
            item.put("value", count);
            result.add(item);
        }
        return result;
    }

    private List<Map<String, Object>> buildStatusSummary(List<Orders> orders) {
        Map<Integer, String> labels = new LinkedHashMap<>();
        labels.put(0, "待支付");
        labels.put(2, "待发货");
        labels.put(3, "运输中");
        labels.put(4, "已收货");
        labels.put(5, "退货审核中");
        labels.put(6, "已退款");
        labels.put(8, "已完成");

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<Integer, String> entry : labels.entrySet()) {
            long count = orders.stream().filter(item -> Objects.equals(item.getStatus(), entry.getKey())).count();
            Map<String, Object> item = new HashMap<>();
            item.put("label", entry.getValue());
            item.put("value", count);
            result.add(item);
        }
        return result;
    }
}
