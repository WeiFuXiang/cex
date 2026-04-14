package com.cex.matching.engine;

import com.cex.matching.entity.*;
import com.cex.matching.service.OrderPersistenceService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 撮合引擎 - 核心服务
 *
 * 撮合原则：
 * 1. 价格优先：买单价高优先，卖单价低优先
 * 2. 时间优先：同价格先下单优先（FIFO）
 */
@Service
public class MatchingEngine {

    @Resource
    private OrderPersistenceService persistenceService;

    /**
     * 所有交易对的订单簿
     */
    private final Map<String, OrderBook> orderBooks = new ConcurrentHashMap<>();

    /**
     * 订单存储（用于查询和撤单）
     */
    private final Map<String, Order> orders = new ConcurrentHashMap<>();

    /**
     * 成交历史
     */
    private final List<Trade> tradeHistory = new CopyOnWriteArrayList<>();

    // ==================== 核心方法 ====================

    /**
     * 提交订单
     * @return 撮合结果
     */
    public MatchResult submitOrder(Order order) {
        // 1. 获取或创建订单簿
        OrderBook book = getOrderBook(order.getSymbol());

        // 2. 根据订单类型执行撮合
        MatchResult result;
        if (order.isMarketOrder()) {
            result = matchMarketOrder(book, order);
        } else {
            result = matchLimitOrder(book, order);
        }

        // 3. 保存订单到数据库
        if (!result.isFilled() && order.isLimitOrder()) {
            // 有限价单未完全成交，挂入订单簿
            book.addOrder(order);
            orders.put(order.getOrderId(), order);
            persistenceService.saveOrder(order);
        } else if (result.isFilled()) {
            // 订单完全成交，保存成交记录
            persistenceService.saveOrder(order);
        }

        // 4. 记录成交历史（异步持久化）
        if (result.hasTrades()) {
            tradeHistory.addAll(result.getTrades());
            // 异步保存成交记录到数据库
            for (Trade trade : result.getTrades()) {
                persistenceService.saveTrade(trade);
            }
        }

        return result;
    }

    /**
     * 限价单撮合逻辑
     */
    private MatchResult matchLimitOrder(OrderBook book, Order order) {
        MatchResult result = new MatchResult();
        result.setOrderId(order.getOrderId());

        // 1. 先与对手盘撮合
        // 买单找卖盘，卖单找买盘
        Map<BigDecimal, List<Order>> oppositeBook =
            order.getSide() == OrderSide.BUY ? book.getAsks() : book.getBids();

        // 2. 遍历对手盘，寻找可成交订单
        // 买单：从最低卖价开始吃单
        // 卖单：从最高买价开始吃单
        List<BigDecimal> prices = order.getSide() == OrderSide.BUY
            ? oppositeBook.keySet().stream().sorted().toList()
            : oppositeBook.keySet().stream().sorted((a, b) -> b.compareTo(a)).toList();

        for (BigDecimal price : prices) {
            // 价格不满足条件，停止撮合
            if (order.getSide() == OrderSide.BUY && price.compareTo(order.getPrice()) > 0) {
                break;
            }
            if (order.getSide() == OrderSide.SELL && price.compareTo(order.getPrice()) < 0) {
                break;
            }

            // 订单已完全成交，停止
            if (order.isFilled()) {
                break;
            }

            // 3. 与当前价格档位的订单撮合
            List<Order> ordersAtPrice = oppositeBook.get(price);
            for (int i = 0; i < ordersAtPrice.size() && !order.isFilled(); i++) {
                Order opponent = ordersAtPrice.get(i);
                Trade trade = matchOrders(order, opponent, price);
                if (trade != null) {
                    result.addTrade(trade);
                    order.addFilled(trade.getQuantity());
                }

                // 对手单完全成交，移除
                if (opponent.isFilled()) {
                    ordersAtPrice.remove(i);
                    orders.remove(opponent.getOrderId());
                    i--;
                }
            }

            // 清理空的价格档位
            if (ordersAtPrice.isEmpty()) {
                oppositeBook.remove(price);
            }
        }

        // 4. 设置结果状态
        result.setFilled(order.isFilled());
        result.setRemaining(order.getRemaining());

        return result;
    }

