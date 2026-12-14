package com.camp.service.impl;

import com.camp.common.Constants;
import com.camp.common.PageResult;
import com.camp.entity.Camp;
import com.camp.entity.CampItem;
import com.camp.entity.Order;
import com.camp.entity.OrderItem;
import com.camp.mapper.CampItemMapper;
import com.camp.mapper.CampMapper;
import com.camp.mapper.OrderItemMapper;
import com.camp.mapper.OrderMapper;
import com.camp.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private CampMapper campMapper;
    @Autowired
    private CampItemMapper campItemMapper;
    @Autowired
    private OrderItemMapper orderItemMapper;

    @Override
    public Order findById(Integer id) {
        Order order = orderMapper.findById(id);
        if (order != null) {
            List<Order> one = new ArrayList<>();
            one.add(order);
            fillItems(one);
        }
        return order;
    }

    /** 批量回填订单的租借物品明细 */
    private void fillItems(List<Order> orders) {
        if (orders == null || orders.isEmpty()) return;
        List<Integer> ids = orders.stream().map(Order::getId).collect(Collectors.toList());
        List<OrderItem> all = orderItemMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<OrderItem>()
                        .in("order_id", ids)
                        .orderByAsc("id"));
        Map<Integer, List<OrderItem>> grouped = all.stream()
                .collect(Collectors.groupingBy(OrderItem::getOrderId));
        for (Order o : orders) {
            o.setItems(grouped.getOrDefault(o.getId(), new ArrayList<>()));
        }
    }

    @Override
    public PageResult<Order> findByUserId(Integer userId, Integer page, Integer pageSize, String status) {
        HashMap<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("status", status);
        params.put("offset", (page - 1) * pageSize);
        params.put("pageSize", pageSize);
        List<Order> rows = orderMapper.findByUserId(params);
        Long total = orderMapper.countByUserId(params);
        fillItems(rows);
        return new PageResult<>(total, rows);
    }

    @Override
    public PageResult<Order> findPage(Integer page, Integer pageSize, String status, String keyword) {
        HashMap<String, Object> params = new HashMap<>();
        params.put("status", status);
        params.put("keyword", keyword);
        params.put("offset", (page - 1) * pageSize);
        params.put("pageSize", pageSize);
        List<Order> rows = orderMapper.findPage(params);
        Long total = orderMapper.countPage(params);
        fillItems(rows);
        return new PageResult<>(total, rows);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean create(Order order) {
        boolean itemOnly = Constants.ORDER_TYPE_ITEM.equals(order.getOrderType());
        if (order.getOrderType() == null || order.getOrderType().isEmpty()) {
            order.setOrderType(Constants.ORDER_TYPE_CAMP);
        }
        if (order.getCheckInDate() == null || order.getCheckOutDate() == null) {
            throw new RuntimeException(itemOnly ? "请选择取用与归还日期" : "请选择入住与离店日期");
        }
        LocalDate in = LocalDate.parse(order.getCheckInDate());
        LocalDate out = LocalDate.parse(order.getCheckOutDate());
        LocalDate today = LocalDate.now();
        if (in.isBefore(today)) throw new RuntimeException(itemOnly ? "取用日期不能早于今天" : "入住日期不能早于今天");
        if (!out.isAfter(in)) throw new RuntimeException(itemOnly ? "归还日期需晚于取用日期" : "离店日期需晚于入住日期");

        Camp camp = campMapper.selectById(order.getCampId());
        if (camp == null) throw new RuntimeException("营地不存在");
        if (!itemOnly && camp.getStatus() != 1) throw new RuntimeException("营地不存在或已下架");

        if (!itemOnly && (order.getPersonCount() == null || order.getPersonCount() < 1)) {
            throw new RuntimeException("入住人数至少1人");
        }
        if (itemOnly && (order.getPersonCount() == null || order.getPersonCount() < 1)) {
            order.setPersonCount(1);
        }

        long days = ChronoUnit.DAYS.between(in, out);

        // 计算租借物品小计，并校验物品归属与库存
        List<OrderItem> validItems = new ArrayList<>();
        BigDecimal itemTotal = BigDecimal.ZERO;
        if (order.getItems() != null) {
            for (OrderItem it : order.getItems()) {
                if (it == null || it.getItemId() == null) continue;
                int qty = it.getQuantity() == null ? 0 : it.getQuantity();
                if (qty <= 0) continue;
                CampItem ci = campItemMapper.selectById(it.getItemId());
                if (ci == null || !order.getCampId().equals(ci.getCampId()) || ci.getStatus() == null || ci.getStatus() != 1) {
                    throw new RuntimeException("租借物品不存在或已下架");
                }
                if (ci.getStock() != null && qty > ci.getStock()) {
                    throw new RuntimeException("「" + ci.getName() + "」库存不足，最多可租 " + ci.getStock() + " 件");
                }
                it.setItemName(ci.getName());
                it.setItemPrice(ci.getPrice());
                it.setQuantity(qty);
                it.setDays((int) days);
                it.setSubtotal(ci.getPrice().multiply(new BigDecimal(qty)).multiply(new BigDecimal(days)));
                itemTotal = itemTotal.add(it.getSubtotal());
                validItems.add(it);
            }
        }
        if (itemOnly && validItems.isEmpty()) {
            throw new RuntimeException("请至少选择一件租借物品");
        }

        // 仅租物品时不计营位费
        BigDecimal campTotal = itemOnly ? BigDecimal.ZERO
                : camp.getPrice().multiply(new BigDecimal(days)).multiply(new BigDecimal(order.getPersonCount()));

        order.setItemTotal(itemTotal);
        order.setTotalPrice(campTotal.add(itemTotal));
        order.setOrderNo("C" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4));
        order.setStatus(Constants.ORDER_PENDING);
        boolean ok = orderMapper.insert(order) > 0;
        if (ok && !validItems.isEmpty()) {
            for (OrderItem it : validItems) {
                it.setOrderId(order.getId());
                orderItemMapper.insert(it);
            }
        }
        return ok;
    }

    @Override
    public boolean pay(Integer id, Integer userId) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(userId)) throw new RuntimeException("订单不存在");
        if (!Constants.ORDER_PENDING.equals(order.getStatus())) throw new RuntimeException("订单状态不可支付");
        return orderMapper.updateStatus(id, Constants.ORDER_RESERVED) > 0;
    }

    @Override
    public boolean cancel(Integer id, Integer userId) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(userId)) throw new RuntimeException("订单不存在");
        if (Constants.ORDER_COMPLETED.equals(order.getStatus()) || Constants.ORDER_CANCELLED.equals(order.getStatus())) {
            throw new RuntimeException("已完成或已取消的订单不可取消");
        }
        return orderMapper.updateStatus(id, Constants.ORDER_CANCELLED) > 0;
    }

    @Override
    public boolean updateStatus(Integer id, String status) {
        return orderMapper.updateStatus(id, status) > 0;
    }

    @Override
    public List<Map<String, Object>> monthlyCount() {
        return orderMapper.monthlyCount();
    }

    @Override
    public List<Map<String, Object>> hotCamps(Integer limit) {
        return orderMapper.hotCamps(limit);
    }
}
