import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { toast } from 'react-toastify';
import { authAPI } from '../services/api';
import { FiUser, FiLock } from 'react-icons/fi';

/**
 * Login page component.
 * Authenticates users and stores JWT tokens in localStorage.
 */
function Login({ onLogin }) {
  const [formData, setFormData] = useState({
    username: '',
    password: '',
  });
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);

    try {
      const response = await authAPI.login(formData);
      const { token, refreshToken, username, role } = response.data;

      // Store tokens and user info
      localStorage.setItem('token', token);
      localStorage.setItem('refreshToken', refreshToken);
      localStorage.setItem('username', username);
      localStorage.setItem('role', role);

      toast.success(`Welcome back, ${username}! 🎉`);
      onLogin();
    } catch (error) {
      const message = error.response?.data?.message || 'Login failed. Please check your credentials.';
      toast.error(message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-container">
      <div className="auth-icon">🔐</div>
      <h1>Welcome Back</h1>
      <p className="auth-subtitle">Sign in to your finance tracker</p>

      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label htmlFor="login-username">
            <FiUser style={{ marginRight: 6, verticalAlign: 'middle' }} />
            Username
          </label>
          <input
            type="text"
            id="login-username"
            name="username"
            value={formData.username}
            onChange={handleChange}
            placeholder="Enter your username"
            required
            autoFocus
          />
        </div>

        <div className="form-group">
          <label htmlFor="login-password">
            <FiLock style={{ marginRight: 6, verticalAlign: 'middle' }} />
            Password
          </label>
          <input
            type="password"
            id="login-password"
            name="password"
            value={formData.password}
            onChange={handleChange}
            placeholder="Enter your password"
            required
          />
        </div>

        <button
          type="submit"
          className="auth-btn"
          disabled={loading}
          id="login-submit"
        >
          {loading ? 'Signing in...' : 'Sign In'}
        </button>
      </form>

      <div className="auth-switch">
        Don't have an account? <Link to="/register">Create one</Link>
      </div>
    </div>
  );
}

export default Login;
