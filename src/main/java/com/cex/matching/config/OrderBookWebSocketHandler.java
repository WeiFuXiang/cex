package com.cex.matching.config;

import com.cex.matching.engine.MatchingEngine;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 订单簿 WebSocket Handler
 *
 * 推送格式：
 * {
 *   "type": "orderbook_update",
 *   "symbol": "BTC/USDT",
 *   "bids": [[price1, qty1], [price2, qty2]],
 *   "asks": [[price1, qty1], [price2, qty2]]
 * }
 */
@Component
public class OrderBookWebSocketHandler extends TextWebSocketHandler {

    @Autowired
    private MatchingEngine matchingEngine;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 活跃的会话（按交易对分组）
     */
    private final Map<String, ConcurrentHashMap<String, WebSocketSession>> sessionsBySymbol = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 从 URL 获取交易对参数
        String symbol = getSymbolFromSession(session);
        if (symbol != null) {
            sessionsBySymbol
                .computeIfAbsent(symbol, k -> new ConcurrentHashMap<>())
                .put(session.getId(), session);
            System.out.println("WebSocket 连接建立：" + session.getId() + ", 交易对：" + symbol);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        // 处理客户端消息（可选：支持订阅/取消订阅）
        String payload = message.getPayload();
        System.out.println("收到消息：" + payload);

        // 解析消息
        Map<String, Object> msg = objectMapper.readValue(payload, Map.class);
        String action = (String) msg.get("action");

        if ("subscribe".equals(action)) {
            String symbol = (String) msg.get("symbol");
            sessionsBySymbol
                .computeIfAbsent(symbol, k -> new ConcurrentHashMap<>())
                .put(session.getId(), session);
            sendSuccess(session, "Subscribed to " + symbol);
        } else if ("unsubscribe".equals(action)) {
            String symbol = (String) msg.get("symbol");
            if (sessionsBySymbol.containsKey(symbol)) {
                sessionsBySymbol.get(symbol).remove(session.getId());
            }
            sendSuccess(session, "Unsubscribed from " + symbol);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, org.springframework.web.socket.CloseStatus status) throws Exception {
        // 移除会话
        sessionsBySymbol.values().forEach(map -> map.remove(session.getId()));
        System.out.println("WebSocket 连接关闭：" + session.getId());
    }

    /**
     * 推送订单簿更新
     */
    public void pushOrderBookUpdate(String symbol) {
        ConcurrentHashMap<String, WebSocketSession> sessions = sessionsBySymbol.get(symbol);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }

        try {
            var snapshot = matchingEngine.getOrderBookSnapshot(symbol, 20);
            Map<String, Object> update = new HashMap<>();
            update.put("type", "orderbook_update");
            update.put("symbol", symbol);
            update.put("bids", formatOrders(snapshot.getBids()));
            update.put("asks", formatOrders(snapshot.getAsks()));
            update.put("timestamp", System.currentTimeMillis());

            String json = objectMapper.writeValueAsString(update);
            TextMessage message = new TextMessage(json);

            // 发送给所有订阅该交易对的会话
            sessions.values().removeIf(session -> {
                try {
                    if (session.isOpen()) {
                        session.sendMessage(message);
                        return false;
                    }
                    return true;
                } catch (Exception e) {
                    return true;
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 推送成交更新
     */
    public void pushTradeUpdate(String symbol, com.cex.matching.entity.Trade trade) {
        ConcurrentHashMap<String, WebSocketSession> sessions = sessionsBySymbol.get(symbol);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }

        try {
            Map<String, Object> update = new HashMap<>();
            update.put("type", "trade_update");
            update.put("symbol", symbol);
            update.put("trade", trade);
            update.put("timestamp", System.currentTimeMillis());

            String json = objectMapper.writeValueAsString(update);
            TextMessage message = new TextMessage(json);

            sessions.values().removeIf(session -> {
                try {
                    if (session.isOpen()) {
                        session.sendMessage(message);
                        return false;
                    }
                    return true;
                } catch (Exception e) {
                    return true;
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getSymbolFromSession(WebSocketSession session) {
        // 默认交易对，可以从 URL 参数获取
        return "BTC/USDT";
    }

    private void sendSuccess(WebSocketSession session, String message) throws Exception {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
    }

    private Object formatOrders(java.util.List<com.cex.matching.entity.OrderBook.OrderBookItem> orders) {
        return orders.stream()
            .map(item -> {
                var entry = new HashMap<>();
                entry.put("price", item.getPrice());
                entry.put("quantity", item.getQuantity());
                return entry;
            })
            .toList();
    }
}
