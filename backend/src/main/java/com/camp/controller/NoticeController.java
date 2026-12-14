package com.camp.controller;

import com.camp.common.Result;
import com.camp.entity.Notice;
import com.camp.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 公告/须知（前台）
 */
@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @GetMapping("/list")
    public Result<List<Notice>> list(@RequestParam(required = false) String type) {
        return Result.success(noticeService.findList(type));
    }

    @GetMapping("/detail/{id}")
    public Result<Notice> detail(@PathVariable Integer id) {
        Notice notice = noticeService.findById(id);
        if (notice == null) {
            return Result.error("公告不存在");
        }
        return Result.success(notice);
    }
}