    /**
     * 市价单撮合逻辑
     */
    private MatchResult matchMarketOrder(OrderBook book, Order order) {
        MatchResult result = new MatchResult();
        result.setOrderId(order.getOrderId());

        // 市价单：以市场最优价成交，直到订单完全成交或没有对手盘
        Map<BigDecimal, List<Order>> oppositeBook =
            order.getSide() == OrderSide.BUY ? book.getAsks() : book.getBids();

        List<BigDecimal> prices = order.getSide() == OrderSide.BUY
            ? oppositeBook.keySet().stream().sorted().toList()
            : oppositeBook.keySet().stream().sorted((a, b) -> b.compareTo(a)).toList();

        for (BigDecimal price : prices) {
            if (order.isFilled()) {
                break;
            }

            List<Order> ordersAtPrice = oppositeBook.get(price);
            if (ordersAtPrice == null || ordersAtPrice.isEmpty()) {
                continue;
            }

            for (int i = 0; i < ordersAtPrice.size() && !order.isFilled(); i++) {
                Order opponent = ordersAtPrice.get(i);
                Trade trade = matchOrders(order, opponent, price);
                if (trade != null) {
                    result.addTrade(trade);
                    order.addFilled(trade.getQuantity());
                }

                if (opponent.isFilled()) {
                    ordersAtPrice.remove(i);
                    orders.remove(opponent.getOrderId());
                    i--;
                }
            }

            if (ordersAtPrice.isEmpty()) {
                oppositeBook.remove(price);
            }
        }

        result.setFilled(order.isFilled());
        result.setRemaining(order.getRemaining());

        return result;
    }

    /**
     * 订单撮合（执行交易）
     * @return 成交记录，如果无法撮合返回 null
     */
    private Trade matchOrders(Order taker, Order maker, BigDecimal price) {
        // 计算可成交数量
        BigDecimal takerRemaining = taker.getRemaining();
        BigDecimal makerRemaining = maker.getRemaining();
        BigDecimal quantity = takerRemaining.min(makerRemaining);

        if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        // 创建成交记录
        Trade trade = Trade.create(
            taker.getSymbol(),
            taker.getOrderId(), taker.getUserId(),
            maker.getOrderId(), maker.getUserId(),
            price, quantity
        );

        // 更新双方订单状态
        taker.addFilled(quantity);
        maker.addFilled(quantity);

        return trade;
    }

    /**
     * 撤单
     * @return 是否成功
     */
    public boolean cancelOrder(String orderId) {
        Order order = orders.get(orderId);
        if (order == null || order.isFilled()) {
            return false;
        }

        // 从订单簿移除
        OrderBook book = getOrderBook(order.getSymbol());
        book.removeOrder(order);

        // 从订单存储移除
        orders.remove(orderId);
        order.setStatus(OrderStatus.CANCELLED);

        // 更新数据库
        persistenceService.updateOrder(order);

        return true;
    }

    /**
     * 获取订单状态
     */
    public Order getOrder(String orderId) {
        return orders.get(orderId);
    }

    /**
     * 获取订单簿
     */
    public OrderBook getOrderBook(String symbol) {
        return orderBooks.computeIfAbsent(symbol, k -> new OrderBook(k));
    }

    /**
     * 获取订单簿快照
     */
    public OrderBook.OrderBookSnapshot getOrderBookSnapshot(String symbol, int depth) {
        OrderBook book = getOrderBook(symbol);
        return book.getSnapshot(depth);
    }

    /**
     * 获取成交历史（最近 N 条）
     */
    public List<Trade> getTradeHistory(String symbol, int limit) {
        return tradeHistory.stream()
            .filter(t -> symbol == null || t.getSymbol().equals(symbol))
            .limit(limit)
            .toList();
    }

    /**
     * 获取用户订单
     */
    public List<Order> getUserOrders(String userId, String symbol) {
        return orders.values().stream()
            .filter(o -> o.getUserId().equals(userId))
            .filter(o -> symbol == null || o.getSymbol().equals(symbol))
            .filter(o -> !o.isFilled()) // 只返回未完全成交的订单
            .toList();
    }

    /**
     * 清空所有数据（用于测试）
     */
    public void clear() {
        orderBooks.clear();
        orders.clear();
        tradeHistory.clear();
    }
}
