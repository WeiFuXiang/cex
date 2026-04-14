package com.cex.matching.entity;

import java.math.BigDecimal;

/**
 * 成交记录
 */
public class Trade {

    /**
     * 成交 ID
     */
    private String tradeId;

    /**
     * 交易对
     */
    private String symbol;

    /**
     * 主动下单者（Taker）订单 ID
     */
    private String takerOrderId;

    /**
     * 被动下单者（Maker）订单 ID
     */
    private String makerOrderId;

    /**
     * 主动方用户 ID
     */
    private String takerUserId;

    /**
     * 被动方用户 ID
     */
    private String makerUserId;

    /**
     * 成交价格
     */
    private BigDecimal price;

    /**
     * 成交数量
     */
    private BigDecimal quantity;

    /**
     * 成交金额（price * quantity）
     */
    private BigDecimal amount;

    /**
     * 手续费
     */
    private BigDecimal fee;

    /**
     * 手续费资产（如 USDT）
     */
    private String feeAsset;

    /**
     * 成交时间戳
     */
    private long timestamp = System.currentTimeMillis();

    // ==================== 构造函数 ====================

    public Trade() {
    }

    public Trade(String tradeId, String symbol, String takerOrderId, String makerOrderId,
                 BigDecimal price, BigDecimal quantity) {
        this.tradeId = tradeId;
        this.symbol = symbol;
        this.takerOrderId = takerOrderId;
        this.makerOrderId = makerOrderId;
        this.price = price;
        this.quantity = quantity;
        this.amount = price.multiply(quantity);
    }

    // ==================== 静态工厂方法 ====================

    /**
     * 创建成交记录
     */
    public static Trade create(String symbol, String takerOrderId, String takerUserId,
                               String makerOrderId, String makerUserId,
                               BigDecimal price, BigDecimal quantity) {
        Trade trade = new Trade();
        trade.tradeId = generateTradeId(symbol);
        trade.symbol = symbol;
        trade.takerOrderId = takerOrderId;
        trade.takerUserId = takerUserId;
        trade.makerOrderId = makerOrderId;
        trade.makerUserId = makerUserId;
        trade.price = price;
        trade.quantity = quantity;
        trade.amount = price.multiply(quantity);
        return trade;
    }

    private static String generateTradeId(String symbol) {
        return symbol.replace("/", "") + "_" + System.currentTimeMillis();
    }

    // ==================== Getter 和 Setter ====================

    public String getTradeId() {
        return tradeId;
    }

    public void setTradeId(String tradeId) {
        this.tradeId = tradeId;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getTakerOrderId() {
        return takerOrderId;
    }

    public void setTakerOrderId(String takerOrderId) {
        this.takerOrderId = takerOrderId;
    }

    public String getMakerOrderId() {
        return makerOrderId;
    }

    public void setMakerOrderId(String makerOrderId) {
        this.makerOrderId = makerOrderId;
    }

    public String getTakerUserId() {
        return takerUserId;
    }

    public void setTakerUserId(String takerUserId) {
        this.takerUserId = takerUserId;
    }

    public String getMakerUserId() {
        return makerUserId;
    }

    public void setMakerUserId(String makerUserId) {
        this.makerUserId = makerUserId;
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

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public String getFeeAsset() {
        return feeAsset;
    }

    public void setFeeAsset(String feeAsset) {
        this.feeAsset = feeAsset;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "Trade{" +
                "tradeId='" + tradeId + '\'' +
                ", symbol='" + symbol + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                ", amount=" + amount +
                '}';
    }
}
