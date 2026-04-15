package com.cex.matching.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单持久化实体（数据库表）
 */
@Data
@TableName("t_order")
public class OrderDO {

    @TableId(type = IdType.ASSIGN_ID)
    private String orderId;

    private String userId;

    private String symbol;

    private String side;

    private String type;

    /**
     * 订单价格（单价）
     * 例如：BTC/USDT = 50000，表示 1 BTC = 50000 USDT
     */
    private BigDecimal price;

    /**
     * 交易币数量（Base Currency 数量）
     * 例如：BTC/USDT 交易对，quantity = 0.5 表示 0.5 个 BTC
     */
    private BigDecimal quantity;

    /**
     * 已成交数量（交易币数量）
     */
    private BigDecimal filled;

    /**
     * 未成交数量（交易币数量）= quantity - filled
     */
    private BigDecimal remaining;

    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
