import axios from 'axios';

/**
 * Axios API instance with JWT interceptor.
 * Automatically attaches Authorization header and handles token refresh.
 *
 * IMPORTANT: Auth endpoints (login, register, logout, refresh) are excluded
 * from the 401 response interceptor to prevent redirect loops.
 */
const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// ========================
// Request Interceptor
// Attaches JWT token to every request (except auth endpoints)
// ========================
api.interceptors.request.use(
  (config) => {
    // Don't attach token to auth requests - they use their own auth flow
    const isAuthEndpoint = config.url?.includes('/auth/');
    if (!isAuthEndpoint) {
      const token = localStorage.getItem('token');
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// ========================
// Response Interceptor
// Handles 401 errors and token refresh
// IMPORTANT: Only refresh tokens for PROTECTED routes, NOT for auth endpoints
// ========================
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;

    // NEVER intercept 401 from auth endpoints (login, register, refresh, logout)
    // These 401s are legitimate "wrong credentials" errors
    const isAuthEndpoint = originalRequest.url?.includes('/auth/');
    if (isAuthEndpoint) {
      return Promise.reject(error);
    }

    // For protected routes: if 401 and we haven't retried, try refreshing the token
    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;
      const refreshToken = localStorage.getItem('refreshToken');

      if (refreshToken) {
        try {
          // Use raw axios (not the api instance) to avoid interceptor loops
          const response = await axios.post(`${API_URL}/auth/refresh`, { refreshToken });
          const { token, refreshToken: newRefreshToken } = response.data;

          localStorage.setItem('token', token);
          localStorage.setItem('refreshToken', newRefreshToken);

          originalRequest.headers.Authorization = `Bearer ${token}`;
          return api(originalRequest);
        } catch (refreshError) {
          // Refresh failed - clear everything and redirect to login
          localStorage.removeItem('token');
          localStorage.removeItem('refreshToken');
          localStorage.removeItem('username');
          localStorage.removeItem('role');
          window.location.href = '/login';
          return Promise.reject(refreshError);
        }
      }
    }

    return Promise.reject(error);
  }
);

// ========================
// Auth APIs
// ========================
export const authAPI = {
  login: (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),
  refresh: (refreshToken) => api.post('/auth/refresh', { refreshToken }),
  logout: (username) => api.post('/auth/logout', { username }),
};

// ========================
// Expense APIs
// ========================
export const expenseAPI = {
  getAll: (params) => api.get('/expenses', { params }),
  getById: (id) => api.get(`/expenses/${id}`),
  create: (data) => api.post('/expenses', data),
  update: (id, data) => api.put(`/expenses/${id}`, data),
  delete: (id) => api.delete(`/expenses/${id}`),
};

// ========================
// Budget APIs
// ========================
export const budgetAPI = {
  getAll: () => api.get('/budgets'),
  getStatus: (params) => api.get('/budgets/status', { params }),
  set: (data) => api.post('/budgets', data),
  delete: (id) => api.delete(`/budgets/${id}`),
};

// ========================
// Analytics APIs
// ========================
export const analyticsAPI = {
  getDashboard: (params) => api.get('/analytics/dashboard', { params }),
  getMonthlyTrend: () => api.get('/analytics/monthly-trend'),
  getCategories: (params) => api.get('/analytics/categories', { params }),
  getInsights: () => api.get('/analytics/insights'),
  getDaily: (params) => api.get('/analytics/daily', { params }),
  getRecent: (limit) => api.get('/analytics/recent', { params: { limit } }),
};

// ========================
// Report APIs
// ========================
export const reportAPI = {
  downloadCsv: () => api.get('/reports/csv', { responseType: 'blob' }),
  downloadPdf: () => api.get('/reports/pdf', { responseType: 'blob' }),
};

export default api;
