/**
 * 页面优化说明：
 * 1. 订单簿 - 添加了明显的买盘/卖盘标识和颜色背景
 * 2. 委托下单 - 添加了功能说明文字
 * 3. 我的委托 - 新增面板，显示当前用户的 pending 订单
 */

import { useState, useEffect, useCallback } from 'react';
import { fetchOrderBook, fetchTrades, submitOrder, cancelOrder, fetchUserOrders } from '../services/api';
import { getBinanceWebSocket } from '../services/websocket';
import { OrderBookData, Trade, Order } from '../types';
import clsx from 'clsx';
import dayjs from 'dayjs';
import './TradePage.css';

type Side = 'buy' | 'sell';
type OrderType = 'limit' | 'market';

// 当前交易用户 ID（用于显示我的委托）
const CURRENT_USER_ID = 'test_user';

export default function TradePage() {
  // 状态管理
  const [orderBook, setOrderBook] = useState<OrderBookData | null>(null);
  const [trades, setTrades] = useState<Trade[]>([]);
  const [myOrders, setMyOrders] = useState<Order[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [side, setSide] = useState<Side>('buy');
  const [orderType, setOrderType] = useState<OrderType>('limit');
  const [price, setPrice] = useState<string>('');
  const [quantity, setQuantity] = useState<string>('');

  const [binancePrice, setBinancePrice] = useState<number>(0);

  // 币安 WebSocket
  useEffect(() => {
    const binance = getBinanceWebSocket();
    const unsubscribe = binance.onPrice((price) => {
      setBinancePrice(price);
    });
    return unsubscribe;
  }, []);

  // 获取订单簿
  const loadOrderBook = useCallback(async () => {
    try {
      const data = await fetchOrderBook();
      if (data) {
        setOrderBook(data);
        setError(null);
      } else {
        setError('无法获取订单簿数据');
      }
    } catch (err) {
      setError('连接后端失败');
    } finally {
      setLoading(false);
    }
  }, []);

  // 获取成交历史
  const loadTrades = useCallback(async () => {
    const result = await fetchTrades();
    if (result) {
      setTrades(result);
    }
  }, []);

  // 获取我的委托
  const loadMyOrders = useCallback(async () => {
    const result = await fetchUserOrders(CURRENT_USER_ID);
    if (result) {
      setMyOrders(result);
    }
  }, []);

  useEffect(() => {
    loadOrderBook();
    loadTrades();
    loadMyOrders();
    const interval1 = setInterval(loadOrderBook, 1000);
    const interval2 = setInterval(loadTrades, 2000);
    const interval3 = setInterval(loadMyOrders, 3000);
    return () => {
      clearInterval(interval1);
      clearInterval(interval2);
      clearInterval(interval3);
    };
  }, [loadOrderBook, loadTrades, loadMyOrders]);

  // 设置市价
  const setMarketPrice = () => {
    if (binancePrice > 0) {
      setPrice(binancePrice.toFixed(2));
    }
  };

  // 点击订单簿设置价格
  const handleSetPrice = (p: string) => {
    setPrice(p);
  };

  // 提交订单
  const handleSubmitOrder = async () => {
    if (!quantity || parseFloat(quantity) <= 0) {
      alert('请输入有效的数量');
      return;
    }

    const submitPrice = orderType === 'limit'
      ? (price || binancePrice.toFixed(2))
      : '0';

    if (orderType === 'limit' && !submitPrice) {
      alert('请输入价格');
      return;
    }

    const result = await submitOrder({
      symbol: 'BTC/USDT',
      side: side.toUpperCase() as 'BUY' | 'SELL',
      type: orderType.toUpperCase() as 'LIMIT' | 'MARKET',
      price: submitPrice,
      quantity,
      userId: CURRENT_USER_ID,
    });

    if (result?.success) {
      alert('订单提交成功！');
      setQuantity('');
      loadOrderBook();
      loadTrades();
      loadMyOrders();
    } else {
      alert('订单提交失败');
    }
  };

  // 取消订单
  const handleCancelOrder = async (orderId: string) => {
    const result = await cancelOrder(orderId);
    if (result?.success) {
      alert('撤单成功！');
      loadMyOrders();
      loadOrderBook();
    } else {
      alert('撤单失败');
    }
  };

  // 计算总额（仅限价单有效）
  const total = orderType === 'limit' && price
    ? (parseFloat(price) * parseFloat(quantity || '0')).toFixed(2)
    : '--.--';

  // 市价单提示
  const marketOrderNote = orderType === 'market' ? '市价单以市场最优价成交，可能存在滑点' : '';

  // 价差
  const spread = orderBook && orderBook.bids.length > 0 && orderBook.asks.length > 0
    ? (parseFloat(orderBook.asks[0].price) - parseFloat(orderBook.bids[0].price)).toFixed(2)
    : '--';

  // 计算订单簿深度（用于背景条）
  const calculateDepth = (items: typeof orderBook.bids | typeof orderBook.asks) => {
    if (!items || items.length === 0) return { maxTotal: 0, withTotal: [] };
    let maxTotal = 0;
    const withTotal = items.map(item => {
      const qty = parseFloat(item.quantity);
      maxTotal += qty;
      return { ...item, cumulative: maxTotal };
    });
    return { maxTotal, withTotal };
  };

  const bidsDepth = calculateDepth(orderBook?.bids);
  const asksDepth = calculateDepth(orderBook?.asks);

  if (loading) {
    return (
      <div className="trade-page">
        <div className="panel" style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '100%' }}>
          <div className="empty-state">加载中...</div>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="trade-page">
        <div className="panel" style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '100%' }}>
          <div className="empty-state" style={{ color: 'var(--sell-color)' }}>
            {error}
            <div style={{ marginTop: '8px', fontSize: '12px' }}>请检查后端服务是否启动</div>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="trade-page">
      {/* 左侧：订单簿 */}
      <div className="panel orderbook-panel">
        <div className="panel-header">
          <span className="panel-title">📊 订单簿</span>
          <span className="source-tag">本地引擎</span>
        </div>
        <div className="orderbook">
          <div className="orderbook-header">
            <span>价格 (USDT)</span>
            <span className="text-right">数量 (BTC)</span>
            <span className="text-right">累计</span>
          </div>

          {/* 卖盘区域 - 红色标识 */}
          <div className="orderbook-section">
            <div className="orderbook-section-header sell-header">
              <span>🔴 卖盘 (Asks)</span>
            </div>
            <div className="orderbook-asks">
              {orderBook?.asks.length === 0 ? (
                <div className="empty-orderbook">暂无卖单</div>
              ) : (
                asksDepth.withTotal.slice().reverse().map((item, i) => {
                  const depthPercent = (item.cumulative / asksDepth.maxTotal) * 100;
                  return (
                    <div
                      key={i}
                      className="orderbook-row ask-row"
                      onClick={() => handleSetPrice(item.price)}
                    >
                      <span className="price">{parseFloat(item.price).toFixed(2)}</span>
                      <span className="amount text-right">{parseFloat(item.quantity).toFixed(4)}</span>
                      <span className="total text-right">{item.cumulative.toFixed(4)}</span>
                      <div
                        className="depth-bar ask-depth-bar"
                        style={{ width: `${depthPercent}%` }}
                      />
                    </div>
                  );
                })
              )}
            </div>
          </div>

          {/* 价差 */}
          <div className="orderbook-spread">
            <span>价差</span>
            <span className="spread-value">{spread} USDT</span>
          </div>

          {/* 买盘区域 - 绿色标识 */}
          <div className="orderbook-section">
            <div className="orderbook-section-header buy-header">
              <span>🟢 买盘 (Bids)</span>
            </div>
            <div className="orderbook-bids">
              {orderBook?.bids.length === 0 ? (
                <div className="empty-orderbook">暂无买单</div>
              ) : (
                bidsDepth.withTotal.map((item, i) => {
                  const depthPercent = (item.cumulative / bidsDepth.maxTotal) * 100;
                  return (
                    <div
                      key={i}
                      className="orderbook-row bid-row"
                      onClick={() => handleSetPrice(item.price)}
                    >
                      <span className="price">{parseFloat(item.price).toFixed(2)}</span>
                      <span className="amount text-right">{parseFloat(item.quantity).toFixed(4)}</span>
                      <span className="total text-right">{item.cumulative.toFixed(4)}</span>
                      <div
                        className="depth-bar bid-depth-bar"
                        style={{ width: `${depthPercent}%` }}
                      />
                    </div>
                  );
                })
              )}
            </div>
          </div>
        </div>
      </div>

      {/* 中间：交易表单 */}
      <div className="panel trade-form-panel">
        <div className="panel-header">
          <span>💰 委托下单</span>
        </div>

        <div className="trade-form">
          {/* 实时价格显示 */}
          <div className="market-price-display">
            <div className="market-price-label">
              <span className="binance-tag">Binance</span>
              <span className="price-source">实时参考价格</span>
            </div>
            <div className={clsx('market-price-value', binancePrice > 0 ? (orderBook && orderBook.bids.length > 0 && parseFloat(orderBook.bids[0].price) >= binancePrice ? 'up' : 'down') : '')}>
              {binancePrice > 0 ? binancePrice.toFixed(2) : '--.--'}
            </div>
          </div>

          {/* 说明 */}
          <div className="form-description">
            💡 <strong>委托下单</strong>：提交买卖订单后，系统会根据「价格优先、时间优先」的原则自动撮合成交。
            <br />📈 <strong>限价单</strong>：指定价格成交，价格更优但不一定成交
            <br />⚡ <strong>市价单</strong>：以市场最优价立即成交
          </div>

          {/* 最新价格（用于参考） */}
          <div className="last-price-display">
            <div className="last-price-label">当前价格</div>
            <div className={clsx('price', orderBook && orderBook.bids.length > 0 && parseFloat(orderBook.bids[0].price) >= binancePrice ? 'up' : 'down')}>
              {binancePrice > 0 ? binancePrice.toFixed(2) : '--.--'}
            </div>
            <div className="change">USDT</div>
          </div>

          {/* 买卖类型 */}
          <div className="trade-type-selector">
            <button
              className={clsx('trade-type-btn', 'buy', { active: side === 'buy' })}
              onClick={() => setSide('buy')}
            >
              买入
            </button>
            <button
              className={clsx('trade-type-btn', 'sell', { active: side === 'sell' })}
              onClick={() => setSide('sell')}
            >
              卖出
            </button>
          </div>

          {/* 订单类型 */}
          <div className="order-type-selector">
            <button
              className={clsx('order-type-btn', { active: orderType === 'limit' })}
              onClick={() => setOrderType('limit')}
            >
              限价单
            </button>
            <button
              className={clsx('order-type-btn', { active: orderType === 'market' })}
              onClick={() => setOrderType('market')}
            >
              市价单
            </button>
          </div>

          {/* 价格输入 */}
          {orderType === 'limit' && (
            <div className="form-item">
              <div className="form-label">价格 (USDT)</div>
              <div className="price-input-group">
                <input
                  type="text"
                  className="form-input"
                  value={price}
                  onChange={(e) => setPrice(e.target.value)}
                  placeholder="0.00"
                />
                <button className="market-price-btn" onClick={setMarketPrice}>
                  市价
                </button>
              </div>
            </div>
          )}

          {/* 市价单提示 */}
          {orderType === 'market' && (
            <div className="form-item">
              <div className="form-label" style={{ color: 'var(--accent-color)' }}>
                ⚡ 市价单 - 以市场最优价立即成交
              </div>
              <div style={{ fontSize: '12px', color: 'var(--text-secondary)' }}>
                市价单会与订单簿中的订单撮合，可能产生滑点
              </div>
            </div>
          )}

          {/* 数量输入 */}
          <div className="form-item">
            <div className="form-label">数量 (BTC)</div>
            <input
              type="text"
              className="form-input"
              value={quantity}
              onChange={(e) => setQuantity(e.target.value)}
              placeholder="0.0000"
            />
          </div>

          {/* 总额 - 限价单显示 */}
          {orderType === 'limit' && (
            <div className="form-item">
              <div className="form-label">总额 (USDT)</div>
              <input
                type="text"
                className="form-input"
                value={total}
                placeholder="0.00"
                readOnly
              />
            </div>
          )}

          {/* 提交按钮 */}
          <button
            className={clsx('submit-btn', side)}
            onClick={handleSubmitOrder}
          >
            {side === 'buy' ? '🟢 买入 BTC' : '🔴 卖出 BTC'}
          </button>
        </div>
      </div>

      {/* 右侧上方：我的委托 */}
      <div className="panel my-orders-panel">
        <div className="panel-header">
          <span>📋 我的委托</span>
          <span className="order-count">{myOrders.length} pending</span>
        </div>
        <div className="orders-list">
          {myOrders.length === 0 ? (
            <div className="empty-state">
              暂无委托
              <div style={{ marginTop: '8px', fontSize: '12px', color: 'var(--text-secondary)' }}>
                提交订单后会显示在这里
              </div>
            </div>
          ) : (
            <>
              <div className="orders-list-header">
                <span>方向</span>
                <span className="text-right">价格</span>
                <span className="text-right">数量</span>
                <span className="text-right">操作</span>
              </div>
              {myOrders.map((order) => (
                <div key={order.orderId} className="order-row">
                  <span className={clsx('side-badge', order.side.toLowerCase())}>
                    {order.side === 'BUY' ? '买入' : '卖出'}
                  </span>
                  <span className="price text-right">{parseFloat(order.price.toString()).toFixed(2)}</span>
                  <span className="amount text-right">{parseFloat(order.quantity.toString()).toFixed(4)}</span>
                  {order.status === 'PENDING' ? (
                    <button className="cancel-btn" onClick={() => handleCancelOrder(order.orderId)}>
                      撤单
                    </button>
                  ) : (
                    <span className="status-tag">{order.status}</span>
                  )}
                </div>
              ))}
            </>
          )}
        </div>
      </div>

      {/* 右侧下方：成交历史 */}
      <div className="panel trades-panel">
        <div className="panel-header">
          <span>📜 成交历史</span>
          <span className="source-tag">本地引擎</span>
        </div>
        <div className="trades-list">
          {trades.length === 0 ? (
            <div className="empty-state">暂无成交</div>
          ) : (
            <>
              <div className="trades-list-header">
                <span>价格</span>
                <span className="text-right">数量</span>
                <span className="text-right">时间</span>
              </div>
              {trades.slice().reverse().map((trade, i) => (
                <div key={trade.tradeId} className="trade-row">
                  <span className={clsx('price', trade.price >= binancePrice ? 'sell' : 'buy')}>
                    {parseFloat(trade.price).toFixed(2)}
                  </span>
                  <span className="amount text-right">{parseFloat(trade.quantity).toFixed(4)}</span>
                  <span className="time text-right">
                    {dayjs(trade.timestamp).format('HH:mm:ss')}
                  </span>
                </div>
              ))}
            </>
          )}
        </div>
      </div>
    </div>
  );
}
