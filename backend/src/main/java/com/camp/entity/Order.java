package com.camp.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/** 预约订单 */
@Data
@TableName("`order`")
public class Order {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String orderNo;
    private Integer userId;
    private Integer campId;
    private String checkInDate;
    private String checkOutDate;
    private Integer personCount;
    private String contactName;
    private String contactPhone;
    private BigDecimal totalPrice;
    /** 物品租借小计 */
    private BigDecimal itemTotal;
    /** 营地预约 / 物品租借 */
    private String orderType;
    /** 0 待支付 1 已支付 2 已取消 3 已完成 */
    private String status;
    private String remark;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    /** JOIN 查询虚拟字段 */
    @TableField(exist = false)
    private String userName;
    @TableField(exist = false)
    private String campName;
    @TableField(exist = false)
    private String campCoverImage;
    @TableField(exist = false)
    private BigDecimal campPrice;
    /** 租借物品：下单时作为入参，查询时作为回显明细 */
    @TableField(exist = false)
    private List<OrderItem> items;
}
