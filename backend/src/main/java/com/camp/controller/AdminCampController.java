package com.camp.controller;

import com.camp.common.Result;
import com.camp.entity.Camp;
import com.camp.service.CampService;
import com.camp.util.FileUploadUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 管理员-营地管理
 */
@RestController
@RequestMapping("/admin/camp")
public class AdminCampController {

    @Autowired
    private CampService campService;

    @Autowired
    private FileUploadUtil fileUploadUtil;

    /**
     * 全部营地（不分页，管理列表用）
     */
    @GetMapping("/list")
    public Result<List<Camp>> list() {
        return Result.success(campService.findAll());
    }

    @GetMapping("/{id}")
    public Result<Camp> detail(@PathVariable Integer id) {
        Camp camp = campService.findById(id);
        if (camp == null) {
            return Result.error("营地不存在");
        }
        return Result.success(camp);
    }

    /**
     * 新增营地
     */
    @PostMapping
    public Result<Void> add(@RequestBody Camp camp) {
        if (campService.add(camp)) {
            return Result.success();
        }
        return Result.error("新增失败");
    }

    /**
     * 修改营地
     */
    @PutMapping
    public Result<Void> update(@RequestBody Camp camp) {
        if (campService.update(camp)) {
            return Result.success();
        }
        return Result.error("修改失败");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        if (campService.delete(id)) {
            return Result.success();
        }
        return Result.error("删除失败");
    }

    /**
     * 上下架
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Integer id, @RequestBody Map<String, Integer> body) {
        Integer status = body.get("status");
        if (campService.updateStatus(id, status)) {
            return Result.success();
        }
        return Result.error("操作失败");
    }

    /**
     * 图片上传
     */
    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        try {
            String url = fileUploadUtil.upload(file);
            return Result.success(java.util.Collections.singletonMap("url", url));
        } catch (Exception e) {
            return Result.error("上传失败：" + e.getMessage());
        }
    }
}
