import React, { useState } from 'react';
import {
  ArrowLeftRight,
  Bot,
  Landmark,
  LayoutDashboard,
  LogOut,
  Menu,
  Users,
} from 'lucide-react';
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const PAGE_TITLES: Record<string, string> = {
  '/dashboard': 'Tableau de bord',
  '/beneficiaries': 'Gestion des bénéficiaires',
  '/transfers': 'Gestion des virements',
  '/chat': 'Assistant bancaire MCP',
};

export const AppLayout: React.FC = () => {
  const { session, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [menuOpen, setMenuOpen] = useState(false);

  const currentTitle =
    Object.entries(PAGE_TITLES).find(([path]) => location.pathname.startsWith(path))?.[1] ||
    'ENSET Bank';

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div className="app-shell">
      <aside className={`sidebar ${menuOpen ? 'open' : ''}`}>
        <div className="brand">
          <div className="brand-logo">
            <Landmark size={20} />
          </div>
          <div>
            <div className="brand-title">ENSET Bank</div>
            <div className="brand-subtitle">Microservices • CQRS • MCP</div>
          </div>
        </div>

        <nav className="nav-links" onClick={() => setMenuOpen(false)}>
          <NavLink to="/dashboard" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            <LayoutDashboard size={18} />
            <span>Tableau de bord</span>
          </NavLink>
          <NavLink to="/beneficiaries" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            <Users size={18} />
            <span>Bénéficiaires</span>
          </NavLink>
          <NavLink to="/transfers" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            <ArrowLeftRight size={18} />
            <span>Virements</span>
          </NavLink>
          <NavLink to="/chat" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            <Bot size={18} />
            <span>Assistant IA</span>
          </NavLink>
        </nav>

        <div className="sidebar-footer">
          <div className="user-pill">
            <strong>{session?.displayName}</strong>
            <span>
              {session?.clientId} • {session?.role}
            </span>
          </div>
          <button type="button" className="btn btn-ghost-light" onClick={handleLogout}>
            <LogOut size={16} />
            <span>Déconnexion</span>
          </button>
        </div>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
            <button
              type="button"
              className="btn btn-outline mobile-menu-btn"
              aria-label="Ouvrir le menu"
              onClick={() => setMenuOpen((prev) => !prev)}
            >
              <Menu size={18} />
            </button>
            <h1 className="topbar-title">{currentTitle}</h1>
          </div>
          <span className="badge badge-EXECUTED">Passerelle Gateway :8080</span>
        </header>

        <main className="content-container">
          <Outlet />
        </main>
      </div>
    </div>
  );
};
