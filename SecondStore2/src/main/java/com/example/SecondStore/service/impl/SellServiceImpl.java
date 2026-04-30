package com.example.SecondStore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.SecondStore.dao.SellDao;
import com.example.SecondStore.entity.Sell;
import com.example.SecondStore.service.SellService;
import com.example.SecondStore.util.PasswordUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.Serializable;

@Slf4j
@Service("sellService")
public class SellServiceImpl extends ServiceImpl<SellDao, Sell> implements SellService {

    @Override
    public Sell register(Serializable name) {
        return getOne(new LambdaQueryWrapper<Sell>().eq(Sell::getName, name));
    }

    @Override
    public Sell login(Serializable name, Serializable password) {
        Sell sell = getOne(new LambdaQueryWrapper<Sell>().eq(Sell::getName, name));
        if (sell != null
                && sell.getStatus() != null
                && sell.getStatus() == 1
                && PasswordUtil.matches(String.valueOf(password), sell.getPassword())) {
            return sell;
        }
        return null;
    }
}
