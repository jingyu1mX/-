package com.camp.controller.merchant;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.camp.common.Result;
import com.camp.entity.Camp;
import com.camp.entity.Order;
import com.camp.entity.OrderItem;
import com.camp.mapper.CampMapper;
import com.camp.mapper.OrderItemMapper;
import com.camp.mapper.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** 商户-我的订单 */
@RestController
@RequestMapping("/merchant/order")
public class MerchantOrderController {

    @Autowired
    private CampMapper campMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderItemMapper orderItemMapper;

    /** 回填订单的租借物品明细 */
    private void fillItems(List<Order> rows) {
        if (rows == null || rows.isEmpty()) return;
        List<Integer> ids = rows.stream().map(Order::getId).collect(Collectors.toList());
        List<OrderItem> all = orderItemMapper.selectList(
                new QueryWrapper<OrderItem>().in("order_id", ids).orderByAsc("id"));
        Map<Integer, List<OrderItem>> grouped = all.stream()
                .collect(Collectors.groupingBy(OrderItem::getOrderId));
        rows.forEach(o -> o.setItems(grouped.getOrDefault(o.getId(), new ArrayList<>())));
    }

    /** 我营地的所有订单 */
    @GetMapping("/list")
    public Result<Page<Order>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status,
            @RequestAttribute("userId") Integer merchantId) {
        LambdaQueryWrapper<Camp> campQ = new LambdaQueryWrapper<>();
        campQ.eq(Camp::getMerchantId, merchantId).select(Camp::getId);
        List<Camp> myCamps = campMapper.selectList(campQ);
        if (myCamps.isEmpty()) {
            return Result.success(new Page<>(page, pageSize));
        }
        List<Integer> campIds = myCamps.stream().map(Camp::getId).collect(Collectors.toList());
        Page<Order> result = orderMapper.findPageByCampIds(new Page<>(page, pageSize), campIds, status);
        fillItems(result.getRecords());
        return Result.success(result);
    }

    /** 订单详情（必须是我营地的） */
    @GetMapping("/{id}")
    public Result<Order> detail(@PathVariable Integer id,
                                @RequestAttribute("userId") Integer merchantId) {
        LambdaQueryWrapper<Camp> campQ = new LambdaQueryWrapper<>();
        campQ.eq(Camp::getMerchantId, merchantId).select(Camp::getId);
        List<Integer> campIds = campMapper.selectList(campQ).stream().map(Camp::getId).collect(Collectors.toList());
        if (campIds.isEmpty()) return Result.error("订单不存在");
        Order order = orderMapper.findDetail(id, campIds);
        if (order == null) return Result.error("订单不存在");
        List<Order> one = new ArrayList<>();
        one.add(order);
        fillItems(one);
        return Result.success(order);
    }
}
