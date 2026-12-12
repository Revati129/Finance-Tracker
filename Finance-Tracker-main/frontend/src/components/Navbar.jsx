import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import { FiHome, FiDollarSign, FiPieChart, FiLogOut, FiSun, FiMoon } from 'react-icons/fi';

/**
 * Navigation bar component with links, dark mode toggle, and logout.
 */
function Navbar({ onLogout, darkMode, toggleDarkMode }) {
  const location = useLocation();

  const isActive = (path) => location.pathname === path;

  const navLinks = [
    { path: '/dashboard', label: 'Dashboard', icon: <FiHome /> },
    { path: '/expenses', label: 'Expenses', icon: <FiDollarSign /> },
    { path: '/budget', label: 'Budget', icon: <FiPieChart /> },
  ];

  return (
    <nav className="navbar" id="main-navbar">
      <Link to="/dashboard" className="navbar-brand">
        <div className="navbar-brand-icon">💰</div>
        <span>FinanceTracker</span>
      </Link>

      <ul className="navbar-links">
        {navLinks.map((link) => (
          <li key={link.path}>
            <Link
              to={link.path}
              className={isActive(link.path) ? 'active' : ''}
              id={`nav-${link.label.toLowerCase()}`}
            >
              {link.icon}
              {link.label}
            </Link>
          </li>
        ))}
      </ul>

      <div className="navbar-actions">
        <button
          className="dark-mode-toggle"
          onClick={toggleDarkMode}
          aria-label="Toggle dark mode"
          id="dark-mode-toggle"
        >
          {darkMode ? <FiSun /> : <FiMoon />}
        </button>

        <button
          className="logout-btn"
          onClick={onLogout}
          id="logout-btn"
        >
          <FiLogOut style={{ marginRight: 6 }} />
          Logout
        </button>
      </div>
    </nav>
  );
}

export default Navbar;
