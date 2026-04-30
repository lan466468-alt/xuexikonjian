package com.example.SecondStore.controller;

import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import com.example.SecondStore.config.AuthRequired;
import com.example.SecondStore.entity.Commodity;
import com.example.SecondStore.entity.CommodityPhoto;
import com.example.SecondStore.entity.Shop;
import com.example.SecondStore.service.CommodityPhotoService;
import com.example.SecondStore.service.CommodityService;
import com.example.SecondStore.service.ShopService;
import com.example.SecondStore.util.AuthContextUtil;
import com.example.SecondStore.util.Util;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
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
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("commodityPhoto")
public class CommodityPhotoController extends ApiController {
    @Autowired
    private CommodityPhotoService commodityPhotoService;
    @Autowired
    private CommodityService commodityService;
    @Autowired
    private ShopService shopService;

    @GetMapping("{commodityId}")
    public R selectByCommodityID(@PathVariable Serializable commodityId) {
        return success(this.commodityPhotoService.getPhotoByCommodityId(commodityId));
    }

    @PostMapping
    @AuthRequired(roles = {"sell"})
    @Transactional(rollbackFor = Exception.class)
    public R insert(@RequestParam("file") MultipartFile[] file,
                    @RequestParam("commodityId") Integer commodityId,
                    HttpServletRequest request) {
        if (commodityId == null) {
            return failed("商品 ID 不合法");
        }
        Commodity commodity = commodityService.getById(commodityId);
        AuthContextUtil.requireCondition(commodity != null, "商品不存在");
        assertSellerOwnsCommodity(request, commodity);
        AuthContextUtil.requireCondition(file != null && file.length > 0, "请至少上传一张商品图片");
        List<CommodityPhoto> commodityPhotoList = new ArrayList<>();
        try {
            for (MultipartFile p : file) {
                CommodityPhoto photo = new CommodityPhoto();
                photo.setCommodityId(commodityId);
                photo.setPhoto(Util.SaveImage(p));
                commodityPhotoList.add(photo);
            }
            commodity.setPhotoOne(commodityPhotoList.get(0).getPhoto());
            commodityService.updateById(commodity);
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            return failed(e.getMessage());
        }
        return success(this.commodityPhotoService.saveBatch(commodityPhotoList));
    }

    @PostMapping("update")
    @AuthRequired(roles = {"sell"})
    public R update(@RequestBody CommodityPhoto commodityPhoto, HttpServletRequest request) {
        CommodityPhoto current = commodityPhotoService.getById(commodityPhoto.getId());
        AuthContextUtil.requireCondition(current != null, "商品图片不存在");
        Commodity commodity = commodityService.getById(current.getCommodityId());
        assertSellerOwnsCommodity(request, commodity);
        commodityPhoto.setCommodityId(current.getCommodityId());
        return success(this.commodityPhotoService.updateById(commodityPhoto));
    }

    @PostMapping("delete")
    @AuthRequired(roles = {"sell"})
    @Transactional(rollbackFor = Exception.class)
    public R delete(@RequestBody CommodityPhoto commodityPhoto, HttpServletRequest request) {
        CommodityPhoto current = commodityPhotoService.getById(commodityPhoto.getId());
        AuthContextUtil.requireCondition(current != null, "商品图片不存在");
        Commodity commodity = commodityService.getById(current.getCommodityId());
        assertSellerOwnsCommodity(request, commodity);

        boolean removed = this.commodityPhotoService.removeById(current.getId());
        if (removed) {
            List<CommodityPhoto> photos = commodityPhotoService.getPhotoByCommodityId(current.getCommodityId());
            if (photos.isEmpty()) {
                commodity.setPhotoOne(null);
            } else if (current.getPhoto() != null && current.getPhoto().equals(commodity.getPhotoOne())) {
                commodity.setPhotoOne(photos.get(0).getPhoto());
            }
            commodityService.updateById(commodity);
        }
        return success(removed);
    }

    private void assertSellerOwnsCommodity(HttpServletRequest request, Commodity commodity) {
        AuthContextUtil.requireCondition(commodity != null, "商品不存在");
        Shop shop = shopService.getById(commodity.getShopId());
        AuthContextUtil.requireCondition(shop != null, "店铺不存在");
        AuthContextUtil.requireSelfOrAdmin(request, shop.getSellerId(), "无权操作其他店铺商品");
    }
}
