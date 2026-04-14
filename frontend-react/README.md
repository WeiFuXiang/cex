# CEX 撮合引擎 - 前端 React 项目

## 技术栈

- **React 18** - UI 框架
- **TypeScript 5** - 类型安全
- **Vite 5** - 构建工具
- **React Router 6** - 路由管理
- **ahooks** - React Hooks 库
- **dayjs** - 时间处理
- **clsx** - CSS 类名工具

## 项目结构

```
frontend-react/
├── src/
│   ├── components/         # 可复用组件
│   │   └── Layout.tsx      # 页面布局
│   ├── pages/              # 页面组件
│   │   ├── TradePage.tsx   # 交易页面
│   │   ├── OrdersPage.tsx  # 委托页面
│   │   └── TradesPage.tsx  # 成交历史页面
│   ├── services/           # API 服务
│   │   ├── api.ts          # 后端 API 调用
│   │   └── websocket.ts    # 币安 WebSocket
│   ├── types/              # TypeScript 类型
│   │   └── index.ts        # 数据类型定义
│   ├── App.tsx             # 应用入口
│   ├── main.tsx            # 应用入口
│   └── index.css           # 全局样式
├── index.html
├── package.json
├── tsconfig.json
└── vite.config.ts
```

## 快速启动

### 1. 安装依赖

```bash
cd D:/cex/week1-matching-engine/frontend-react
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

访问：http://localhost:3000

### 3. 构建生产版本

```bash
npm run build
```

## 功能特性

### 1. 实时订单簿
- 1 秒刷新频率
- 点击价格快速填入
- 买卖盘口颜色区分

### 2. 币安行情对比
- WebSocket 实时连接币安
- 显示本地与币安价差
- 支持市价一键填入

### 3. 限价单/市价单
- 支持两种订单类型切换
- 限价单：需要输入价格
- 市价单：以市场最优价成交

### 4. 委托管理
- 查看当前委托
- 支持撤单操作
- 订单状态实时更新

### 5. 成交历史
- 2 秒刷新频率
- 显示成交价格、数量、时间
- 主动方标识（买入/卖出）

## API 调用说明

所有 API 调用在 `src/services/api.ts` 中定义：

```typescript
// 获取订单簿
fetchOrderBook('BTC/USDT', 20)

// 获取成交历史
fetchTrades('BTC/USDT', 50)

// 提交订单
submitOrder({
  symbol: 'BTC/USDT',
  side: 'BUY',
  type: 'LIMIT',
  price: '50000',
  quantity: '0.1',
  userId: '123456'
})

// 撤销订单
cancelOrder('ORD_xxx')
```

## WebSocket 连接

币安行情 WebSocket 在 `src/services/websocket.ts` 中：

```typescript
const binance = getBinanceWebSocket();
binance.onPrice((price) => {
  console.log('币安价格:', price);
});
```
