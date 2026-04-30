package com.example.SecondStore.controller;

import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.SecondStore.config.AuthRequired;
import com.example.SecondStore.entity.Commodity;
import com.example.SecondStore.entity.CommodityEvaluation;
import com.example.SecondStore.service.CommodityEvaluationService;
import com.example.SecondStore.service.CommodityService;
import com.example.SecondStore.util.AuthContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.Serializable;

@Slf4j
@RestController
@RequestMapping("commodityEvaluation")
public class CommodityEvaluationController extends ApiController {
    @Autowired
    private CommodityEvaluationService commodityEvaluationService;
    @Autowired
    private CommodityService commodityService;

    @PostMapping
    @AuthRequired(roles = {"user"})
    @Transactional(rollbackFor = Exception.class)
    public R insert(@RequestBody CommodityEvaluation commodityEvaluation, HttpServletRequest request) {
        AuthContextUtil.requireSelfOrAdmin(request, commodityEvaluation.getUserId(), "无权替其他用户发表评论");
        boolean save = this.commodityEvaluationService.save(commodityEvaluation);
        if (save) {
            Commodity commodity = commodityService.getById(commodityEvaluation.getCommodityId());
            if (commodity == null) {
                return failed("商品不存在");
            }
            commodity.setEvaluationCount(commodityEvaluationService.evaluationCount(commodity.getId()));
            commodity.setScore(commodityEvaluationService.calculateScore(commodity.getId()));
            commodityService.updateById(commodity);
            return success(true);
        }
        return failed("评论失败");
    }

    @GetMapping("/commodity/{commodityId}")
    public R getCommodityEvaluation(@PathVariable Serializable commodityId, @RequestParam("page") long page) {
        return success(this.commodityEvaluationService.getEvaluationById(new Page<>(page, 20), commodityId));
    }
}
