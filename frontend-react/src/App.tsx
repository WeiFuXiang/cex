import { BrowserRouter, Routes, Route } from 'react-router-dom';
import Layout from './components/Layout';
import TradePage from './pages/TradePage';
import OrdersPage from './pages/OrdersPage';
import TradesPage from './pages/TradesPage';

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Layout />}>
          <Route index element={<TradePage />} />
          <Route path="orders" element={<OrdersPage />} />
          <Route path="trades" element={<TradesPage />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;
