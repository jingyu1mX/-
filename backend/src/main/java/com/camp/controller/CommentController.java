package com.camp.controller;

import com.camp.common.Result;
import com.camp.entity.Comment;
import com.camp.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** 评论控制器 */
@RestController
@RequestMapping("/user/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    /** 营地评论列表（公开，登录/未登录都能看） */
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list(@RequestParam Integer campId) {
        return Result.success(commentService.listByCamp(campId));
    }

    /** 发表评论（需登录） */
    @PostMapping("/publish")
    public Result<Comment> publish(@RequestBody Comment comment,
                                    @RequestAttribute("userId") Integer userId) {
        if (comment.getRating() == null || comment.getRating() < 1 || comment.getRating() > 5) {
            return Result.error("评分需在1-5之间");
        }
        if (comment.getContent() == null || comment.getContent().trim().isEmpty()) {
            return Result.error("评论内容不能为空");
        }
        return Result.success(commentService.publish(userId, comment));
    }
}
