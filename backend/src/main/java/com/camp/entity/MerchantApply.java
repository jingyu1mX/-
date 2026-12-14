package com.camp.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.util.Date;

@Data
@TableName("merchant_apply")
public class MerchantApply {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer userId;
    private String campName;
    private String contactName;
    private String contactPhone;
    /** @deprecated 商户入驻改用 province/city/district/region_name 存储完整省市区 */
    private Integer regionId;
    /** 省份（全国省市区级联结果） */
    private String province;
    /** 城市 */
    private String city;
    /** 区县 */
    private String district;
    /** 详细地址 */
    private String address;
    /** 省份名（冗余字段，便于搜索/聚合，与 camp.region 风格一致） */
    private String regionName;
    private String licenseNo;
    private String licenseImg;
    private String reason;
    /** 0 待审核 1 通过 2 拒绝 */
    private Integer status;
    private String rejectReason;
    private Integer auditUserId;
    private Date auditTime;
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
