package com.linser.context;

/**
 * redis相关常量
 */
public class RedisConstant {

    /**
     * redis查询店铺营业状态key
     */
    public static final String SHOPSTATUS = "shopstatus";

    /**
     * 订单超时时间 key（用于定时检查未支付订单）
     */
    public static final String ORDER_TIMEOUT = "order_timeout:";
}
