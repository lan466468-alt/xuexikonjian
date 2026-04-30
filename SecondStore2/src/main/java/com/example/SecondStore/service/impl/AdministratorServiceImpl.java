package com.example.SecondStore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.SecondStore.dao.AdministratorDao;
import com.example.SecondStore.entity.Administrator;
import com.example.SecondStore.service.AdministratorService;
import com.example.SecondStore.util.PasswordUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.Serializable;

@Slf4j
@Service("administratorService")
public class AdministratorServiceImpl extends ServiceImpl<AdministratorDao, Administrator> implements AdministratorService {
    @Override
    public Administrator login(Serializable name, Serializable password) {
        Administrator administrator = getOne(new LambdaQueryWrapper<Administrator>().eq(Administrator::getName, name));
        if (administrator != null && PasswordUtil.matches(String.valueOf(password), administrator.getPassword())) {
            return administrator;
        }
        return null;
    }
}
