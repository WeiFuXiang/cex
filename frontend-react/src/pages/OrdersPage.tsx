import { useState, useEffect, useCallback } from 'react';
import { cancelOrder, fetchUserOrders } from '../services/api';
import { Order } from '../types';
import clsx from 'clsx';
import './OrdersPage.css';

// 当前交易用户 ID（与 TradePage 保持一致）
const CURRENT_USER_ID = 'test_user';

export default function OrdersPage() {
  const [orders, setOrders] = useState<Order[]>([]);

  // 从后端加载我的订单
  const loadOrders = useCallback(async () => {
    const result = await fetchUserOrders(CURRENT_USER_ID);
    if (result) {
      setOrders(result);
    }
  }, []);

  useEffect(() => {
    loadOrders();
  }, [loadOrders]);

  const handleCancelOrder = async (orderId: string) => {
    const result = await cancelOrder(orderId);
    if (result?.success) {
      await loadOrders(); // 重新加载列表
    } else {
      alert('撤单失败');
    }
  };

  return (
    <div className="orders-page">
      <div className="page-header">
        <h2>当前委托</h2>
        <span className="order-count">共 {orders.filter(o => o.status === 'PENDING').length} 单</span>
      </div>

      <div className="orders-list">
        {orders.length === 0 ? (
          <div className="empty-state">暂无委托</div>
        ) : (
          <>
            <div className="orders-list-header">
              <span>方向</span>
              <span className="text-right">价格</span>
              <span className="text-right">数量</span>
              <span className="text-right">已成交</span>
              <span className="text-right">状态</span>
              <span className="text-right">操作</span>
            </div>
            {orders.map((order) => (
              <div key={order.orderId} className="order-card">
              <div className="order-header">
                <span className={clsx('order-side', order.side.toLowerCase())}>
                  {order.side === 'BUY' ? '买入' : '卖出'}
                </span>
                <span className={clsx('order-status', order.status.toLowerCase())}>
                  {order.status === 'PENDING' ? '交易中' :
                   order.status === 'FILLED' ? '已成交' : '已撤销'}
                </span>
              </div>
              <div className="order-body">
                <div className="order-row">
                  <span className="label">交易对</span>
                  <span className="value">{order.symbol}</span>
                </div>
                <div className="order-row">
                  <span className="label">订单类型</span>
                  <span className="value">{order.type === 'LIMIT' ? '限价单' : '市价单'}</span>
                </div>
                <div className="order-row">
                  <span className="label">价格</span>
                  <span className="value font-mono">{parseFloat(order.price).toFixed(2)} USDT</span>
                </div>
                <div className="order-row">
                  <span className="label">数量</span>
                  <span className="value font-mono">{parseFloat(order.quantity).toFixed(4)} BTC</span>
                </div>
                <div className="order-row">
                  <span className="label">已成交</span>
                  <span className="value font-mono">{parseFloat(order.filled).toFixed(4)} BTC</span>
                </div>
                <div className="order-row">
                  <span className="label">未成交</span>
                  <span className="value font-mono">{parseFloat(order.remaining).toFixed(4)} BTC</span>
                </div>
              </div>
              {order.status === 'PENDING' && (
                <button
                  className="cancel-btn"
                  onClick={() => handleCancelOrder(order.orderId)}
                >
                  撤销委托
                </button>
              )}
            </div>
          ))}
          </>
        )}
      </div>
    </div>
  );
}
