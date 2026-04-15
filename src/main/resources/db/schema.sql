-- CEX 撮合引擎数据库表结构

CREATE DATABASE IF NOT EXISTS cex_matching DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE cex_matching;

-- 订单表
CREATE TABLE IF NOT EXISTS `t_order` (
    `order_id` VARCHAR(64) NOT NULL COMMENT '订单 ID',
    `user_id` VARCHAR(64) NOT NULL COMMENT '用户 ID',
    `symbol` VARCHAR(32) NOT NULL COMMENT '交易对 (如 BTC/USDT)',
    `side` VARCHAR(16) NOT NULL COMMENT '买卖方向 BUY/SELL',
    `type` VARCHAR(16) NOT NULL COMMENT '订单类型 LIMIT/MARKET',
    `price` DECIMAL(20,8) NOT NULL COMMENT '订单价格 (单价，Quote Currency per Base)',
    `quantity` DECIMAL(20,8) NOT NULL COMMENT '交易币数量 (Base Currency 数量，如 0.5 BTC)',
    `filled` DECIMAL(20,8) DEFAULT 0 COMMENT '已成交数量 (交易币数量)',
    `remaining` DECIMAL(20,8) DEFAULT 0 COMMENT '未成交数量 (交易币数量) = quantity - filled',
    `status` VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '订单状态 PENDING/PARTIALLY_FILLED/FILLED/CANCELLED',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`order_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_symbol` (`symbol`),
    INDEX `idx_status` (`status`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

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
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`trade_id`),
    INDEX `idx_symbol` (`symbol`),
    INDEX `idx_taker_order_id` (`taker_order_id`),
    INDEX `idx_maker_order_id` (`maker_order_id`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='成交记录表';
