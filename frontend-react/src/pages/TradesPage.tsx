import { useState, useEffect } from 'react';
import { fetchTrades } from '../services/api';
import { Trade } from '../types';
import clsx from 'clsx';
import dayjs from 'dayjs';
import './TradesPage.css';

export default function TradesPage() {
  const [trades, setTrades] = useState<Trade[]>([]);
  const [loading, setLoading] = useState(true);

  const loadTrades = async () => {
    console.log('[TradesPage] Loading trades...');
    const result = await fetchTrades(undefined, 100);
    console.log('[TradesPage] Trades data:', result);
    if (result) {
      setTrades(result);
    }
    setLoading(false);
  };

  useEffect(() => {
    loadTrades();
    const interval = setInterval(loadTrades, 2000);
    return () => clearInterval(interval);
  }, []);

  if (loading) {
    return (
      <div className="trades-page">
        <div className="empty-state">加载中...</div>
      </div>
    );
  }

  const totalVolume = trades.reduce((sum, t) => sum + parseFloat(t.quantity), 0);
  const totalAmount = trades.reduce((sum, t) => sum + parseFloat(t.amount), 0);

  return (
    <div className="trades-page">
      <div className="page-header">
        <h2>成交历史</h2>
        <div className="page-stats">
          <span className="stat">
            总成交量：<span className="value font-mono">{totalVolume.toFixed(4)} BTC</span>
          </span>
          <span className="stat">
            总金额：<span className="value font-mono">{totalAmount.toFixed(2)} USDT</span>
          </span>
        </div>
      </div>

      <div className="trades-table-container">
        <table className="trades-table">
          <thead>
            <tr>
              <th>时间</th>
              <th>价格 (USDT)</th>
              <th>数量 (BTC)</th>
              <th>金额 (USDT)</th>
              <th>主动方</th>
            </tr>
          </thead>
          <tbody>
            {trades.length === 0 ? (
              <tr>
                <td colSpan={5} className="empty-state">暂无成交</td>
              </tr>
            ) : (
              trades.slice().reverse().map((trade) => (
                <tr key={trade.tradeId}>
                  <td className="time">
                    {dayjs(trade.timestamp).format('YYYY-MM-DD HH:mm:ss')}
                  </td>
                  <td className={clsx('price font-mono', trade.takerUserId > trade.makerUserId ? 'sell' : 'buy')}>
                    {parseFloat(trade.price).toFixed(2)}
                  </td>
                  <td className="quantity font-mono">{parseFloat(trade.quantity).toFixed(4)}</td>
                  <td className="amount font-mono">{parseFloat(trade.amount).toFixed(2)}</td>
                  <td>
                    <span className={clsx('maker-tag', trade.takerUserId > trade.makerUserId ? 'sell' : 'buy')}>
                      {trade.takerUserId > trade.makerUserId ? '卖出' : '买入'}
                    </span>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
