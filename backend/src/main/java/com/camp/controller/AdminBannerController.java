package com.camp.controller;

import com.camp.common.Result;
import com.camp.entity.Banner;
import com.camp.service.BannerService;
import com.camp.util.FileUploadUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 管理员-轮播图管理
 */
@RestController
@RequestMapping("/admin/banner")
public class AdminBannerController {

    @Autowired
    private BannerService bannerService;

    @Autowired
    private FileUploadUtil fileUploadUtil;

    @GetMapping("/list")
    public Result<List<Banner>> list(@RequestParam(required = false) Integer status) {
        return Result.success(bannerService.findList(status));
    }

    @PostMapping
    public Result<Void> add(@RequestBody Banner banner) {
        if (bannerService.add(banner)) {
            return Result.success();
        }
        return Result.error("新增失败");
    }

    @PutMapping
    public Result<Void> update(@RequestBody Banner banner) {
        if (bannerService.update(banner)) {
            return Result.success();
        }
        return Result.error("修改失败");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        if (bannerService.delete(id)) {
            return Result.success();
        }
        return Result.error("删除失败");
    }

    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        try {
            String url = fileUploadUtil.upload(file);
            return Result.success(Collections.singletonMap("url", url));
        } catch (Exception e) {
            return Result.error("上传失败：" + e.getMessage());
        }
    }
}
