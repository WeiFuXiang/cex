import { OrderBookData, Trade, Order, SubmitOrderResult } from '../types';

const API_BASE = '/api/v1';

export async function fetchOrderBook(symbol: string = 'BTC/USDT', depth: number = 20): Promise<OrderBookData | null> {
  try {
    const res = await fetch(`${API_BASE}/depth?symbol=${encodeURIComponent(symbol)}&depth=${depth}`);
    const data = await res.json();
    if (data.success) {
      return data;
    }
    return null;
  } catch (error) {
    console.error('Failed to fetch order book:', error);
    return null;
  }
}

export async function fetchTrades(symbol: string = 'BTC/USDT', limit: number = 50): Promise<Trade[] | null> {
  try {
    const res = await fetch(`${API_BASE}/trades?symbol=${encodeURIComponent(symbol)}&limit=${limit}`);
    const data = await res.json();
    if (data.success) {
      return data.trades;
    }
    return null;
  } catch (error) {
    console.error('Failed to fetch trades:', error);
    return null;
  }
}

export async function submitOrder(params: {
  symbol: string;
  side: 'BUY' | 'SELL';
  type: 'LIMIT' | 'MARKET';
  price: string;
  quantity: string;
  userId: string;
}): Promise<SubmitOrderResult | null> {
  try {
    const queryParams = new URLSearchParams(params);
    const res = await fetch(`${API_BASE}/order?${queryParams}`, { method: 'POST' });
    const data = await res.json();
    return data;
  } catch (error) {
    console.error('Failed to submit order:', error);
    return null;
  }
}

export async function cancelOrder(orderId: string): Promise<{ success: boolean } | null> {
  try {
    const res = await fetch(`${API_BASE}/order/${orderId}`, { method: 'DELETE' });
    const data = await res.json();
    return data;
  } catch (error) {
    console.error('Failed to cancel order:', error);
    return null;
  }
}

export async function fetchOrder(orderId: string): Promise<Order | null> {
  try {
    const res = await fetch(`${API_BASE}/order/${orderId}`);
    const data = await res.json();
    if (data.success) {
      return data.order;
    }
    return null;
  } catch (error) {
    console.error('Failed to fetch order:', error);
    return null;
  }
}

export async function fetchUserOrders(userId: string, symbol: string = 'BTC/USDT'): Promise<Order[] | null> {
  try {
    const res = await fetch(`${API_BASE}/user-orders?userId=${encodeURIComponent(userId)}&symbol=${encodeURIComponent(symbol)}`);
    const data = await res.json();
    if (data.success) {
      return data.orders;
    }
    return null;
  } catch (error) {
    console.error('Failed to fetch user orders:', error);
    return null;
  }
}
