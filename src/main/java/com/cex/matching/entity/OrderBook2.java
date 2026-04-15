package com.cex.matching.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class OrderBook2 {

    private String symbol; // 交易对，例如 BTC/USDT

    // 买盘： 价格最高最先买到 所以降序排列
    private final ConcurrentHashMap<BigDecimal, List<Order2>> bids;

    // 卖盘：价格最低最先卖出 所以升序排练
    private final ConcurrentHashMap<BigDecimal, List<Order2>> asks;

    public OrderBook2(String symbol) {
        this.symbol = symbol;
        this.bids = new ConcurrentHashMap<>();
        this.asks = new ConcurrentHashMap<>();
    }
    /**
     * 添加订单到订单簿
     * 核心：同一价格的订单放入同一个 List
     */
    public void addOrder(Order2 order) {
        if (order.getSide().equals(OrderSide.BUY)) {
            bids.computeIfAbsent(order.getPrice(), j -> new ArrayList<>()).add(order);
        } else {
            asks.computeIfAbsent(order.getPrice(),  k -> new ArrayList<>()).add(order);
        }
    }

    /**
     * 从订单簿移除订单（撤单或完全成交时调用）
     */
    public void removeOrder(Order2 order) {

        ConcurrentHashMap<BigDecimal, List<Order2>> book = order.getSide().equals(OrderSide.BUY) ? bids : asks;
        if (book.get(order.getPrice()) != null) {
            book.get(order.getPrice()).removeIf(o -> o.getOrderId().equals(order.getOrderId()));
            if (book.get(order.getPrice()).isEmpty()) {
                book.remove(order.getPrice());
            }
        }
    }

    /**
     * 获取最佳买价（最高买入价）
     * 思路：TreeMap 的 keySet 是排序的，找最大的
     */
    public BigDecimal getBestBid() {
        return bids.isEmpty() ? null : bids.keySet().stream().max(BigDecimal::compareTo).get();
    }

    /**
     * 获取最佳卖价（最低卖出价）
     * 思路：找最小的
     */
    public BigDecimal getBestAsk() {
        return asks.isEmpty() ? null : asks.keySet().stream().min(BigDecimal::compareTo).get();
    }

    /**
     * 获取所有卖盘（按价格升序）
     * 返回新的 TreeMap，避免外部修改
     */
    public Map<BigDecimal, List<Order2>> getAsks() {
        return new TreeMap<>(asks);
    }

    /**
     * 获取所有买盘（按价格降序）
     * 返回新的 TreeMap，避免外部修改
     */
    public Map<BigDecimal, List<Order2>> getBids() {
        return new TreeMap<>(bids).descendingMap();
    }


    /**
     * 匹配市价单
     * @param order
     * @return
     */
    public MatchResult matchMarketOrder(Order2 order) {
        return null;
    }

    public MatchResult matchLimitOrder(Order2 order) {
        return null;
    }
}
