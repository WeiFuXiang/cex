# Week 1 学习任务 - CEX 撮合引擎

> 📌 **学习目标**：理解并实现一个中心化交易所的核心撮合系统

---

## 📋 本周核心

**一句话总结**：实现一个基于内存的订单撮合系统，支持限价单/市价单，数据持久化到数据库。

**重点突出**：
1. **订单簿数据结构** - TreeMap 实现价格排序
2. **撮合算法** - 价格优先、时间优先（FIFO）
3. **前后端调用** - React 调用 Spring Boot API

---

## 📅 7 天学习计划

### Day 1：理解订单簿数据结构

**学习目标**：
- 理解买单/卖单的存储方式
- 理解 TreeMap 如何实现价格排序

**核心代码**：
```java
// src/main/java/com/cex/matching/entity/OrderBook.java

// 买盘：价格降序（价高优先）
TreeMap<BigDecimal, List<Order>> bids;

// 卖盘：价格升序（价低优先）
TreeMap<BigDecimal, List<Order>> asks;
```

**学习任务**：
1. 阅读 `OrderBook.java` - 理解 bids 和 asks 的排序逻辑
2. 理解 `getBestBid()` 和 `getBestAsk()` 的实现
3. 手动画出订单簿的数据结构图

**验证方式**：
- 能解释为什么买单用降序、卖单用升序
- 能解释为什么同一价格可以有多个订单（List）

---

### Day 2：限价单撮合逻辑

**学习目标**：
- 理解限价单的撮合流程
- 理解买方和卖方的对手盘匹配

**核心代码**：
```java
// src/main/java/com/cex/matching/engine/MatchingEngine.java

// 买单找卖盘（asks），卖单找买盘（bids）
Map<BigDecimal, List<Order>> oppositeBook =
    order.getSide() == OrderSide.BUY ? book.getAsks() : book.getBids();

// 遍历对手盘，从最优价格开始吃单
for (BigDecimal price : prices) {
    // 价格不满足则停止
    if (order.getSide() == OrderSide.BUY && price.compareTo(order.getPrice()) > 0) {
        break;
    }
    // 撮合交易
    Trade trade = matchOrders(order, opponent, price);
}
```

**学习任务**：
1. 阅读 `matchLimitOrder()` 方法
2. 理解撮合循环的终止条件
3. 手动模拟一个限价买单的撮合过程

**示例场景**：
```
订单簿已有卖单：
  卖 1: 50000 × 0.5 BTC
  卖 2: 50001 × 1.0 BTC

提交限价买单：买入 1 BTC @ 50000

撮合结果：
  成交：0.5 BTC @ 50000（与卖 1 成交）
  剩余：0.5 BTC @ 50000（挂入买单队列）
```

---

### Day 3：市价单撮合逻辑

**学习目标**：
- 理解市价单与限价单的区别
- 理解市价单如何以最优价成交

**核心代码**：
```java
// 市价单：不检查价格，直接以市场最优价成交
for (BigDecimal price : prices) {
    if (order.isFilled()) break;  // 完全成交则停止
    
    // 直接与对手盘撮合
    Trade trade = matchOrders(order, opponent, price);
}
```

**学习任务**：
1. 阅读 `matchMarketOrder()` 方法
2. 对比市价单和限价单的异同
3. 理解市价单可能"滑点"的原因

**示例场景**：
```
订单簿已有卖单：
  卖 1: 50000 × 0.3 BTC
  卖 2: 50010 × 0.5 BTC
  卖 3: 50020 × 0.2 BTC

提交市价买单：买入 1 BTC

撮合结果：
  成交 1: 0.3 BTC @ 50000
  成交 2: 0.5 BTC @ 50010
  成交 3: 0.2 BTC @ 50020
  总成交：1.0 BTC，总金额：50009 USDT
```

---

### Day 4：数据库持久化

**学习目标**：
- 理解订单如何保存到数据库
- 理解 MyBatis-Plus 的基本使用

**核心代码**：
```java
// src/main/java/com/cex/matching/service/OrderPersistenceService.java

// 保存订单到数据库
public void saveOrder(Order order) {
    OrderDO orderDO = convertToDO(order);
    orderMapper.insert(orderDO);
}

// 保存成交记录
public void saveTrade(Trade trade) {
    TradeDO tradeDO = new TradeDO();
    tradeDO.setTradeId("TRD_" + System.nanoTime());
    tradeDO.setPrice(trade.getPrice());
    tradeDO.setQuantity(trade.getQuantity());
    tradeMapper.insert(tradeDO);
}
```

