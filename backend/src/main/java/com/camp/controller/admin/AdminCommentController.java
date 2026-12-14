package com.camp.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.camp.common.Result;
import com.camp.entity.Camp;
import com.camp.entity.Comment;
import com.camp.entity.User;
import com.camp.mapper.CampMapper;
import com.camp.mapper.UserMapper;
import com.camp.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 后台：评论管理 */
@RestController
@RequestMapping("/admin/comment")
public class AdminCommentController {

    @Autowired
    private CommentService commentService;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private CampMapper campMapper;

    /** 分页查询 */
    @GetMapping("/list")
    public Result<Map<String, Object>> list(@RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int pageSize,
                                            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Comment> q = new LambdaQueryWrapper<>();
        if (status != null) q.eq(Comment::getStatus, status);
        q.orderByDesc(Comment::getCreateTime);
        Page<Comment> p = commentService.page(new Page<>(page, pageSize), q);

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Comment c : p.getRecords()) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", c.getId());
            item.put("userId", c.getUserId());
            item.put("campId", c.getCampId());
            item.put("rating", c.getRating());
            item.put("content", c.getContent());
            item.put("status", c.getStatus());
            item.put("createTime", c.getCreateTime());

            User u = userMapper.selectById(c.getUserId());
            item.put("userName", u != null ? (u.getName() != null ? u.getName() : u.getUsername()) : "匿名用户");

            Camp camp = campMapper.findById(c.getCampId());
            item.put("campName", camp != null ? camp.getName() : "已下架营地");
            rows.add(item);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("total", p.getTotal());
        data.put("rows", rows);
        return Result.success(data);
    }

    /** 审核：0 待审核 / 1 通过 / 2 隐藏 */
    @PostMapping("/audit/{id}")
    public Result audit(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Integer status = body.get("status");
        if (status == null) return Result.error("status 不能为空");
        Comment c = commentService.getById(id);
        if (c == null) return Result.error("评论不存在");
        boolean ok = commentService.audit(id, status);
        if (ok) recalcCamp(c.getCampId());
        return ok ? Result.success() : Result.error("操作失败");
    }

    /** 删除评论 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        Comment c = commentService.getById(id);
        if (c == null) return Result.error("评论不存在");
        boolean ok = commentService.removeById(id);
        if (ok) recalcCamp(c.getCampId());
        return ok ? Result.success() : Result.error("删除失败");
    }

    /** 按当前可见评论重算营地的评论数与平均分 */
    private void recalcCamp(Integer campId) {
        LambdaQueryWrapper<Comment> q = new LambdaQueryWrapper<Comment>()
            .eq(Comment::getCampId, campId).eq(Comment::getStatus, 1);
        long visible = commentService.count(q);
        double avg = commentService.list(q).stream()
            .mapToInt(Comment::getRating).average().orElse(0.0);
        Camp upd = new Camp();
        upd.setId(campId);
        upd.setCommentCount((int) visible);
        upd.setAvgRating(java.math.BigDecimal.valueOf(Math.round(avg * 10.0) / 10.0));
        campMapper.updateById(upd);
    }
}
