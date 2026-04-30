package com.example.SecondStore.task;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.SecondStore.dao.MiddleCountDao;
import com.example.SecondStore.dao.OrderDao;
import com.example.SecondStore.dao.RateDao;
import com.example.SecondStore.dao.SellDao;
import com.example.SecondStore.dao.UserDao;
import com.example.SecondStore.entity.MiddleCount;
import com.example.SecondStore.entity.Orders;
import com.example.SecondStore.entity.Sell;
import com.example.SecondStore.entity.User;
import com.example.SecondStore.util.OrderStatusUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Configuration
@EnableScheduling
public class MiddleCountTask {

    @Value("${app.order.return-window-seconds:20}")
    private long returnWindowSeconds;

    @Resource
    private MiddleCountDao middleCountDao;
    @Resource
    private OrderDao orderDao;
    @Resource
    private UserDao userDao;
    @Resource
    private SellDao sellDao;
    @Resource
    private RateDao rateDao;

    @Scheduled(cron = "0/20 * * * * ?")
    private void configureTasks() {
        QueryWrapper<MiddleCount> creatTime = new QueryWrapper<MiddleCount>()
                .le("creat_time", LocalDateTime.now().plusSeconds(-returnWindowSeconds));

        List<MiddleCount> middleCounts = middleCountDao.selectList(creatTime);
        if (middleCounts.isEmpty()) {
            return;
        }
        for (MiddleCount middleCount : middleCounts) {
            QueryWrapper<Orders> orderId = new QueryWrapper<Orders>().eq("id", middleCount.getOrderId());
            Orders orders = orderDao.selectOne(orderId);
            if (orders == null) {
                middleCountDao.deleteById(middleCount.getId());
                continue;
            }
            orders.setCanReturn(1);
            if (orders.getStatus() == OrderStatusUtil.RECEIVED) {
                orders.setStatus(OrderStatusUtil.COMPLETED);
            }
            orderDao.updateById(orders);
            User user = userDao.selectOne(new QueryWrapper<User>().eq("id", middleCount.getUserId()));
            if (user != null) {
                user.setPoints(user.getPoints() + middleCount.getAmount());
                userDao.updateById(user);
            }
            Sell sell = sellDao.selectOne(new QueryWrapper<Sell>().eq("id", middleCount.getSellerId()));
            if (sell != null) {
                Integer level = sell.getLevel();
                sell.setWallet(sell.getWallet() + middleCount.getAmount() *
                        (1 - rateDao.selectById(level).getRate()));
                sellDao.updateById(sell);
            }
            middleCountDao.deleteById(middleCount.getId());
            log.info("订单结算完成: orderId={}, sellerId={}, amount={}",
                    orders.getId(), middleCount.getSellerId(), middleCount.getAmount());
        }
    }
}
