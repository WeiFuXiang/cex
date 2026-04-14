# CEX 撮合引擎 - Week 1 项目

> 中心化交易所核心交易系统：订单簿 + 撮合引擎 + 实时行情

[![Java](https://img.shields.io/badge/Java-17-blue.svg)](https://openjdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-18-blue.svg)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5-blue.svg)](https://www.typescriptlang.org/)

---

## 项目简介

本项目是一个完整的 CEX（中心化交易所）核心交易系统，包含：

1. **撮合引擎** - 基于内存的高性能订单匹配系统
2. **订单簿** - 价格优先、时间优先的 FIFO 队列
3. **REST API** - 订单提交、查询、撤单接口
4. **React 前端** - 专业交易终端界面
5. **数据持久化** - MySQL/H2 数据库支持

---

## 核心功能

### 后端功能

- ✅ 限价单（LIMIT）撮合
- ✅ 市价单（MARKET）撮合
- ✅ 价格优先、时间优先（FIFO）
- ✅ 订单簿管理（买单/卖单）
- ✅ 成交记录生成
- ✅ 撤单功能
- ✅ 实时订单簿查询
- ✅ 成交历史查询

### 前端功能

- ✅ 实时订单簿展示
- ✅ 限价单/市价单切换
- ✅ 币安 WebSocket 行情对比
- ✅ 一键填入市价
- ✅ 点击订单簿快速下单
- ✅ 委托管理（查看/撤单）
- ✅ 成交历史展示

---

## 技术架构

```
┌─────────────┐     ┌──────────────┐     ┌─────────────┐
│  React 前端  │ ──→ │ Spring Boot  │ ──→ │  MySQL/H2   │
│  (Port 3000)│     │  (Port 8080) │     │  数据库      │
└─────────────┘     └──────────────┘     └─────────────┘
        │                   │
        │                   ↓
        │          ┌──────────────┐
        │          │  撮合引擎     │
        │          │  (内存撮合)   │
        │          └──────────────┘
        ↓
┌─────────────┐
│ Binance WS  │
│ 实时行情     │
└─────────────┘
```

---

## 快速启动

### 方式 1：使用 Docker（MySQL + Redis）

```bash
cd D:/cex/week1-matching-engine
docker-compose up -d
```

### 方式 2：纯内存模式（无需 Docker）

项目默认使用 H2 内存数据库，无需额外配置。

---

### 启动后端

```bash
cd D:/cex/week1-matching-engine
mvn spring-boot:run
```

或使用 IDE：打开项目后运行 `MatchingEngineApplication.java`

### 启动前端

```bash
cd D:/cex/week1-matching-engine/frontend-react
npm install    # 首次运行
npm run dev
```

### 访问交易终端

**http://localhost:3000**

---

### 验证运行

**测试 API：**
```bash
curl http://localhost:8080/api/v1/health
```

**提交测试订单：**
```bash
# 买入限价单
curl -X POST "http://localhost:8080/api/v1/order?symbol=BTC/USDT&side=BUY&type=LIMIT&price=50000&quantity=0.1&userId=1"

# 卖出限价单
curl -X POST "http://localhost:8080/api/v1/order?symbol=BTC/USDT&side=SELL&type=LIMIT&price=50000&quantity=0.1&userId=2"
```

**查看订单簿：**
```bash
curl http://localhost:8080/api/v1/depth?symbol=BTC/USDT
```

---

### 常见问题

**Q: 端口 8080 被占用**  
修改 `src/main/resources/application.yml`：`server.port: 8081`

**Q: 前端无法连接后端**  
确保后端在运行，Vite 代理已配置（`vite.config.ts`）

**Q: 想用 MySQL 持久化**  
运行 `docker-compose up -d mysql`，然后修改 `application.yml` 启用 MySQL 配置

---

## API 接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/v1/order` | POST | 提交订单 |
| `/api/v1/order/{id}` | GET | 查询订单 |
| `/api/v1/order/{id}` | DELETE | 撤销订单 |
| `/api/v1/depth` | GET | 获取订单簿 |
| `/api/v1/trades` | GET | 成交历史 |
| `/api/v1/health` | GET | 健康检查 |

---

## 项目结构

```
week1-matching-engine/
├── src/main/java/com/cex/matching/
│   ├── MatchingEngineApplication.java  # 应用入口
│   ├── controller/
│   │   └── TradingController.java      # REST API
│   ├── engine/
│   │   └── MatchingEngine.java         # 撮合核心
│   ├── entity/
│   │   ├── Order.java                  # 订单实体
│   │   ├── OrderBook.java              # 订单簿
│   │   ├── Trade.java                  # 成交记录
│   │   ├── OrderDO.java                # 数据库实体
│   │   └── TradeDO.java                # 数据库实体
│   ├── mapper/
│   │   ├── OrderMapper.java            # 订单 DAO
│   │   └── TradeMapper.java            # 成交 DAO
│   ├── service/
│   │   └── OrderPersistenceService.java # 持久化服务
│   └── config/
│       ├── WebMvcConfig.java           # Web 配置
│       └── OrderBookWebSocketHandler.java # WebSocket
├── frontend-react/
│   └── src/
│       ├── components/                 # React 组件
│       ├── pages/                      # 页面
│       ├── services/                   # API 服务
│       └── types/                      # 类型定义
├── docker-compose.yml                  # Docker 配置
└── docs/                               # 文档目录
```

---

## 学习路线

完成本项目后，你将掌握：

1. CEX 交易所核心撮合原理
2. 订单簿数据结构设计
3. 限价单/市价单撮合算法
4. Spring Boot REST API 开发
5. React + TypeScript 前端开发
6. WebSocket 实时数据推送
7. MySQL 数据库设计与持久化

---

## 文档索引

- [学习任务](./WEEK1_TASKS.md) - 7 天学习计划（重点）
- [数据库设计](./DATABASE.md) - 数据持久化说明
- [前端文档](./frontend-react/README.md) - React 前端说明
- [API 调用](./docs/API_CALLS.md) - 前后端接口调用说明

---

## 下一步

阅读 [WEEK1_TASKS.md](./WEEK1_TASKS.md) 开始你的第一周学习！
