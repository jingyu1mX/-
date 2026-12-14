package com.camp.common;

/**
 * 系统常量
 */
public class Constants {
    /** 订单状态 */
    public static final String ORDER_PENDING = "待支付";
    public static final String ORDER_RESERVED = "已预约";
    public static final String ORDER_COMPLETED = "已完成";
    public static final String ORDER_CANCELLED = "已取消";

    /** 订单类型 */
    public static final String ORDER_TYPE_CAMP = "营地预约";
    public static final String ORDER_TYPE_ITEM = "物品租借";

    /** 角色 */
    public static final String ROLE_USER = "user";
    public static final String ROLE_MERCHANT = "merchant";
    public static final String ROLE_ADMIN = "admin";
}
