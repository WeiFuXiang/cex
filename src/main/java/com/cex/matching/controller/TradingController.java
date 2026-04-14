package com.cex.matching.controller;

import com.cex.matching.entity.*;
import com.cex.matching.engine.MatchingEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 交易控制器 - 提供 REST API
 */
@RestController
@RequestMapping("/api/v1")
public class TradingController {

    @Autowired
    private MatchingEngine matchingEngine;

    /**
     * 健康检查端点
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }

    /**
     * 提交订单
     */
    @PostMapping("/order")
    public ResponseEntity<Map<String, Object>> placeOrder(
            @RequestParam String symbol,
            @RequestParam String side,
            @RequestParam String type,
            @RequestParam BigDecimal price,
            @RequestParam BigDecimal quantity,
            @RequestParam String userId) {

        // 创建订单
        Order order = new Order();
        order.setOrderId(generateOrderId());
        order.setUserId(userId);
        order.setSymbol(symbol);
        order.setSide(OrderSide.valueOf(side.toUpperCase()));
        order.setType(OrderType.valueOf(type.toUpperCase()));
        order.setPrice(price);
        order.setQuantity(quantity);

        // 提交撮合
        MatchResult result = matchingEngine.submitOrder(order);

        // 返回结果
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("orderId", order.getOrderId());
        response.put("status", order.getStatus().name());
        response.put("filled", order.getFilled());
        response.put("remaining", order.getRemaining());
        response.put("trades", result.getTrades());

        return ResponseEntity.ok(response);
    }

    /**
     * 市价单快捷入口
     */
    @PostMapping("/order/market")
    public ResponseEntity<Map<String, Object>> placeMarketOrder(
            @RequestParam String symbol,
            @RequestParam String side,
            @RequestParam BigDecimal quantity,
            @RequestParam String userId) {

        return placeOrder(symbol, side, "MARKET", BigDecimal.ZERO, quantity, userId);
    }

    /**
     * 限价单快捷入口
     */
    @PostMapping("/order/limit")
    public ResponseEntity<Map<String, Object>> placeLimitOrder(
            @RequestParam String symbol,
            @RequestParam String side,
            @RequestParam BigDecimal price,
            @RequestParam BigDecimal quantity,
            @RequestParam String userId) {

        return placeOrder(symbol, side, "LIMIT", price, quantity, userId);
    }

    /**
     * 撤单
     */
    @DeleteMapping("/order/{orderId}")
    public ResponseEntity<Map<String, Object>> cancelOrder(@PathVariable String orderId) {
        boolean success = matchingEngine.cancelOrder(orderId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", success);
        response.put("orderId", orderId);

        return ResponseEntity.ok(response);
    }

    /**
     * 查询订单
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<Map<String, Object>> getOrder(@PathVariable String orderId) {
        Order order = matchingEngine.getOrder(orderId);

        Map<String, Object> response = new HashMap<>();
        if (order != null) {
            response.put("success", true);
            response.put("order", order);
        } else {
            response.put("success", false);
            response.put("message", "Order not found");
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 获取订单簿
     */
    @GetMapping("/depth")
    public ResponseEntity<Map<String, Object>> getOrderBook(
            @RequestParam String symbol,
            @RequestParam(defaultValue = "20") int depth) {

        OrderBook.OrderBookSnapshot snapshot = matchingEngine.getOrderBookSnapshot(symbol, depth);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("symbol", symbol);
        response.put("bids", snapshot.getBids());
        response.put("asks", snapshot.getAsks());
        response.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(response);
    }

    /**
     * 获取成交历史
     */
    @GetMapping("/trades")
    public ResponseEntity<Map<String, Object>> getTradeHistory(
            @RequestParam String symbol,
            @RequestParam(defaultValue = "50") int limit) {

        List<Trade> trades = matchingEngine.getTradeHistory(symbol, limit);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("symbol", symbol);
        response.put("trades", trades);

        return ResponseEntity.ok(response);
    }

    /**
     * 获取用户订单
     */
    @GetMapping("/user-orders")
    public ResponseEntity<Map<String, Object>> getUserOrders(
            @RequestParam String userId,
            @RequestParam(required = false) String symbol) {

        List<Order> orders = matchingEngine.getUserOrders(userId, symbol);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("userId", userId);
        response.put("orders", orders);

        return ResponseEntity.ok(response);
    }

    /**
     * 生成订单 ID
     */
    private String generateOrderId() {
        return "ORD_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }
}
