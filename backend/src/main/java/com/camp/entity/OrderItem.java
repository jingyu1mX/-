package com.camp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/** 订单中的租借物品明细 */
@Data
@TableName("order_item")
public class OrderItem {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer orderId;
    private Integer itemId;
    /** 下单时名称快照 */
    private String itemName;
    /** 下单时单价快照 */
    private BigDecimal itemPrice;
    private Integer quantity;
    private Integer days;
    private BigDecimal subtotal;
    private Date createTime;
}
