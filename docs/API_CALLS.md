# 前端调用后端 API 说明文档

## 概述

本文档详细说明 React 前端如何调用后端接口，帮助你理解前后端数据流。

---

## API 服务层

位置：`frontend-react/src/services/api.ts`

所有 API 调用封装在此文件中，后端接口地址：`http://localhost:8080/api/v1`

### 1. fetchOrderBook - 获取订单簿

**用途**：获取当前买卖盘口数据

**调用位置**：`TradePage.tsx` (第 57 行)

```typescript
// 调用示例
const data = await fetchOrderBook('BTC/USDT', 20);
```

**后端接口**：`GET /api/v1/depth?symbol=BTC/USDT&depth=20`

**返回数据**：
```json
{
  "symbol": "BTC/USDT",
  "success": true,
  "bids": [{"price": "50000", "quantity": "1.5"}],
  "asks": [{"price": "50100", "quantity": "2.0"}],
  "timestamp": 1234567890000
}
```

**前端使用场景**：
- 页面加载时获取初始订单簿
- 每 1 秒轮询刷新订单簿
- 提交订单后刷新订单簿

---

### 2. fetchTrades - 获取成交历史

**用途**：获取最近的成交记录

**调用位置**：`TradePage.tsx` (第 68 行), `TradesPage.tsx` (第 13 行)

```typescript
// 调用示例
const trades = await fetchTrades('BTC/USDT', 50);
```

**后端接口**：`GET /api/v1/trades?symbol=BTC/USDT&limit=50`

**返回数据**：
```json
{
  "success": true,
  "symbol": "BTC/USDT",
  "trades": [
    {
      "tradeId": "BTCUSDT_xxx",
      "symbol": "BTC/USDT",
      "takerOrderId": "ORD_xxx",
      "takerUserId": 123,
      "makerOrderId": "ORD_yyy",
      "makerUserId": 456,
      "price": "50000",
      "quantity": "0.5",
      "amount": "25000",
      "timestamp": 1234567890000
    }
  ]
}
```

**前端使用场景**：
- 交易页面展示最近成交
- 成交历史页面展示所有成交
- 每 2 秒轮询刷新

---

### 3. submitOrder - 提交订单

**用途**：提交新的买单或卖单

**调用位置**：`TradePage.tsx` (第 119 行)

```typescript
// 调用示例
const result = await submitOrder({
  symbol: 'BTC/USDT',
  side: 'BUY',           // 或 'SELL'
  type: 'LIMIT',         // 或 'MARKET'
  price: '50000',        // 市价单传 '0'
  quantity: '0.1',
  userId: '123456'
});
```

**后端接口**：`POST /api/v1/order?symbol=...&side=...&type=...&price=...&quantity=...&userId=...`

**返回数据**：
```json
{
  "success": true,
  "orderId": "ORD_abc123",
  "status": "PENDING",
  "filled": "0",
  "remaining": "0.1",
  "trades": [...]  // 如果有成交，返回成交明细
}
```

**前端使用场景**：
- 用户点击"买入/卖出"按钮时
- 订单提交成功后刷新订单簿和成交历史

---

### 4. cancelOrder - 撤销订单

**用途**：取消未完全成交的订单

**调用位置**：`OrdersPage.tsx` (第 32 行)

```typescript
// 调用示例
const result = await cancelOrder('ORD_abc123');
```

**后端接口**：`DELETE /api/v1/order/{orderId}`

**返回数据**：
```json
{
  "success": true,
  "orderId": "ORD_abc123"
}
```

**前端使用场景**：
- 委托页面点击"撤销委托"按钮

---

### 5. fetchOrder - 查询单个订单

**用途**：根据订单 ID 查询订单详情

**调用位置**：暂未使用（预留功能）

```typescript
// 调用示例
const order = await fetchOrder('ORD_abc123');
```

**后端接口**：`GET /api/v1/order/{orderId}`

