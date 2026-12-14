package com.camp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.camp.entity.Comment;
import java.util.List;
import java.util.Map;

public interface CommentService extends IService<Comment> {
    /** 营地评论列表（带用户名/头像） */
    List<Map<String, Object>> listByCamp(Integer campId);
    /** 发表评论 */
    Comment publish(Integer userId, Comment comment);
    /** 管理端：审核通过/拒绝 */
    boolean audit(Long id, Integer status);
    /** 商户回复评论 */
    boolean reply(Long id, String reply);
}
