package com.cex.matching.engine;

import com.cex.matching.entity.MatchResult;
import com.cex.matching.entity.Order;
import com.cex.matching.entity.Order2;
import com.cex.matching.entity.OrderBook;
import com.cex.matching.entity.OrderBook2;
import com.cex.matching.entity.OrderType;
import com.cex.matching.entity.Trade;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class MatchingEngine2 {

    // 所有交易对的订单薄
    private final Map<String, OrderBook2> orderBooks = new ConcurrentHashMap<>();

    // 订单存储（用于查询和撤单）
    private final Map<String, Order2> orders = new ConcurrentHashMap<>();

    // 成交历史
    private final List<Trade> tradeHistory = new CopyOnWriteArrayList<>();

    /**
     * 提交订单 - 所有订单的入口
     */
    public MatchResult submitOrder(Order2 order) {
        // 1. 创建或获取订单薄
        var orderbook = getOrderbook(order.getSymbol());

        // 2. 根据类型进行撮合市价单限价单
        MatchResult result;
        if (order.getType()== OrderType.MARKET) {
            result = orderbook.matchMarketOrder(order);
        } else {
            result = orderbook.matchLimitOrder(order);
        }
        // 3. 未完全成交的限价单，挂入订单薄
        if (!result.isFilled() && order.getType() == OrderType.LIMIT) {
            orderbook.addOrder(order);
            orders.put(order.getOrderId(), order);
        }



        return result;
    }


    private OrderBook2 getOrderbook(String symbol) {
        return orderBooks.computeIfAbsent(symbol, k -> new OrderBook2(k));
    }
}
