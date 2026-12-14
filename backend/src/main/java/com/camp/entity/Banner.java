package com.camp.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.util.Date;

@Data
@TableName("banner")
public class Banner {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String title;
    private String image;
    private String link;
    private Integer sort;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
}
