import { Link, Outlet, useLocation } from 'react-router-dom';
import clsx from 'clsx';
import './Layout.css';

export default function Layout() {
  const location = useLocation();

  const navItems = [
    { path: '/', label: '交易' },
    { path: '/orders', label: '委托' },
    { path: '/trades', label: '历史' },
  ];

  return (
    <div className="app">
      <header className="header">
        <div className="header-left">
          <div className="logo">
            <div className="logo-icon">⚡</div>
            <span>CEX 撮合引擎</span>
          </div>
          <nav className="nav">
            {navItems.map((item) => (
              <Link
                key={item.path}
                to={item.path}
                className={clsx('nav-item', { active: location.pathname === item.path })}
              >
                {item.label}
              </Link>
            ))}
          </nav>
        </div>
        <div className="connection-status">
          <span className="status-dot"></span>
          <span>已连接</span>
        </div>
      </header>
      <main className="main-content">
        <Outlet />
      </main>
    </div>
  );
}
