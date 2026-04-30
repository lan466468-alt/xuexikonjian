package com.example.SecondStore.task;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.SecondStore.entity.Commodity;
import com.example.SecondStore.entity.Orders;
import com.example.SecondStore.service.CommodityService;
import com.example.SecondStore.service.OrderService;
import com.example.SecondStore.util.OrderStatusUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Slf4j
@Configuration
public class OrderLifecycleTask {

    @Value("${app.order.auto-cancel-minutes:30}")
    private long autoCancelMinutes;

    @Value("${app.order.auto-complete-minutes:1440}")
    private long autoCompleteMinutes;

    @Autowired
    private OrderService orderService;

    @Autowired
    private CommodityService commodityService;

    @Scheduled(cron = "0 * * * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void processOrderLifecycle() {
        autoCancelUnpaidOrders();
        autoCompleteOrders();
    }

    private void autoCancelUnpaidOrders() {
        Date deadline = Date.from(LocalDateTime.now()
                .minusMinutes(autoCancelMinutes)
                .atZone(ZoneId.systemDefault())
                .toInstant());
        List<Orders> staleOrders = orderService.list(new QueryWrapper<Orders>()
                .eq("status", OrderStatusUtil.PENDING_PAYMENT)
                .le("creat_time", deadline));
        for (Orders order : staleOrders) {
            restoreInventory(order);
            order.setStatus(OrderStatusUtil.CANCELED);
            order.setEndTime(new Date());
            orderService.updateById(order);
            log.info("自动取消超时未支付订单: orderId={}", order.getId());
        }
    }

    private void autoCompleteOrders() {
        Date deadline = Date.from(LocalDateTime.now()
                .minusMinutes(autoCompleteMinutes)
                .atZone(ZoneId.systemDefault())
                .toInstant());
        List<Orders> completedCandidates = orderService.list(new QueryWrapper<Orders>()
                .in("status", OrderStatusUtil.RECEIVED, OrderStatusUtil.RETURN_REJECTED)
                .le("creat_time", deadline));
        for (Orders order : completedCandidates) {
            order.setStatus(OrderStatusUtil.COMPLETED);
            if (order.getEndTime() == null) {
                order.setEndTime(new Date());
            }
            orderService.updateById(order);
            log.info("自动完成订单: orderId={}", order.getId());
        }
    }

    private void restoreInventory(Orders order) {
        Commodity commodity = commodityService.getById(order.getCommodityId());
        if (commodity == null) {
            return;
        }
        commodity.setInventory(commodity.getInventory() + order.getQuantity());
        commodityService.updateById(commodity);
    }
}
