package com.camp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.camp.entity.Camp;
import com.camp.entity.Favorite;
import com.camp.mapper.CampMapper;
import com.camp.mapper.FavoriteMapper;
import com.camp.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {

    @Autowired
    private CampMapper campMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggle(Integer userId, Integer campId) {
        LambdaQueryWrapper<Favorite> q = new LambdaQueryWrapper<>();
        q.eq(Favorite::getUserId, userId).eq(Favorite::getCampId, campId);
        Favorite fav = getOne(q);
        Camp camp = campMapper.selectById(campId);
        if (camp == null) throw new RuntimeException("营地不存在");

        if (fav != null) {
            removeById(fav.getId());
            campMapper.incFavoriteCount(campId, -1);
            return false;
        } else {
            Favorite newFav = new Favorite();
            newFav.setUserId(userId);
            newFav.setCampId(campId);
            save(newFav);
            campMapper.incFavoriteCount(campId, 1);
            return true;
        }
    }

    @Override
    public boolean isFavorite(Integer userId, Integer campId) {
        LambdaQueryWrapper<Favorite> q = new LambdaQueryWrapper<>();
        q.eq(Favorite::getUserId, userId).eq(Favorite::getCampId, campId);
        return count(q) > 0;
    }

    @Override
    public List<Map<String, Object>> myList(Integer userId) {
        LambdaQueryWrapper<Favorite> q = new LambdaQueryWrapper<>();
        q.eq(Favorite::getUserId, userId).orderByDesc(Favorite::getCreateTime);
        List<Favorite> favs = list(q);

        List<Map<String, Object>> result = new ArrayList<>();
        for (Favorite f : favs) {
            Camp camp = campMapper.findById(f.getCampId());
            if (camp != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("favoriteId", f.getId());
                item.put("camp", camp);
                item.put("createTime", f.getCreateTime());
                result.add(item);
            }
        }
        return result;
    }
}
