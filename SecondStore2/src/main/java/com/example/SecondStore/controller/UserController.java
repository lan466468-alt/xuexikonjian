package com.example.SecondStore.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.SecondStore.config.AuthRequired;
import com.example.SecondStore.entity.User;
import com.example.SecondStore.service.UserService;
import com.example.SecondStore.util.AuthContextUtil;
import com.example.SecondStore.util.PasswordUtil;
import com.example.SecondStore.util.TokenUtil;
import com.example.SecondStore.util.Util;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.Serializable;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("user")
public class UserController extends ApiController {
    @Autowired
    private UserService userService;
    @Autowired
    private TokenUtil tokenUtil;

    @GetMapping
    @AuthRequired(roles = {"admin"})
    public R selectAll(@RequestParam("page") long page, @RequestParam(name = "status", required = false) Serializable status) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        return success(this.userService.page(new Page<>(page, 20), wrapper));
    }

    @PostMapping()
    @AuthRequired(roles = {"admin"})
    public R selectList(@RequestBody Map<String, String> map) {
        return success(this.userService.list(new QueryWrapper<User>().allEq(map)));
    }

    @GetMapping("{id}")
    @AuthRequired(roles = {"user", "admin"})
    public R selectOne(@PathVariable Integer id, HttpServletRequest request) {
        AuthContextUtil.requireSelfOrAdmin(request, id, "无权查看其他用户资料");
        return success(this.userService.getById(id));
    }

    @PostMapping("/register")
    public R insert(@RequestBody User user) {
        if (userService.register(user.getName()) != null) {
            return failed("该用户名已被注册");
        }
        user.setPassword(PasswordUtil.encode(user.getPassword()));
        user.setStatus(1);
        if (user.getWallet() == null) {
            user.setWallet(0D);
        }
        if (user.getPoints() == null) {
            user.setPoints(0D);
        }
        return success(this.userService.save(user));
    }

    @PostMapping("update")
    @AuthRequired(roles = {"user", "admin"})
    public R update(@RequestBody User user, HttpServletRequest request) {
        AuthContextUtil.requireSelfOrAdmin(request, user.getId(), "无权修改其他用户资料");
        return success(this.userService.updateById(user));
    }

    @PostMapping("avatar")
    @AuthRequired(roles = {"user", "admin"})
    public R uploadAvatar(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return failed("请选择要上传的头像");
        }
        try {
            return success(Util.SaveImage(file));
        } catch (IOException e) {
            log.error("头像上传失败", e);
            return failed("头像上传失败");
        }
    }

    @PostMapping("password")
    @AuthRequired(roles = {"user"})
    public R changePassword(@RequestBody Map<String, String> payload, HttpServletRequest request) {
        Integer userId = AuthContextUtil.getUserId(request);
        User current = userService.getById(userId);
        if (current == null) {
            return failed("当前用户不存在");
        }

        String oldPassword = payload.get("oldPassword");
        String newPassword = payload.get("newPassword");
        if (oldPassword == null || oldPassword.trim().isEmpty() || newPassword == null || newPassword.trim().isEmpty()) {
            return failed("原密码和新密码不能为空");
        }
        if (!PasswordUtil.matches(oldPassword, current.getPassword())) {
            return failed("原密码不正确");
        }
        if (PasswordUtil.matches(newPassword, current.getPassword())) {
            return failed("新密码不能与当前密码一致");
        }

        current.setPassword(PasswordUtil.encode(newPassword));
        return success(userService.updateById(current));
    }

    @PostMapping("delete")
    @AuthRequired(roles = {"admin"})
    public R delete(@RequestParam User user) {
        return success(this.userService.removeById(user.getId()));
    }

    @PostMapping("login")
    public R login(@RequestBody User user) {
        if ((user = userService.login(user.getName(), user.getPassword())) != null) {
            if (user.getStatus() == 1) {
                user.setPassword(null);
                user.setToken(tokenUtil.createToken("user", user.getId()));
                return success(user);
            } else if (user.getStatus() == 0) {
                return failed("账号审核中，请耐心等待");
            } else {
                return failed("该账号审核失败，请注册新账号");
            }
        }
        return failed("用户名或密码错误");
    }
}
