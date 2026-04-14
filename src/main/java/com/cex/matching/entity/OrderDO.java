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

    private BigDecimal price;

    private BigDecimal quantity;

    private BigDecimal filled;

    private BigDecimal remaining;

    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
