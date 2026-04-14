# 数据库配置说明

## 当前配置（开发环境）

项目现在使用 **H2 内存数据库**，数据持久化到本地文件。

### 优点
- ✅ 无需安装 MySQL/Docker
- ✅ 启动即用，配置简单
- ✅ 数据持久化到文件（`./data/cex_db`）
- ✅ 可通过 H2 Console 可视化查看数据

### 访问 H2 控制台
1. 启动服务后访问：`http://localhost:8080/h2-console`
2. 登录信息：
   - JDBC URL: `jdbc:h2:file:./data/cex_db`
   - 用户名：`sa`
   - 密码：（空）

### 查看数据库文件
```
D:\cex\week1-matching-engine\data\
├── cex_db.mv.db      # 主数据文件
└── cex_db.trace.db   # 日志文件
```

---

## 生产环境配置（MySQL）

如果需要切换到 MySQL：

### 1. 安装 MySQL 8.0
```bash
# Docker 方式
docker run -d \
  --name cex-mysql \
  -e MYSQL_ROOT_PASSWORD=root123 \
  -e MYSQL_DATABASE=cex_matching \
  -p 3306:3306 \
  mysql:8.0
```

### 2. 修改 `application.yml`
注释掉 H2 配置，启用 MySQL 配置：

```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/cex_matching?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false
    username: root
    password: root123
```

### 3. 初始化数据库
```bash
mysql -u root -p < src/main/resources/db/schema.sql
```

---

## 数据持久化说明

### 内存 + 数据库双写模式

当前架构采用 **内存为主，数据库为辅** 的设计：

1. **撮合引擎**：纯内存操作（`ConcurrentHashMap`）
   - 订单簿：`orderBooks`
   - 订单缓存：`orders`
   - 成交历史：`tradeHistory`

2. **数据库持久化**：异步双写
   - 订单提交 → 内存撮合 → 写入数据库
   - 订单成交 → 记录成交 → 写入数据库
   - 订单撤销 → 更新状态 → 更新数据库

### 数据表

| 表名 | 说明 | 字段 |
|------|------|------|
| `t_order` | 订单表 | order_id, user_id, symbol, side, type, price, quantity, filled, remaining, status, created_at, updated_at |
| `t_trade` | 成交记录表 | trade_id, symbol, taker_order_id, taker_user_id, maker_order_id, maker_user_id, price, quantity, amount, created_at |

### 重启后数据恢复

**当前版本**：重启后内存数据清空，需要从数据库恢复订单簿。

**后续优化方向**：
1. 启动时从数据库加载未成交订单
2. 重建订单簿
3. 使用 Redis 作为持久化层

---

## 性能对比

| 方案 | 性能 | 持久化 | 适用场景 |
|------|------|--------|----------|
| 纯内存 | 最快（微秒级） | 否 | 测试/学习 |
| 内存 +H2 | 快 | 是 | 开发/演示 |
| 内存 +MySQL | 较快 | 是 | 生产环境 |
| 内存 +Redis | 快 | 是 | 分布式场景 |
