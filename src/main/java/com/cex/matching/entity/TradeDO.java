package com.cex.matching.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成交记录持久化实体（数据库表）
 */
@Data
@TableName("t_trade")
public class TradeDO {

    @TableId(type = IdType.ASSIGN_ID)
    private String tradeId;

    private String symbol;

    private String takerOrderId;

    private String takerUserId;

    private String makerOrderId;

    private String makerUserId;

    /**
     * 成交价格（单价）
     * 例如：BTC/USDT = 50000，表示 1 BTC = 50000 USDT
     */
    private BigDecimal price;

    /**
     * 成交数量（交易币数量）
     * 例如：BTC/USDT 交易对，quantity = 0.5 表示成交 0.5 个 BTC
     */
    private BigDecimal quantity;

    /**
     * 成交金额（Quote Currency 总额）= price * quantity
     * 例如：BTC/USDT 交易对，amount = 25000 表示成交 25000 USDT
     */
    private BigDecimal amount;

    private LocalDateTime createdAt;
}
