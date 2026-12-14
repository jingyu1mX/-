package com.camp.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.util.Date;

@Data
@TableName("favorite")
public class Favorite {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Integer userId;
    private Integer campId;
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /** JOIN 虚拟字段 */
    @TableField(exist = false)
    private Camp camp;
}
