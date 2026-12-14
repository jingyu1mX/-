package com.camp.controller;

import com.camp.common.Result;
import com.camp.entity.Notice;
import com.camp.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员-公告管理
 */
@RestController
@RequestMapping("/admin/notice")
public class AdminNoticeController {

    @Autowired
    private NoticeService noticeService;

    @GetMapping("/list")
    public Result<List<Notice>> list(@RequestParam(required = false) String type) {
        return Result.success(noticeService.findList(type));
    }

    @PostMapping
    public Result<Void> add(@RequestBody Notice notice) {
        if (noticeService.add(notice)) {
            return Result.success();
        }
        return Result.error("新增失败");
    }

    @PutMapping
    public Result<Void> update(@RequestBody Notice notice) {
        if (noticeService.update(notice)) {
            return Result.success();
        }
        return Result.error("修改失败");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        if (noticeService.delete(id)) {
            return Result.success();
        }
        return Result.error("删除失败");
    }
}
