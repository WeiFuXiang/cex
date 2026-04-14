export interface BinanceTrade {
  e: string;  // event type
  E: number;  // event time
  s: string;  // symbol
  t: number;  // trade ID
  p: string;  // price
  q: string;  // quantity
  b: number;  // buyer order ID
  a: number;  // seller order ID
  T: number;  // trade time
  m: boolean; // was the buyer the market maker
}

export type BinancePriceHandler = (price: number) => void;

export class BinanceWebSocket {
  private ws: WebSocket | null = null;
  private reconnectTimer: number | null = null;
  private handlers: Set<BinancePriceHandler> = new Set();
  private connected: boolean = false;

  constructor() {
    this.connect();
  }

  private connect() {
    const wsUrl = 'wss://stream.binance.com:9443/ws/btcusdt@trade';
    this.ws = new WebSocket(wsUrl);

    this.ws.onopen = () => {
      console.log('Binance WebSocket connected');
      this.connected = true;
    };

    this.ws.onmessage = (event) => {
      const data: BinanceTrade = JSON.parse(event.data);
      const price = parseFloat(data.p);
      this.handlers.forEach(handler => handler(price));
    };

    this.ws.onerror = (error) => {
      console.error('Binance WebSocket error:', error);
    };

    this.ws.onclose = () => {
      console.log('Binance WebSocket closed, reconnecting...');
      this.connected = false;
      this.reconnectTimer = window.setTimeout(() => this.connect(), 3000);
    };
  }

  onPrice(handler: BinancePriceHandler) {
    this.handlers.add(handler);
    return () => this.handlers.delete(handler);
  }

  disconnect() {
    if (this.ws) {
      this.ws.close();
      this.ws = null;
    }
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer);
      this.reconnectTimer = null;
    }
    this.connected = false;
  }
}

// Singleton
let instance: BinanceWebSocket | null = null;
export function getBinanceWebSocket(): BinanceWebSocket {
  if (!instance) {
    instance = new BinanceWebSocket();
  }
  return instance;
}
