package com.cex.matching.entity;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Order2 {

    private String orderId;
    private String userId;
    private String symbol;
    private OrderSide side; // BUY/SELL
    private OrderType type; // LIMIT/MARKET 限价单/市价单
    private BigDecimal price; // 单价 1个币多少钱USDT
    private BigDecimal quantity; // 按照单价需要买卖多少个币
    private BigDecimal filled; // 已成交数量

    private OrderStatus status; // 订单状态 PENDING/FILLED/CANCELLED

    private long timestamp; // 订单创建时间

    public Order2(String orderId, String userId, String symbol, OrderType type,
                  BigDecimal price, BigDecimal quantity) {
        this.orderId = orderId;
        this.userId = userId;
        this.symbol = symbol;
        this.type = type;
        this.price = price;
        this.quantity = quantity;
        this.filled = BigDecimal.ZERO;
        this.status = OrderStatus.PENDING;
        this.timestamp = System.currentTimeMillis();
    }

    // 获取剩余未成交的数量
    public BigDecimal getRemaining() {
        return quantity.subtract(filled);
    }

    // 检查已成交数量是否已经达到订单需求数量
    public boolean isFilled() {
        return filled.compareTo(quantity) >= 0;
    }

    public void addFilled(BigDecimal amount) {
        this.filled = this.filled.add(amount);
        if (isFilled()) {
            this.status = OrderStatus.FILLED;
        } else if (this.filled.compareTo(BigDecimal.ZERO) > 0) {
            this.status = OrderStatus.PARTIALLY_FILLED;
        }
    }

}