**返回数据**：
```json
{
  "success": true,
  "order": {
    "orderId": "ORD_abc123",
    "userId": 123,
    "symbol": "BTC/USDT",
    "side": "BUY",
    "type": "LIMIT",
    "price": "50000",
    "quantity": "1",
    "filled": "0",
    "remaining": "1",
    "status": "PENDING"
  }
}
```

---

## WebSocket 连接

位置：`frontend-react/src/services/websocket.ts`

### 币安行情 WebSocket

**连接地址**：`wss://stream.binance.com:9443/ws/btcusdt@trade`

**用途**：获取币安 BTC/USDT 实时成交价格

**调用位置**：`TradePage.tsx` (第 47 行)

```typescript
// 使用示例
const binance = getBinanceWebSocket();
binance.onPrice((price) => {
  setBinancePrice(price);  // 更新 UI 价格
});
```

**推送数据**：
```json
{
  "e": "trade",
  "E": 1234567890,
  "s": "BTCUSDT",
  "t": 123456,
  "p": "50000.00",
  "q": "0.1",
  "T": 1234567890000,
  "m": true
}
```

**前端使用场景**：
- 显示币安实时价格
- 与本地引擎价格对比
- 一键填入市价

---

## 数据流示意图

```
用户操作
   │
   ↓
[React Component] TradePage.tsx
   │
   ↓ (调用)
[API Service] api.ts
   │
   ↓ (HTTP 请求)
[后端] Spring Boot @RestController
   │
   ↓ (处理)
[撮合引擎] MatchingEngine
   │
   ↓ (数据库)
[MySQL/H2] 订单表、成交表
   │
   ↓ (HTTP 响应)
[API Service] api.ts
   │
   ↓ (返回数据)
[React Component] 更新 UI 状态
   │
   ↓
[渲染] 订单簿、成交列表
```

---

## 轮询刷新机制

前端使用 `setInterval` 定时轮询后端 API：

```typescript
// TradePage.tsx (第 72-76 行)
useEffect(() => {
  loadOrderBook();     // 初始加载
  loadTrades();
  
  const interval1 = setInterval(loadOrderBook, 1000);  // 1 秒刷新订单簿
  const interval2 = setInterval(loadTrades, 2000);     // 2 秒刷新成交
  return () => {
    clearInterval(interval1);
    clearInterval(interval2);
  };
}, []);
```

---

## 典型调用流程

### 用户下单流程

1. 用户在前端输入价格、数量
2. 点击"买入/卖出"按钮
3. 调用 `submitOrder()`
4. 后端处理撮合
5. 返回订单 ID 和成交信息
6. 前端刷新订单簿和成交历史

```typescript
// TradePage.tsx (第 119-145 行)
const handleSubmitOrder = async () => {
  const result = await submitOrder({
    symbol: 'BTC/USDT',
    side: side.toUpperCase(),
    type: orderType.toUpperCase(),
    price: submitPrice,
    quantity,
    userId: Date.now().toString().slice(-6)
  });

  if (result?.success) {
    alert('订单提交成功！');
    loadOrderBook();  // 刷新订单簿
    loadTrades();     // 刷新成交历史
  }
};
```

---

## 错误处理

所有 API 调用都有错误处理：

```typescript
// api.ts
try {
  const res = await fetch(`${API_BASE}/depth?...`);
  const data = await res.json();
  if (data.success) {
    return data;
  }
  return null;
} catch (error) {
  console.error('API 请求失败:', error);
  return null;
}
```

前端组件判断返回值为 `null` 时显示错误提示。

---

## 总结

| 后端接口 | 前端调用 | 使用页面 | 刷新频率 |
|---------|---------|---------|---------|
| `GET /depth` | `fetchOrderBook()` | 交易页 | 1 秒 |
| `GET /trades` | `fetchTrades()` | 交易页、历史页 | 2 秒 |
| `POST /order` | `submitOrder()` | 交易页 | 用户触发 |
| `DELETE /order/{id}` | `cancelOrder()` | 委托页 | 用户触发 |
| `GET /order/{id}` | `fetchOrder()` | 预留 | - |

WebSocket 币安行情：持续连接，实时推送价格更新。
