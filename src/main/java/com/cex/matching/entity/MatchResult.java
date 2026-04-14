package com.cex.matching.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 撮合结果
 */
public class MatchResult {

    /**
     * 订单 ID
     */
    private String orderId;

    /**
     * 是否完全成交
     */
    private boolean filled;

    /**
     * 剩余数量（未成交部分）
     */
    private BigDecimal remaining;

    /**
     * 成交记录列表
     */
    private List<Trade> trades = new ArrayList<>();

    /**
     * 总成交数量
     */
    private BigDecimal totalFilled = BigDecimal.ZERO;

    /**
     * 总成交金额
     */
    private BigDecimal totalAmount = BigDecimal.ZERO;

    // ==================== 核心方法 ====================

    /**
     * 添加成交记录
     */
    public void addTrade(Trade trade) {
        this.trades.add(trade);
        this.totalFilled = totalFilled.add(trade.getQuantity());
        this.totalAmount = totalAmount.add(trade.getAmount());
    }

    /**
     * 检查是否有成交
     */
    public boolean hasTrades() {
        return !trades.isEmpty();
    }

    // ==================== Getter 和 Setter ====================

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public boolean isFilled() {
        return filled;
    }

    public void setFilled(boolean filled) {
        this.filled = filled;
    }

    public BigDecimal getRemaining() {
        return remaining;
    }

    public void setRemaining(BigDecimal remaining) {
        this.remaining = remaining;
    }

    public List<Trade> getTrades() {
        return trades;
    }

    public void setTrades(List<Trade> trades) {
        this.trades = trades;
    }

    public BigDecimal getTotalFilled() {
        return totalFilled;
    }

    public void setTotalFilled(BigDecimal totalFilled) {
        this.totalFilled = totalFilled;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    @Override
    public String toString() {
        return "MatchResult{" +
                "orderId='" + orderId + '\'' +
                ", filled=" + filled +
                ", remaining=" + remaining +
                ", trades=" + trades.size() +
                ", totalFilled=" + totalFilled +
                ", totalAmount=" + totalAmount +
                '}';
    }
}
