package com.camp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.camp.common.Result;
import com.camp.entity.*;
import com.camp.mapper.*;
import com.camp.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据统计（Dashboard）
 */
@RestController
@RequestMapping("/admin/stats")
public class StatsController {

    @Autowired private OrderService orderService;
    @Autowired private UserService userService;
    @Autowired private CampMapper campMapper;
    @Autowired private OrderMapper orderMapper;
    @Autowired private UserMapper userMapper;
    @Autowired private CommentService commentService;
    @Autowired private MerchantApplyService merchantApplyService;

    /** Dashboard 总览：4 大指标 */
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> data = new HashMap<>();
        LocalDate today = LocalDate.now();
        Date todayStart = Date.from(today.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date todayEnd = Date.from(today.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

        // 今日订单数
        Long todayOrders = orderMapper.selectCount(
            new LambdaQueryWrapper<Order>().ge(Order::getCreateTime, todayStart).lt(Order::getCreateTime, todayEnd));
        data.put("todayOrders", todayOrders);

        // 今日营收
        List<Order> todayOrderList = orderMapper.selectList(
            new LambdaQueryWrapper<Order>()
                .ge(Order::getCreateTime, todayStart).lt(Order::getCreateTime, todayEnd)
                .in(Order::getStatus, "reserved", "completed"));
        BigDecimal todayRevenue = todayOrderList.stream()
            .map(Order::getTotalPrice).filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        data.put("todayRevenue", todayRevenue);

        // 总用户数
        data.put("totalUsers", userMapper.selectCount(null));
        // 总营地数
        data.put("totalCamps", campMapper.selectCount(null));
        // 总订单数
        data.put("totalOrders", orderMapper.selectCount(null));

        return Result.success(data);
    }

    /** 近 N 天订单趋势（折线图） */
    @GetMapping("/daily")
    public Result<List<Map<String, Object>>> daily(@RequestParam(defaultValue = "7") int days) {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd");

        for (int i = days - 1; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            Date start = Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
            Date end = Date.from(d.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

            Long count = orderMapper.selectCount(
                new LambdaQueryWrapper<Order>().ge(Order::getCreateTime, start).lt(Order::getCreateTime, end));

            List<Order> dayOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                    .ge(Order::getCreateTime, start).lt(Order::getCreateTime, end)
                    .in(Order::getStatus, "reserved", "completed"));
            BigDecimal revenue = dayOrders.stream()
                .map(Order::getTotalPrice).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            Map<String, Object> item = new HashMap<>();
            item.put("date", d.format(fmt));
            item.put("orderCount", count);
            item.put("revenue", revenue);
            result.add(item);
        }
        return Result.success(result);
    }

    /** 月度预约量趋势（近12个月，原有接口保留） */
    @GetMapping("/monthly")
    public Result<List<Map<String, Object>>> monthly() {
        return Result.success(orderService.monthlyCount());
    }

    /** 热门营地预约排行（Top N 柱状图） */
    @GetMapping("/hotCamps")
    public Result<List<Map<String, Object>>> hotCamps(@RequestParam(defaultValue = "5") Integer limit) {
        return Result.success(orderService.hotCamps(limit));
    }

    /** 待办事项统计 */
    @GetMapping("/todos")
    public Result<Map<String, Object>> todos() {
        Map<String, Object> data = new HashMap<>();
        data.put("pendingMerchantApplies", merchantApplyService.count(
            new LambdaQueryWrapper<MerchantApply>().eq(MerchantApply::getStatus, 0)));
        data.put("pendingComments", commentService.count(
            new LambdaQueryWrapper<Comment>().eq(Comment::getStatus, 0)));
        data.put("pendingOrders", orderMapper.selectCount(
            new LambdaQueryWrapper<Order>().eq(Order::getStatus, "pending")));
        return Result.success(data);
    }
}
