package com.camp.controller;

import com.camp.common.PageResult;
import com.camp.common.Result;
import com.camp.entity.Order;
import com.camp.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 订单：下单、支付、取消、我的订单
 */
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 下单
     */
    @PostMapping
    public Result<Void> create(@RequestBody Order order, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        order.setUserId(userId);
        try {
            if (orderService.create(order)) {
                return Result.success();
            }
            return Result.error("下单失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 模拟支付
     */
    @PostMapping("/{id}/pay")
    public Result<Void> pay(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        try {
            if (orderService.pay(id, userId)) {
                return Result.success();
            }
            return Result.error("支付失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 取消订单
     */
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        try {
            if (orderService.cancel(id, userId)) {
                return Result.success();
            }
            return Result.error("取消失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 我的订单（按状态分类）
     */
    @GetMapping("/my")
    public Result<PageResult<Order>> myOrders(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status,
            HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        return Result.success(orderService.findByUserId(userId, page, pageSize, status));
    }

    /**
     * 订单详情
     */
    @GetMapping("/{id}")
    public Result<Order> detail(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        Order order = orderService.findById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }
}
