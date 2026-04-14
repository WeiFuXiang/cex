package com.cex.matching.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 订单簿 - 核心数据结构
 *
 * 设计要点：
 * 1. 买盘（bids）：价格降序排序（价高优先）
 * 2. 卖盘（asks）：价格升序排序（价低优先）
 * 3. 同一价格可以有多个订单，按时间 FIFO
 */
public class OrderBook {

    /**
     * 交易对（如 BTC/USDT）
     */
    private final String symbol;

    /**
     * 买盘：价格降序排序
     * 使用 ConcurrentHashMap 支持并发读取
     * TreeMap 自动按价格排序
     */
    private final ConcurrentHashMap<BigDecimal, List<Order>> bids;

    /**
     * 卖盘：价格升序排序
     */
    private final ConcurrentHashMap<BigDecimal, List<Order>> asks;

    public OrderBook(String symbol) {
        this.symbol = symbol;
        this.bids = new ConcurrentHashMap<>();
        this.asks = new ConcurrentHashMap<>();
    }

    /**
     * 添加订单到订单簿
     */
    public void addOrder(Order order) {
        if (order.getSide() == OrderSide.BUY) {
            bids.computeIfAbsent(order.getPrice(), k -> new ArrayList<>()).add(order);
        } else {
            asks.computeIfAbsent(order.getPrice(), k -> new ArrayList<>()).add(order);
        }
    }

    /**
     * 从订单簿移除订单
     */
    public void removeOrder(Order order) {
        ConcurrentHashMap<BigDecimal, List<Order>> book =
            order.getSide() == OrderSide.BUY ? bids : asks;

        List<Order> ordersAtPrice = book.get(order.getPrice());
        if (ordersAtPrice != null) {
            ordersAtPrice.removeIf(o -> o.getOrderId().equals(order.getOrderId()));
            if (ordersAtPrice.isEmpty()) {
                book.remove(order.getPrice());
            }
        }
    }

    /**
     * 获取最佳买价（最高买入价）
     * @return 最佳买价，如果没有买单则返回 null
     */
    public BigDecimal getBestBid() {
        if (bids.isEmpty()) {
            return null;
        }
        return bids.keySet().stream().max(BigDecimal::compareTo).orElse(null);
    }

    /**
     * 获取最佳卖价（最低卖出价）
     * @return 最佳卖价，如果没有卖单则返回 null
     */
    public BigDecimal getBestAsk() {
        if (asks.isEmpty()) {
            return null;
        }
        return asks.keySet().stream().min(BigDecimal::compareTo).orElse(null);
    }

    /**
     * 获取买盘深度
     */
    public int getBidDepth() {
        return bids.values().stream().mapToInt(List::size).sum();
    }

    /**
     * 获取卖盘深度
     */
    public int getAskDepth() {
        return asks.values().stream().mapToInt(List::size).sum();
    }

    /**
     * 获取某个价格档位的买单
     */
    public List<Order> getBidsAtPrice(BigDecimal price) {
        return bids.getOrDefault(price, new ArrayList<>());
    }

    /**
     * 获取某个价格档位的卖单
     */
    public List<Order> getAsksAtPrice(BigDecimal price) {
        return asks.getOrDefault(price, new ArrayList<>());
    }

    /**
     * 获取所有买盘（按价格降序）
     */
    public Map<BigDecimal, List<Order>> getBids() {
        return new TreeMap<>(bids).descendingMap();
    }

    /**
     * 获取所有卖盘（按价格升序）
     */
    public Map<BigDecimal, List<Order>> getAsks() {
        return new TreeMap<>(asks);
    }

    /**
     * 获取订单簿快照（用于 API 返回）
     */
    public OrderBookSnapshot getSnapshot(int depth) {
        return new OrderBookSnapshot(
            getBids().entrySet().stream().limit(depth).toList(),
            getAsks().entrySet().stream().limit(depth).toList()
        );
    }

    public String getSymbol() {
        return symbol;
    }

    /**
     * 订单簿快照项（用于 API 返回）
     */
    public static class OrderBookItem {
        private final String price;
        private final String quantity;

        public OrderBookItem(BigDecimal price, BigDecimal quantity) {
            this.price = price.toString();
            this.quantity = quantity.toString();
        }

        public String getPrice() {
            return price;
        }

        public String getQuantity() {
            return quantity;
        }
    }

    /**
     * 订单簿快照（用于 WebSocket 推送）
     */
    public static class OrderBookSnapshot {
        private final List<OrderBookItem> bids;
        private final List<OrderBookItem> asks;

        public OrderBookSnapshot(List<Map.Entry<BigDecimal, List<Order>>> bids,
                                 List<Map.Entry<BigDecimal, List<Order>>> asks) {
            // 转换为前端友好的格式
            this.bids = bids.stream()
                .map(entry -> {
                    BigDecimal price = entry.getKey();
                    var totalQty = entry.getValue().stream().map(Order::getQuantity).reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new OrderBookItem(price, totalQty);
                })
                .toList();

            this.asks = asks.stream()
                .map(entry -> {
                    BigDecimal price = entry.getKey();
                    BigDecimal totalQty = entry.getValue().stream()
                        .map(Order::getQuantity)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new OrderBookItem(price, totalQty);
                })
                .toList();
        }

        public List<OrderBookItem> getBids() {
            return bids;
        }

        public List<OrderBookItem> getAsks() {
            return asks;
        }
    }
}