**数据库表**：
```sql
-- 订单表
CREATE TABLE t_order (
    order_id VARCHAR(64) PRIMARY KEY,
    user_id BIGINT,
    symbol VARCHAR(32),
    side VARCHAR(16),      -- BUY/SELL
    type VARCHAR(16),      -- LIMIT/MARKET
    price DECIMAL(20,8),
    quantity DECIMAL(20,8),
    filled DECIMAL(20,8),
    status VARCHAR(16)     -- PENDING/FILLED/CANCELLED
);

-- 成交表
CREATE TABLE t_trade (
    trade_id VARCHAR(64) PRIMARY KEY,
    symbol VARCHAR(32),
    taker_order_id VARCHAR(64),
    maker_order_id VARCHAR(64),
    price DECIMAL(20,8),
    quantity DECIMAL(20,8),
    amount DECIMAL(20,8)   -- = price * quantity
);
```

**学习任务**：
1. 阅读 `OrderPersistenceService.java`
2. 查看 `src/main/resources/db/schema.sql`
3. 理解订单状态流转：PENDING → FILLED/CANCELLED

---

### Day 5：前端 API 调用

**学习目标**：
- 理解 React 如何调用后端 API
- 理解 WebSocket 实时行情订阅

**核心代码**：
```typescript
// frontend-react/src/services/api.ts

// 获取订单簿
export async function fetchOrderBook(symbol: string, depth: number) {
  const res = await fetch(`/api/v1/depth?symbol=${symbol}&depth=${depth}`);
  return await res.json();
}

// 提交订单
export async function submitOrder(params: {
  symbol: string;
  side: 'BUY' | 'SELL';
  type: 'LIMIT' | 'MARKET';
  price: string;
  quantity: string;
  userId: string;
}) {
  const res = await fetch(`/api/v1/order?${new URLSearchParams(params)}`, {
    method: 'POST'
  });
  return await res.json();
}
```

**学习任务**：
1. 阅读 `frontend-react/src/services/api.ts`
2. 阅读 `frontend-react/src/pages/TradePage.tsx`
3. 理解前端轮询机制（1 秒刷新订单簿）

**重点理解**：
- 前端如何每秒刷新订单簿？
- 点击"买入"按钮后发生了什么？

---

### Day 6：WebSocket 实时行情

**学习目标**：
- 理解 WebSocket 与 HTTP 的区别
- 理解如何订阅币安实时行情

**核心代码**：
```typescript
// frontend-react/src/services/websocket.ts

export class BinanceWebSocket {
  private ws: WebSocket | null = null;

  private connect() {
    // 连接币安 WebSocket
    this.ws = new WebSocket('wss://stream.binance.com:9443/ws/btcusdt@trade');
    
    this.ws.onmessage = (event) => {
      const data = JSON.parse(event.data);
      const price = parseFloat(data.p);  // 成交价格
      this.handlers.forEach(handler => handler(price));
    };
  }

  onPrice(handler: (price: number) => void) {
    this.handlers.add(handler);
  }
}
```

**学习任务**：
1. 阅读 `websocket.ts`
2. 理解 WebSocket 回调机制
3. 打开浏览器控制台查看 WebSocket 连接状态

**思考题**：
- 为什么用 WebSocket 而不是 HTTP 轮询？
- WebSocket 断线后如何处理？（提示：自动重连）

---

### Day 7：复习 + 临摹

**学习目标**：
- 完整回顾本周代码
- 临摹核心代码加深理解

**复习任务**：

1. **画出完整数据流图**：
   ```
   用户下单 → React → API → Spring Boot → 撮合引擎 → 数据库
              ↓
         WebSocket 行情
   ```

2. **临摹核心代码**（理解后手打一遍）：
   - `MatchingEngine.matchLimitOrder()` - 限价单撮合
   - `OrderBook.addOrder()` - 订单入池
   - `TradePage.handleSubmitOrder()` - 前端下单

3. **回答关键问题**：
   - 买单和卖单如何匹配？
   - 成交价格是如何确定的？
   - 成交后订单状态如何变化？

---

## 🎯 核心重点（面试必考）

### 1. 撮合原则

```
价格优先 > 时间优先

买单：价格高的优先
卖单：价格低的优先
同价格：先下单的优先（FIFO）
```

### 2. 成交价格

```
成交价 = Maker 订单的价格（先挂单的价格）

例：
  A 挂卖单 70001（Maker）
  B 挂买单 70002（Taker）
  成交价 = 70001（Taker 省了 1 USDT）
```

### 3. 订单状态流转

```
PENDING（挂单中）
    ↓ 完全成交
FILLED（已成交）
    ↓ 用户撤销
CANCELLED（已撤销）
```

---

## 📚 扩展阅读

- [币安 API 文档](https://binance-docs.github.io/apidocs/)
- [MyBatis-Plus 官方文档](https://baomidou.com/)
- [React 官方文档](https://react.dev/)

---

## ✅ 完成检查

完成本周学习后，你应该能够：

- [ ] 解释订单簿的 TreeMap 排序原理
- [ ] 手动画出限价单撮合流程
- [ ] 说明市价单和限价单的区别
- [ ] 解释成交价格如何确定
- [ ] 说明前后端数据流
- [ ] 临摹核心撮合代码

---

**祝你学习顺利！有问题随时问我 🚀**
