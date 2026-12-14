package com.camp.controller;

import com.camp.common.PageResult;
import com.camp.common.Result;
import com.camp.entity.Order;
import com.camp.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 管理员-订单管理
 */
@RestController
@RequestMapping("/admin/order")
public class AdminOrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 全量订单查询
     */
    @GetMapping("/list")
    public Result<PageResult<Order>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        return Result.success(orderService.findPage(page, pageSize, status, keyword));
    }

    /**
     * 订单详情
     */
    @GetMapping("/{id}")
    public Result<Order> detail(@PathVariable Integer id) {
        Order order = orderService.findById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }

    /**
     * 手动修改订单状态
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        String status = body.get("status");
        if (orderService.updateStatus(id, status)) {
            return Result.success();
        }
        return Result.error("操作失败");
    }
}
