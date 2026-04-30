package com.example.SecondStore.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.SecondStore.entity.Orders;
import com.example.SecondStore.entity.vo.OrdersInfo;

import java.io.Serializable;

public interface OrderService extends IService<Orders> {
    IPage<OrdersInfo> pageByStatus(IPage<OrdersInfo> page, Serializable status);

    IPage<OrdersInfo> pageByUserId(IPage<OrdersInfo> page, Serializable userId);

    IPage<OrdersInfo> pageForAdmin(IPage<OrdersInfo> page, String keyword, Integer status);

    OrdersInfo getDetailForAdmin(Integer id);
}
