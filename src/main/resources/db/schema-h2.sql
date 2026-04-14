-- H2 数据库表结构 (开发测试用)

-- 订单表
CREATE TABLE IF NOT EXISTS `t_order` (
    `order_id` VARCHAR(64) NOT NULL COMMENT '订单 ID',
    `user_id` VARCHAR(64) NOT NULL COMMENT '用户 ID',
    `symbol` VARCHAR(32) NOT NULL COMMENT '交易对',
    `side` VARCHAR(16) NOT NULL COMMENT '买卖方向 BUY/SELL',
    `type` VARCHAR(16) NOT NULL COMMENT '订单类型 LIMIT/MARKET',
    `price` DECIMAL(20,8) NOT NULL COMMENT '价格',
    `quantity` DECIMAL(20,8) NOT NULL COMMENT '数量',
    `filled` DECIMAL(20,8) DEFAULT 0 COMMENT '已成交数量',
    `remaining` DECIMAL(20,8) DEFAULT 0 COMMENT '剩余数量',
    `status` VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '订单状态 PENDING/FILLED/CANCELLED',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`order_id`)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS `idx_user_id` ON `t_order` (`user_id`);
CREATE INDEX IF NOT EXISTS `idx_symbol` ON `t_order` (`symbol`);
CREATE INDEX IF NOT EXISTS `idx_status` ON `t_order` (`status`);
CREATE INDEX IF NOT EXISTS `idx_created_at` ON `t_order` (`created_at`);

-- 成交记录表
CREATE TABLE IF NOT EXISTS `t_trade` (
    `trade_id` VARCHAR(64) NOT NULL COMMENT '成交 ID',
    `symbol` VARCHAR(32) NOT NULL COMMENT '交易对',
    `taker_order_id` VARCHAR(64) NOT NULL COMMENT '主动订单 ID',
    `taker_user_id` VARCHAR(64) NOT NULL COMMENT '主动用户 ID',
    `maker_order_id` VARCHAR(64) NOT NULL COMMENT '被动订单 ID',
    `maker_user_id` VARCHAR(64) NOT NULL COMMENT '被动用户 ID',
    `price` DECIMAL(20,8) NOT NULL COMMENT '成交价格',
    `quantity` DECIMAL(20,8) NOT NULL COMMENT '成交数量',
    `amount` DECIMAL(20,8) NOT NULL COMMENT '成交金额',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`trade_id`)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS `idx_symbol` ON `t_trade` (`symbol`);
CREATE INDEX IF NOT EXISTS `idx_taker_order_id` ON `t_trade` (`taker_order_id`);
CREATE INDEX IF NOT EXISTS `idx_maker_order_id` ON `t_trade` (`maker_order_id`);
CREATE INDEX IF NOT EXISTS `idx_created_at` ON `t_trade` (`created_at`);
