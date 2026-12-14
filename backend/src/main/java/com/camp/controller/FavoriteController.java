package com.camp.controller;

import com.camp.common.Result;
import com.camp.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** 收藏控制器（需登录） */
@RestController
@RequestMapping("/user/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    /** 切换收藏状态 */
    @PostMapping("/toggle")
    public Result<Map<String, Object>> toggle(@RequestBody Map<String, Integer> body,
                                              @RequestAttribute("userId") Integer userId) {
        Integer campId = body.get("campId");
        boolean fav = favoriteService.toggle(userId, campId);
        Map<String, Object> data = new java.util.HashMap<>();
        data.put("favorite", fav);
        return Result.success(data);
    }

    /** 检查是否已收藏 */
    @GetMapping("/check")
    public Result<Map<String, Object>> check(@RequestParam Integer campId,
                                              @RequestAttribute("userId") Integer userId) {
        boolean fav = favoriteService.isFavorite(userId, campId);
        Map<String, Object> data = new java.util.HashMap<>();
        data.put("favorite", fav);
        return Result.success(data);
    }

    /** 我的收藏列表 */
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> myList(@RequestAttribute("userId") Integer userId) {
        return Result.success(favoriteService.myList(userId));
    }
}
