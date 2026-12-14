package com.camp.controller.merchant;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.camp.common.Result;
import com.camp.entity.Camp;
import com.camp.entity.Comment;
import com.camp.entity.Order;
import com.camp.mapper.CampMapper;
import com.camp.mapper.CommentMapper;
import com.camp.mapper.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** 商户-工作台统计 */
@RestController
@RequestMapping("/merchant/stats")
public class MerchantStatsController {

    @Autowired
    private CampMapper campMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private CommentMapper commentMapper;

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview(@RequestAttribute("userId") Integer merchantId) {
        List<Integer> campIds = campMapper.selectList(
                new LambdaQueryWrapper<Camp>().eq(Camp::getMerchantId, merchantId).select(Camp::getId))
                .stream().map(Camp::getId).collect(Collectors.toList());

        Map<String, Object> data = new HashMap<>();
        LambdaQueryWrapper<Camp> campAll = new LambdaQueryWrapper<>();
        campAll.eq(Camp::getMerchantId, merchantId);
        data.put("campCount", campMapper.selectCount(campAll));

        LambdaQueryWrapper<Camp> campOnline = new LambdaQueryWrapper<>();
        campOnline.eq(Camp::getMerchantId, merchantId).eq(Camp::getStatus, 1);
        data.put("onlineCount", campMapper.selectCount(campOnline));

        LambdaQueryWrapper<Camp> campOffline = new LambdaQueryWrapper<>();
        campOffline.eq(Camp::getMerchantId, merchantId).eq(Camp::getStatus, 0);
        data.put("offlineCount", campMapper.selectCount(campOffline));

        if (campIds.isEmpty()) {
            data.put("orderCount", 0);
            data.put("pendingOrderCount", 0);
            data.put("commentCount", 0);
            data.put("pendingCommentCount", 0);
        } else {
            LambdaQueryWrapper<Order> orderAll = new LambdaQueryWrapper<>();
            orderAll.in(Order::getCampId, campIds);
            data.put("orderCount", orderMapper.selectCount(orderAll));

            LambdaQueryWrapper<Order> orderPending = new LambdaQueryWrapper<>();
            orderPending.in(Order::getCampId, campIds).eq(Order::getStatus, "待支付");
            data.put("pendingOrderCount", orderMapper.selectCount(orderPending));

            LambdaQueryWrapper<Comment> commentAll = new LambdaQueryWrapper<>();
            commentAll.in(Comment::getCampId, campIds);
            data.put("commentCount", commentMapper.selectCount(commentAll));

            LambdaQueryWrapper<Comment> commentPending = new LambdaQueryWrapper<>();
            commentPending.in(Comment::getCampId, campIds).isNull(Comment::getMerchantReply);
            data.put("pendingCommentCount", commentMapper.selectCount(commentPending));
        }
        return Result.success(data);
    }
}
