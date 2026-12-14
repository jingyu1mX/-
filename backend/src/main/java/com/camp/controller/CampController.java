package com.camp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.camp.common.PageResult;
import com.camp.common.Result;
import com.camp.entity.Camp;
import com.camp.entity.CampItem;
import com.camp.mapper.CampItemMapper;
import com.camp.service.CampService;
import com.camp.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 营地：列表、详情、搜索（前台用户端）
 */
@RestController
@RequestMapping("/camp")
public class CampController {

    @Autowired
    private CampService campService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CampItemMapper campItemMapper;

    /**
     * 某营地可租借的物品列表（前台展示）
     */
    @GetMapping("/{id}/items")
    public Result<List<CampItem>> items(@PathVariable Integer id) {
        List<CampItem> list = campItemMapper.selectList(new LambdaQueryWrapper<CampItem>()
                .eq(CampItem::getCampId, id)
                .eq(CampItem::getStatus, 1)
                .orderByAsc(CampItem::getId));
        return Result.success(list);
    }

    /**
     * 营地列表分页（支持关键词、地区、分类筛选）
     */
    @GetMapping("/list")
    public Result<PageResult<Camp>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "9") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) Integer categoryId) {
        return Result.success(campService.findList(page, pageSize, keyword, region, categoryId));
    }

    /**
     * 营地详情
     */
    @GetMapping("/detail/{id}")
    public Result<Camp> detail(@PathVariable Integer id) {
        Camp camp = campService.findById(id);
        if (camp == null) {
            return Result.error("营地不存在");
        }
        return Result.success(camp);
    }

    /**
     * 首页热门营地推荐
     */
    @GetMapping("/hot")
    public Result<List<Camp>> hot(@RequestParam(defaultValue = "6") Integer limit) {
        return Result.success(campService.findHot(limit));
    }

    /**
     * 所有地区（用于筛选）
     */
    @GetMapping("/regions")
    public Result<List<String>> regions() {
        return Result.success(campService.findAllRegions());
    }

    /**
     * 所有分类（用于筛选入口）
     */
    @GetMapping("/categories")
    public Result<?> categories() {
        return Result.success(categoryService.findAll());
    }
}
