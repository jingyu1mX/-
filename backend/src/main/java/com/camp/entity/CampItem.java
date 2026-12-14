package com.camp.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/** 营地可租借物品（每个营地不同） */
@Data
@TableName("camp_item")
public class CampItem {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer campId;
    private String name;
    private String description;
    private String image;
    /** 每日租金 */
    private BigDecimal price;
    private Integer stock;
    /** 1上架 0下架 */
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
