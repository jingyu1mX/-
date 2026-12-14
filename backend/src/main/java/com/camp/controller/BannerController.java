package com.camp.controller;

import com.camp.common.Result;
import com.camp.entity.Banner;
import com.camp.service.BannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 轮播图（前台）
 */
@RestController
@RequestMapping("/banner")
public class BannerController {

    @Autowired
    private BannerService bannerService;

    @GetMapping("/list")
    public Result<List<Banner>> list(@RequestParam(required = false) Integer status) {
        return Result.success(bannerService.findList(status != null ? status : 1));
    }
}
