export interface OrderBookItem {
  price: string;
  quantity: string;
}

export interface OrderBookData {
  symbol: string;
  bids: OrderBookItem[];
  asks: OrderBookItem[];
  timestamp: number;
}

export interface Trade {
  tradeId: string;
  symbol: string;
  takerOrderId: string;
  takerUserId: number;
  makerOrderId: string;
  makerUserId: number;
  price: string;
  quantity: string;
  amount: string;
  timestamp: number;
}

export interface Order {
  orderId: string;
  userId: number;
  symbol: string;
  side: 'BUY' | 'SELL';
  type: 'LIMIT' | 'MARKET';
  price: string;
  quantity: string;
  filled: string;
  remaining: string;
  status: 'PENDING' | 'FILLED' | 'CANCELLED';
  createdAt?: string;
}

export interface SubmitOrderResult {
  success: boolean;
  orderId: string;
  status: string;
  filled: string;
  remaining: string;
  trades?: Trade[];
}
