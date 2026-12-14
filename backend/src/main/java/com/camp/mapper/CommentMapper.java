package com.camp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.camp.entity.Comment;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface CommentMapper extends BaseMapper<Comment> {
    /** 按 camp 查评论（带用户信息 JOIN） */
    List<Comment> findByCampId(@Param("campId") Integer campId);
    /** 重新聚合 avg_rating / comment_count */
    int updateCampRating(@Param("campId") Integer campId);
}
