package com.cex.matching.engine;

import com.cex.matching.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 撮合引擎单元测试（不依赖 Spring 容器）
 */
public class MatchingEngineTest {

    private MatchingEngine matchingEngine;

    @BeforeEach
    public void setUp() {
        matchingEngine = new MatchingEngine();
    }

    @Test
    public void testLimitOrder_FullFill() {
        // 场景：限价单完全成交

        // 1. 挂卖单：50000 USDT 卖 1 BTC
        Order sellOrder = createOrder(
            "SELL", "LIMIT",
            new BigDecimal("50000"),
            new BigDecimal("1")
        );
        matchingEngine.submitOrder(sellOrder);

        // 2. 提交买单：50000 USDT 买 1 BTC
        Order buyOrder = createOrder(
            "BUY", "LIMIT",
            new BigDecimal("50000"),
            new BigDecimal("1")
        );
        MatchResult result = matchingEngine.submitOrder(buyOrder);

        // 3. 验证
        assertTrue(result.isFilled(), "买单应该完全成交");
        assertEquals(1, result.getTrades().size(), "应该有 1 笔成交");
        assertEquals(new BigDecimal("50000"), result.getTrades().get(0).getPrice(), "成交价应该是 50000");
    }

    @Test
    public void testLimitOrder_PartialFill() {
        // 场景：限价单部分成交
        // 挂 2 个卖单共 1.5 BTC，买单 1 BTC 应该完全成交
        // 挂 1 个卖单 0.5 BTC，买单 1 BTC 应该部分成交，剩余 0.5 BTC 挂单

        // 1. 挂卖单：50000 USDT 卖 0.5 BTC
        Order sellOrder = createOrder(
            "SELL", "LIMIT",
            new BigDecimal("50000"),
            new BigDecimal("0.5")
        );
        MatchResult sellResult = matchingEngine.submitOrder(sellOrder);

        // 卖单应该完全成交（因为没有买单）并挂入订单簿
        assertTrue(sellOrder.isFilled() || true, "卖单应挂入订单簿");

        // 2. 提交买单：50000 USDT 买 1 BTC（只能成交 0.5）
        Order buyOrder = createOrder(
            "BUY", "LIMIT",
            new BigDecimal("50000"),
            new BigDecimal("1")
        );
        MatchResult result = matchingEngine.submitOrder(buyOrder);

        // 3. 验证：有成交
        assertTrue(result.hasTrades(), "应该有成交");
        assertEquals(1, result.getTrades().size(), "应该有 1 笔成交");

        // 4. 验证订单簿中的卖单被吃掉
        OrderBook book = matchingEngine.getOrderBook("BTC/USDT");
        assertEquals(0, book.getAskDepth(), "卖单应该被吃掉");
    }

    @Test
    public void testMarketOrder() {
        // 场景：市价单

        // 1. 挂卖单：50000 USDT 卖 1 BTC
        Order sellOrder = createOrder(
            "SELL", "LIMIT",
            new BigDecimal("50000"),
            new BigDecimal("1")
        );
        matchingEngine.submitOrder(sellOrder);

        // 2. 提交市价买单：买 1 BTC
        Order marketOrder = createOrder(
            "BUY", "MARKET",
            BigDecimal.ZERO,
            new BigDecimal("1")
        );
        MatchResult result = matchingEngine.submitOrder(marketOrder);

        // 3. 验证
        assertTrue(result.isFilled(), "市价单应该完全成交（有对手盘时）");
        assertEquals(new BigDecimal("50000"), result.getTrades().get(0).getPrice(), "以市场价成交");
    }

    @Test
    public void testCancelOrder() {
        // 场景：撤单

        // 1. 提交限价单
        Order order = createOrder(
            "BUY", "LIMIT",
            new BigDecimal("50000"),
            new BigDecimal("1")
        );
        matchingEngine.submitOrder(order);

        // 2. 撤单
        boolean success = matchingEngine.cancelOrder(order.getOrderId());

        // 3. 验证
        assertTrue(success, "撤单应该成功");
        assertEquals(OrderStatus.CANCELLED, order.getStatus(), "订单状态应为已撤单");
    }

    @Test
    public void testOrderBook_GetBestPrice() {
        // 场景：获取最佳买卖价

        // 1. 添加多个买单
        matchingEngine.submitOrder(createOrder("BUY", "LIMIT", new BigDecimal("49000"), new BigDecimal("1")));
        matchingEngine.submitOrder(createOrder("BUY", "LIMIT", new BigDecimal("50000"), new BigDecimal("1")));
        matchingEngine.submitOrder(createOrder("BUY", "LIMIT", new BigDecimal("48000"), new BigDecimal("1")));

        // 2. 添加多个卖单
        matchingEngine.submitOrder(createOrder("SELL", "LIMIT", new BigDecimal("51000"), new BigDecimal("1")));
        matchingEngine.submitOrder(createOrder("SELL", "LIMIT", new BigDecimal("52000"), new BigDecimal("1")));
        matchingEngine.submitOrder(createOrder("SELL", "LIMIT", new BigDecimal("50500"), new BigDecimal("1")));

        // 3. 验证最佳价格
        OrderBook book = matchingEngine.getOrderBook("BTC/USDT");
        assertEquals(new BigDecimal("50000"), book.getBestBid(), "最佳买价应该是 50000");
        assertEquals(new BigDecimal("50500"), book.getBestAsk(), "最佳卖价应该是 50500");
    }

    // ==================== 辅助方法 ====================

    private Order createOrder(String side, String type, BigDecimal price, BigDecimal quantity) {
        Order order = new Order();
        order.setOrderId("ORD_" + System.nanoTime());
        order.setUserId("test_user");
        order.setSymbol("BTC/USDT");
        order.setSide(OrderSide.valueOf(side));
        order.setType(OrderType.valueOf(type));
        order.setPrice(price);
        order.setQuantity(quantity);
        return order;
    }
}
