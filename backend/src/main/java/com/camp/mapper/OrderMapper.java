package com.camp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.camp.entity.Order;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface OrderMapper extends BaseMapper<Order> {
    List<Order> findPage(Map<String, Object> params);
    Long countPage(Map<String, Object> params);
    List<Order> findByUserId(Map<String, Object> params);
    Long countByUserId(Map<String, Object> params);
    /** 仅按 id 查询（无权限过滤，由 Service 调用） */
    Order findById(@Param("id") Integer id);
    /** 订单详情：带上用户名和营地名，并校验 campId 在给定列表里（防越权） */
    Order findDetail(@Param("id") Integer id, @Param("campIds") List<Integer> campIds);
    /** 商户端：按 campId IN (...) 分页查我营地的订单 */
    Page<Order> findPageByCampIds(Page<Order> page,
                                   @Param("campIds") List<Integer> campIds,
                                   @Param("status") String status);
    int updateStatus(@Param("id") Integer id, @Param("status") String status);
    /** Dashboard 统计 */
    List<Map<String, Object>> monthlyCount();
    List<Map<String, Object>> hotCamps(@Param("limit") int limit);
}
