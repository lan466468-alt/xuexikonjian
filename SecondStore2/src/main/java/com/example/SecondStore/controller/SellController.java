package com.example.SecondStore.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.SecondStore.config.AuthRequired;
import com.example.SecondStore.entity.Sell;
import com.example.SecondStore.entity.Shop;
import com.example.SecondStore.service.SellService;
import com.example.SecondStore.service.ShopService;
import com.example.SecondStore.util.AuthContextUtil;
import com.example.SecondStore.util.PasswordUtil;
import com.example.SecondStore.util.TokenUtil;
import com.example.SecondStore.util.Util;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.Serializable;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("sell")
public class SellController extends ApiController {
    @Autowired
    private SellService sellService;
    @Autowired
    private ShopService shopService;
    @Autowired
    private TokenUtil tokenUtil;

    @GetMapping
    @AuthRequired(roles = {"admin"})
    public R selectAll(@RequestParam("page") long page,
                       @RequestParam(name = "status", required = false) Serializable status) {
        LambdaQueryWrapper<Sell> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Sell::getStatus, status);
        }
        return success(this.sellService.page(new Page<>(page, 20), wrapper));
    }

    @GetMapping("{id}")
    @AuthRequired(roles = {"sell", "admin"})
    public R selectOne(@PathVariable Integer id, HttpServletRequest request) {
        AuthContextUtil.requireSelfOrAdmin(request, id, "无权查看其他商家资料");
        return success(this.sellService.getById(id));
    }

    @PostMapping("/register")
    @Transactional(rollbackFor = Exception.class)
    public R insert(@RequestParam("idCardUp") MultipartFile idCardUp,
                    @RequestParam("idCardBack") MultipartFile idCardBack,
                    @RequestParam("license") MultipartFile license,
                    @RequestParam("sell") String sellJson) {
        try {
            Sell sell = new ObjectMapper().readValue(sellJson, Sell.class);
            if (sellService.register(sell.getName()) != null) {
                return failed("用户名重复");
            }
            sell.setPassword(PasswordUtil.encode(sell.getPassword()));
            try {
                sell.setIdCardUp(Util.SaveImage(idCardUp));
                sell.setIdCardBack(Util.SaveImage(idCardBack));
                sell.setLicense(Util.SaveImage(license));
            } catch (IOException e) {
                log.info(e.getMessage());
                return failed(e.getMessage());
            }
            this.sellService.save(sell);
            Shop shop = new Shop();
            shop.setSellerId(sell.getId());
            shop.setName(sell.getName());
            if (shopService.save(shop)) {
                return success(shop.getId());
            }
            return failed("店铺创建失败");
        } catch (IOException e) {
            log.error(e.getMessage());
            return failed(e.getMessage());
        }
    }

    @PostMapping
    @AuthRequired(roles = {"admin"})
    public R selectSellList(@RequestBody Map<String, String> map) {
        return success(this.sellService.list(new QueryWrapper<Sell>().allEq(map)));
    }

    @PostMapping("update")
    @AuthRequired(roles = {"sell", "admin"})
    public R update(@RequestBody Sell sell, HttpServletRequest request) {
        AuthContextUtil.requireSelfOrAdmin(request, sell.getId(), "无权修改其他商家资料");
        return success(this.sellService.updateById(sell));
    }

    @PostMapping("material")
    @AuthRequired(roles = {"sell", "admin"})
    public R uploadMaterial(@RequestParam("file") MultipartFile file,
                            @RequestParam("sellerId") Integer sellerId,
                            HttpServletRequest request) {
        AuthContextUtil.requireSelfOrAdmin(request, sellerId, "无权修改其他商家资料");
        try {
            return success(Util.SaveImage(file));
        } catch (IOException e) {
            log.error(e.getMessage());
            return failed("资质图片上传失败");
        }
    }

    @PostMapping("password")
    @AuthRequired(roles = {"sell"})
    public R changePassword(@RequestBody Map<String, String> payload, HttpServletRequest request) {
        Integer sellerId = AuthContextUtil.getUserId(request);
        Sell current = sellService.getById(sellerId);
        if (current == null) {
            return failed("当前商家不存在");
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
        return success(sellService.updateById(current));
    }

    @PostMapping("delete")
    @AuthRequired(roles = {"admin"})
    public R delete(@RequestBody Sell sell) {
        return success(this.sellService.removeById(sell.getId()));
    }

    @PostMapping("login")
    public R login(@RequestBody Sell sell) {
        if ((sell = sellService.login(sell.getName(), sell.getPassword())) != null) {
            if (sell.getStatus() == 1) {
                sell.setPassword(null);
                sell.setToken(tokenUtil.createToken("sell", sell.getId()));
                return success(sell);
            } else if (sell.getStatus() == 0) {
                return failed("账号审核中，请耐心等待");
            } else {
                return failed("该账号审核失败，请注册新账号");
            }
        }
        return failed("用户名或密码错误");
    }
}
