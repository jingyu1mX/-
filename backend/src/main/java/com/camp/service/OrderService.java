package com.camp.service;

import com.camp.common.PageResult;
import com.camp.entity.Order;
import java.util.List;
import java.util.Map;

public interface OrderService {
    Order findById(Integer id);
    PageResult<Order> findByUserId(Integer userId, Integer page, Integer pageSize, String status);
    PageResult<Order> findPage(Integer page, Integer pageSize, String status, String keyword);
    boolean create(Order order);
    boolean pay(Integer id, Integer userId);
    boolean cancel(Integer id, Integer userId);
    boolean updateStatus(Integer id, String status);
    List<Map<String, Object>> monthlyCount();
    List<Map<String, Object>> hotCamps(Integer limit);
}
