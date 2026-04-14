package com.cex.matching.entity;

/**
 * 订单状态
 */
public enum OrderStatus {
    PENDING,          // 待成交
    PARTIALLY_FILLED, // 部分成交
    FILLED,           // 完全成交
    CANCELLED         // 已撤单
}
