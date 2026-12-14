package com.camp.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/** 营地信息 */
@Data
@TableName("camp")
public class Camp {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String name;
    private Integer categoryId;
    private String region;
    private Integer merchantId;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private BigDecimal price;
    private String coverImage;
    private String images;
    private String intro;
    private String facilities;
    private String notices;
    private String priceDesc;
    private BigDecimal avgRating;
    private Integer favoriteCount;
    private Integer commentCount;
    /** 0下架 1上架 */
    private Integer status;
    private Integer views;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    /** JOIN 查询虚拟字段 */
    @TableField(exist = false)
    private String categoryName;
}
