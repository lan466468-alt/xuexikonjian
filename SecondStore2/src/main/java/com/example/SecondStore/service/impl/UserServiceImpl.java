package com.example.SecondStore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.SecondStore.dao.UserDao;
import com.example.SecondStore.entity.User;
import com.example.SecondStore.service.UserService;
import com.example.SecondStore.util.PasswordUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.Serializable;

@Slf4j
@Service("userService")
public class UserServiceImpl extends ServiceImpl<UserDao, User> implements UserService {

    @Override
    public User register(Serializable name) {
        return getOne(new LambdaQueryWrapper<User>().eq(User::getName, name));
    }

    @Override
    public User login(Serializable name, Serializable password) {
        User user = getOne(new LambdaQueryWrapper<User>().eq(User::getName, name));
        if (user != null
                && user.getStatus() != null
                && user.getStatus() == 1
                && PasswordUtil.matches(String.valueOf(password), user.getPassword())) {
            return user;
        }
        return null;
    }
}
