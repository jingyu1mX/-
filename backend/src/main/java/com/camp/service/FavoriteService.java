package com.camp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.camp.entity.Favorite;
import java.util.List;
import java.util.Map;

public interface FavoriteService extends IService<Favorite> {
    /** 切换收藏（已收藏则取消，未收藏则添加），返回最终状态 true=已收藏 */
    boolean toggle(Integer userId, Integer campId);
    /** 检查是否已收藏 */
    boolean isFavorite(Integer userId, Integer campId);
    /** 我的收藏列表（JOIN 营地信息） */
    List<Map<String, Object>> myList(Integer userId);
}
