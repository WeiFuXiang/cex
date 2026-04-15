package com.cex.matching.entity;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 订单实体类
 */
public class Order {

    /**
     * 订单 ID（唯一）
     */
    private String orderId;

    /**
     * 用户 ID
     */
    private String userId;

    /**
     * 交易对（如 BTC/USDT）
     */
    private String symbol;

    /**
     * 订单方向：BUY 或 SELL
     */
    private OrderSide side;

    /**
     * 订单类型：LIMIT 或 MARKET
     */
    private OrderType type;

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
    private BigDecimal filled = BigDecimal.ZERO;

    /**
     * 订单状态
     */
    private OrderStatus status = OrderStatus.PENDING;

    /**
     * 创建时间戳
     */
    private long timestamp = System.currentTimeMillis();

    // ==================== 构造函数 ====================

    public Order() {
    }

    public Order(String orderId, String userId, String symbol, OrderSide side,
                 OrderType type, BigDecimal price, BigDecimal quantity) {
        this.orderId = orderId;
        this.userId = userId;
        this.symbol = symbol;
        this.side = side;
        this.type = type;
        this.price = price;
        this.quantity = quantity;
    }

    // ==================== 核心方法 ====================

    /**
     * 获取剩余数量
     */
    public BigDecimal getRemaining() {
        return quantity.subtract(filled);
    }

    /**
     * 检查是否完全成交
     */
    public boolean isFilled() {
        return filled.compareTo(quantity) >= 0;
    }

    /**
     * 检查是否是限价单
     */
    public boolean isLimitOrder() {
        return type == OrderType.LIMIT;
    }

    /**
     * 检查是否是市价单
     */
    public boolean isMarketOrder() {
        return type == OrderType.MARKET;
    }

    /**
     * 增加已成交数量
     */
    public void addFilled(BigDecimal amount) {
        this.filled = this.filled.add(amount);
        if (isFilled()) {
            this.status = OrderStatus.FILLED;
        } else if (this.filled.compareTo(BigDecimal.ZERO) > 0) {
            this.status = OrderStatus.PARTIALLY_FILLED;
        }
    }

    // ==================== Getter 和 Setter ====================

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public OrderSide getSide() {
        return side;
    }

    public void setSide(OrderSide side) {
        this.side = side;
    }

    public OrderType getType() {
        return type;
    }

    public void setType(OrderType type) {
        this.type = type;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getFilled() {
        return filled;
    }

    public void setFilled(BigDecimal filled) {
        this.filled = filled;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId='" + orderId + '\'' +
                ", userId=" + userId +
                ", symbol='" + symbol + '\'' +
                ", side=" + side +
                ", type=" + type +
                ", price=" + price +
                ", quantity=" + quantity +
                ", filled=" + filled +
                ", status=" + status +
                ", timestamp=" + timestamp +
                '}';
    }
}
