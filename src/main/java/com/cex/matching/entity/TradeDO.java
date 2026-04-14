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

    private BigDecimal price;

    private BigDecimal quantity;

    private BigDecimal amount;

    private LocalDateTime createdAt;
}
