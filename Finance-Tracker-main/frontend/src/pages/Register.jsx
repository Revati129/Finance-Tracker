import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { toast } from 'react-toastify';
import { authAPI } from '../services/api';
import { FiUser, FiLock, FiMail } from 'react-icons/fi';

/**
 * Registration page component.
 * Creates new user accounts with email, username, and password.
 */
function Register({ onLogin }) {
  const [formData, setFormData] = useState({
    username: '',
    email: '',
    password: '',
    confirmPassword: '',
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

    // Validate password match
    if (formData.password !== formData.confirmPassword) {
      toast.error('Passwords do not match!');
      return;
    }

    // Validate password length
    if (formData.password.length < 6) {
      toast.error('Password must be at least 6 characters.');
      return;
    }

    setLoading(true);

    try {
      const response = await authAPI.register({
        username: formData.username,
        email: formData.email,
        password: formData.password,
      });

      const { token, refreshToken, username, role } = response.data;

      // Store tokens and user info
      localStorage.setItem('token', token);
      localStorage.setItem('refreshToken', refreshToken);
      localStorage.setItem('username', username);
      localStorage.setItem('role', role);

      toast.success(`Account created successfully! Welcome, ${username}! 🎉`);
      onLogin();
    } catch (error) {
      const message = error.response?.data?.message || 'Registration failed. Please try again.';
      toast.error(message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-container">
      <div className="auth-icon">🚀</div>
      <h1>Get Started</h1>
      <p className="auth-subtitle">Create your finance tracker account</p>

      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label htmlFor="register-username">
            <FiUser style={{ marginRight: 6, verticalAlign: 'middle' }} />
            Username
          </label>
          <input
            type="text"
            id="register-username"
            name="username"
            value={formData.username}
            onChange={handleChange}
            placeholder="Choose a username"
            required
            autoFocus
            minLength={3}
          />
        </div>

        <div className="form-group">
          <label htmlFor="register-email">
            <FiMail style={{ marginRight: 6, verticalAlign: 'middle' }} />
            Email
          </label>
          <input
            type="email"
            id="register-email"
            name="email"
            value={formData.email}
            onChange={handleChange}
            placeholder="Enter your email"
            required
          />
        </div>

        <div className="form-group">
          <label htmlFor="register-password">
            <FiLock style={{ marginRight: 6, verticalAlign: 'middle' }} />
            Password
          </label>
          <input
            type="password"
            id="register-password"
            name="password"
            value={formData.password}
            onChange={handleChange}
            placeholder="Create a password (min 6 chars)"
            required
            minLength={6}
          />
        </div>

        <div className="form-group">
          <label htmlFor="register-confirm-password">
            <FiLock style={{ marginRight: 6, verticalAlign: 'middle' }} />
            Confirm Password
          </label>
          <input
            type="password"
            id="register-confirm-password"
            name="confirmPassword"
            value={formData.confirmPassword}
            onChange={handleChange}
            placeholder="Confirm your password"
            required
          />
        </div>

        <button
          type="submit"
          className="auth-btn"
          disabled={loading}
          id="register-submit"
        >
          {loading ? 'Creating Account...' : 'Create Account'}
        </button>
      </form>

      <div className="auth-switch">
        Already have an account? <Link to="/login">Sign in</Link>
      </div>
    </div>
  );
}

export default Register;
