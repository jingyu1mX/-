package com.camp.controller.merchant;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.camp.common.Result;
import com.camp.entity.Camp;
import com.camp.entity.Comment;
import com.camp.mapper.CampMapper;
import com.camp.mapper.CommentMapper;
import com.camp.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** 商户-评论管理 */
@RestController
@RequestMapping("/merchant/comment")
public class MerchantCommentController {

    @Autowired
    private CommentService commentService;
    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private CampMapper campMapper;

    /** 我营地的所有评论（分页） */
    @GetMapping("/list")
    public Result<Page<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer status,
            @RequestAttribute("userId") Integer merchantId) {
        LambdaQueryWrapper<Camp> campQ = new LambdaQueryWrapper<>();
        campQ.eq(Camp::getMerchantId, merchantId).select(Camp::getId, Camp::getName);
        List<Camp> myCamps = campMapper.selectList(campQ);
        List<Integer> campIds = myCamps.stream().map(Camp::getId).collect(Collectors.toList());
        Map<Integer, String> campNameMap = new HashMap<>();
        myCamps.forEach(c -> campNameMap.put(c.getId(), c.getName()));

        if (campIds.isEmpty()) {
            return Result.success(new Page<>(page, pageSize));
        }

        LambdaQueryWrapper<Comment> q = new LambdaQueryWrapper<>();
        q.in(Comment::getCampId, campIds);
        if (status != null) q.eq(Comment::getStatus, status);
        q.orderByDesc(Comment::getCreateTime);
        Page<Comment> pageResult = commentMapper.selectPage(new Page<>(page, pageSize), q);

        Page<Map<String, Object>> voPage = new Page<>(pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal());
        voPage.setRecords(pageResult.getRecords().stream().map(c -> {
            Map<String, Object> vo = new HashMap<>();
            vo.put("id", c.getId());
            vo.put("campId", c.getCampId());
            vo.put("campName", campNameMap.getOrDefault(c.getCampId(), ""));
            vo.put("rating", c.getRating());
            vo.put("content", c.getContent());
            vo.put("merchantReply", c.getMerchantReply());
            vo.put("status", c.getStatus());
            vo.put("createTime", c.getCreateTime());
            return vo;
        }).collect(Collectors.toList()));
        return Result.success(voPage);
    }

    /** 商户回复评论 */
    @PostMapping("/{id}/reply")
    public Result<Void> reply(@PathVariable Long id,
                               @RequestBody Map<String, String> body,
                               @RequestAttribute("userId") Integer merchantId) {
        Comment c = commentMapper.selectById(id);
        if (c == null) return Result.error("评论不存在");
        Camp camp = campMapper.selectById(c.getCampId());
        if (camp == null || camp.getMerchantId() == null || !camp.getMerchantId().equals(merchantId)) {
            return Result.error("无权限回复该评论");
        }
        String reply = body.get("merchantReply");
        if (reply == null || reply.trim().isEmpty()) return Result.error("回复内容不能为空");
        return commentService.reply(id, reply) ? Result.success() : Result.error("回复失败");
    }
}
