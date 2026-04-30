package com.example.SecondStore.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.SecondStore.dao.OrderDao;
import com.example.SecondStore.entity.Orders;
import com.example.SecondStore.entity.vo.OrdersInfo;
import com.example.SecondStore.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.Serializable;

@Slf4j
@Service("orderService")
public class OrderServiceImpl extends ServiceImpl<OrderDao, Orders> implements OrderService {
    @Override
    public IPage<OrdersInfo> pageByStatus(IPage<OrdersInfo> page, Serializable status) {
        return page.setRecords(this.baseMapper.getOrdersByStatus(page, status));
    }

    @Override
    public IPage<OrdersInfo> pageByUserId(IPage<OrdersInfo> page, Serializable userId) {
        return page.setRecords(this.baseMapper.getOrdersByUserId(page, userId));
    }

    @Override
    public IPage<OrdersInfo> pageForAdmin(IPage<OrdersInfo> page, String keyword, Integer status) {
        return page.setRecords(this.baseMapper.getOrdersForAdmin(page, keyword, status));
    }

    @Override
    public OrdersInfo getDetailForAdmin(Integer id) {
        return this.baseMapper.getOrderDetail(id);
    }
}
