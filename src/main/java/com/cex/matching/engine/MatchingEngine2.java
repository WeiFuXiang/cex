package com.cex.matching.engine;

import com.cex.matching.entity.*;

import java.math.BigDecimal;
import java.util.Comparator;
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
            result = matchMarketOrder(orderbook, order);
        } else {
            result = matchLimitOrder(orderbook, order);
        }
        // 3. 未完全成交的限价单，挂入订单薄
        if (!result.isFilled() && order.getType() == OrderType.LIMIT) {
            orderbook.addOrder(order);
            orders.put(order.getOrderId(), order);
        }
        // 4 记录成交
        if (result.hasTrades()) {
            tradeHistory.addAll(result.getTrades());
        }

        return result;
    }


    private OrderBook2 getOrderbook(String symbol) {
        return orderBooks.computeIfAbsent(symbol, k -> new OrderBook2(k));
    }


    /**
     * 市价单撮合逻辑
     * 与限价单的区别：不检查价格，直接吃单
     */
    public MatchResult matchMarketOrder(OrderBook2 orderbook, Order2 order) {

        MatchResult matchResult = new MatchResult();
        matchResult.setOrderId(order.getOrderId());

        // 找对手盘
       Map<BigDecimal, List<Order2>> opposideBook = order.getSide().equals(OrderSide.BUY) ? orderbook.getAsks(): orderbook.getBids();

        // 遍历排序
        List<BigDecimal> prices = order.getSide().equals(OrderSide.BUY) ?
                opposideBook.keySet().stream().sorted().toList()
                : opposideBook.keySet().stream().sorted(Comparator.reverseOrder()).toList();

        // 遍历撮合
        for (BigDecimal price : prices) {
            // 市价单唯一停止条件 完全成交
            if (order.isFilled()) {
                break;
            }

            List<Order2> order2s = opposideBook.get(price);

            for (int i = 0; i < order2s.size() && !order.isFilled(); i++) {
                Order2 order2 = order2s.get(i);
                Trade trade = matchOrders(order, order2, price);

                if (trade != null) {
                    matchResult.addTrade(trade);
                    order2.addFilled(trade.getQuantity());
                }

                if (order2.isFilled()) {
                    order2s.remove(i);
                    i--;
                }
            }

            if (order2s.isEmpty()) {
                opposideBook.remove(price);
            }
        }

        matchResult.setFilled(order.isFilled());
        matchResult.setRemaining(order.getRemaining());

        return matchResult;
    }


    /**
     * 限价单撮合逻辑 - 核心中的核心
     * 步骤：
     * 1. 找对手盘（买单找卖盘，卖单找买盘）
     * 2. 按价格顺序遍历
     * 3. 检查价格是否满足
     * 4. 逐个撮合
     */
    public MatchResult matchLimitOrder(OrderBook2 orderbook, Order2 order) {
        MatchResult matchResult = new MatchResult();
        matchResult.setOrderId(order.getOrderId());

        // 1 找对手盘
        // 买单找asks 卖单找 bids
        Map<BigDecimal, List<Order2>> oppositeBook = order.getSide().equals(OrderSide.BUY) ? orderbook.getAsks() : orderbook.getBids();
        // 2 决定价格遍历顺序
        // 关键 买单：从低到高 卖单：从高到低
        List<BigDecimal> prices;
        if (order.getSide().equals(OrderSide.BUY)) {
            prices = oppositeBook.keySet().stream().sorted().toList();
        } else {
            prices = oppositeBook.keySet().stream().sorted(Comparator.reverseOrder()).toList();
        }

        // 3 遍历每个价位
        for (BigDecimal price : prices) {
            // 检查价格条件 （限价单特有）
            // 买单： 卖价 > 我的限价 太贵， 不买
            if (order.getSide().equals(OrderSide.BUY) && price.compareTo(order.getPrice()) > 0) {
                break;
            }

            // 卖单 ： 买价 < 限价单 太便宜 不卖
            if (order.getSide().equals(OrderSide.SELL) && price.compareTo(order.getPrice()) < 0) {
                break;
            }


            // 检查是否完全成交
            if (order.isFilled()) {
                break;
            }

            // 4 与当前价格档位订单逐个撮合
            List<Order2> order2s = oppositeBook.get(price);
            if (order2s == null) continue;

            for (int i = 0; i < order2s.size() && !order.isFilled(); i++) {
                Order2 order2 = order2s.get(i);

                // 执行撮合交易
               Trade trade = matchOrders(order, order2, price);
               if (trade != null) {
                   matchResult.addTrade(trade);
                   order2.addFilled(trade.getQuantity());
               }

               // 对手单完全成交，从订单薄移除
                if (order2.isFilled()) {
                    order2s.remove(i);
                    i--;
                }
            }

            // 清理空的价格档位
            if (order2s.isEmpty()) {
                oppositeBook.remove(price);
            }

        }

        // 设置 结果状态
        matchResult.setFilled(order.isFilled());
        matchResult.setRemaining(order.getRemaining());

        return matchResult;

    }


    /**
     * 订单撮合 - 最小交易单元
     *
     * 核心逻辑：
     * 1. 计算可成交数量 = min(Taker 剩余，Maker 剩余)
     * 2. 成交价 = Maker 的价格
     * 3. 更新双方订单状态
     */
    private Trade matchOrders(Order2 taker, Order2 maker, BigDecimal price) {

        // 计算双方剩余数量
        BigDecimal takerRemaining = taker.getRemaining();
        BigDecimal makerRemaining = maker.getRemaining();

        // 可成交数量 = 取最小值
        BigDecimal quantity = takerRemaining.min(makerRemaining);
        if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        // 创建交易记录
        Trade trade = Trade.create(
                taker.getSymbol(),
                taker.getOrderId(),
                taker.getUserId(),
                maker.getOrderId(),
                maker.getUserId(),
                price, quantity
        );

        // 更新双方订单状态
        taker.addFilled(quantity);
        maker.addFilled(quantity);


        return trade;
    }
}
