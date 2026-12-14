package com.camp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.camp.entity.Camp;
import com.camp.entity.Comment;
import com.camp.entity.User;
import com.camp.mapper.CampMapper;
import com.camp.mapper.CommentMapper;
import com.camp.mapper.UserMapper;
import com.camp.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    @Autowired
    private CampMapper campMapper;
    @Autowired
    private UserMapper userMapper;

    @Override
    public List<Map<String, Object>> listByCamp(Integer campId) {
        LambdaQueryWrapper<Comment> q = new LambdaQueryWrapper<>();
        q.eq(Comment::getCampId, campId).eq(Comment::getStatus, 1).orderByDesc(Comment::getCreateTime);
        List<Comment> comments = list(q);

        List<Map<String, Object>> result = new ArrayList<>();
        for (Comment c : comments) {
            User u = userMapper.selectById(c.getUserId());
            Map<String, Object> item = new HashMap<>();
            item.put("id", c.getId());
            item.put("rating", c.getRating());
            item.put("content", c.getContent());
            item.put("createTime", c.getCreateTime());
            item.put("userName", u != null ? (u.getName() != null ? u.getName() : u.getUsername()) : "匿名用户");
            item.put("userAvatar", u != null ? u.getAvatar() : null);
            result.add(item);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Comment publish(Integer userId, Comment comment) {
        comment.setUserId(userId);
        comment.setStatus(1); // 暂时直接通过，可改审核制
        save(comment);
        // 更新营地评论数 & 平均分
        Camp camp = campMapper.selectById(comment.getCampId());
        if (camp != null) {
            campMapper.incCommentCount(comment.getCampId(), 1);
            // 重新聚合 avg_rating
            Double avg = this.baseMapper.selectList(
                new LambdaQueryWrapper<Comment>().eq(Comment::getCampId, comment.getCampId()).eq(Comment::getStatus, 1)
            ).stream().mapToInt(Comment::getRating).average().orElse(0.0);
            // 只更新评分字段，避免把刚自增的 comment_count 覆盖回旧值
            Camp upd = new Camp();
            upd.setId(camp.getId());
            upd.setAvgRating(java.math.BigDecimal.valueOf(Math.round(avg * 10.0) / 10.0));
            campMapper.updateById(upd);
        }
        return comment;
    }

    @Override
    public boolean audit(Long id, Integer status) {
        Comment c = getById(id);
        if (c == null) return false;
        c.setStatus(status);
        return updateById(c);
    }

    @Override
    public boolean reply(Long id, String reply) {
        Comment c = getById(id);
        if (c == null) return false;
        c.setMerchantReply(reply);
        return updateById(c);
    }
}
