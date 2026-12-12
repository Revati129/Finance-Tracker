import React, { useState, useEffect } from 'react';
import { toast } from 'react-toastify';
import { analyticsAPI, budgetAPI, reportAPI } from '../services/api';
import ChartComponent from '../components/ChartComponent';
import BudgetCard from '../components/BudgetCard';
import { FiDollarSign, FiTrendingUp, FiPieChart, FiActivity, FiDownload, FiFileText } from 'react-icons/fi';

/**
 * Dashboard page - main landing page after login.
 * Shows spending overview, charts, budget status, AI insights, and recent transactions.
 */

const categoryEmojis = {
  Food: '🍽️', Transport: '🚗', Entertainment: '🎬',
  Shopping: '🛍️', Utilities: '💡', Healthcare: '🏥',
  Education: '📚', Subscriptions: '📱', Other: '📦',
};

function Dashboard() {
  const [dashboardData, setDashboardData] = useState(null);
  const [monthlyTrend, setMonthlyTrend] = useState([]);
  const [budgetData, setBudgetData] = useState(null);
  const [insights, setInsights] = useState(null);
  const [loading, setLoading] = useState(true);
  const username = localStorage.getItem('username') || 'User';

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    setLoading(true);
    try {
      const [dashRes, trendRes, budgetRes, insightRes] = await Promise.allSettled([
        analyticsAPI.getDashboard(),
        analyticsAPI.getMonthlyTrend(),
        budgetAPI.getStatus(),
        analyticsAPI.getInsights(),
      ]);

      if (dashRes.status === 'fulfilled') setDashboardData(dashRes.value.data);
      if (trendRes.status === 'fulfilled') setMonthlyTrend(trendRes.value.data);
      if (budgetRes.status === 'fulfilled') setBudgetData(budgetRes.value.data);
      if (insightRes.status === 'fulfilled') setInsights(insightRes.value.data);
    } catch (error) {
      toast.error('Failed to load dashboard data');
    } finally {
      setLoading(false);
    }
  };

  const handleExportCsv = async () => {
    try {
      const response = await reportAPI.downloadCsv();
      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', 'expenses_report.csv');
      document.body.appendChild(link);
      link.click();
      link.remove();
      toast.success('CSV report downloaded! 📄');
    } catch (error) {
      toast.error('Failed to download CSV report');
    }
  };

  const handleExportPdf = async () => {
    try {
      const response = await reportAPI.downloadPdf();
      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', 'expenses_report.pdf');
      document.body.appendChild(link);
      link.click();
      link.remove();
      toast.success('PDF report downloaded! 📄');
    } catch (error) {
      toast.error('Failed to download PDF report');
    }
  };

  // Chart data preparation
  const categoryChartData = dashboardData?.categoryBreakdown
    ? {
        labels: Object.keys(dashboardData.categoryBreakdown),
        datasets: [{
          data: Object.values(dashboardData.categoryBreakdown),
          backgroundColor: [
            '#667eea', '#764ba2', '#f5576c', '#4facfe',
            '#38ef7d', '#f7b733', '#a855f7', '#ec4899', '#06b6d4',
          ],
        }],
      }
    : null;

  const trendChartData = monthlyTrend.length > 0
    ? {
        labels: monthlyTrend.map(m => m.label),
        datasets: [{
          label: 'Monthly Spending',
          data: monthlyTrend.map(m => m.total),
        }],
      }
    : null;

  const dailyChartData = dashboardData?.dailySpending
    ? {
        labels: Object.keys(dashboardData.dailySpending).sort(),
        datasets: [{
          label: 'Daily Spending',
          data: Object.keys(dashboardData.dailySpending)
            .sort()
            .map(key => dashboardData.dailySpending[key]),
        }],
      }
    : null;

  if (loading) {
    return (
      <div className="loading-spinner">
        <div className="spinner"></div>
      </div>
    );
  }

  return (
    <div id="dashboard-page">
      {/* Page Header */}
      <div className="page-header">
        <div>
          <h1 className="page-title">
            <span className="page-title-icon">📊</span>
            Dashboard
          </h1>
          <p style={{ color: 'var(--text-muted)', marginTop: 4 }}>
            Welcome back, <strong>{username}</strong>! Here's your financial overview.
          </p>
        </div>
        <div className="btn-group">
          <button className="btn btn-outline" onClick={handleExportCsv} id="export-csv">
            <FiDownload /> CSV
          </button>
          <button className="btn btn-outline" onClick={handleExportPdf} id="export-pdf">
            <FiFileText /> PDF
          </button>
        </div>
      </div>

      {/* Stat Cards */}
      <div className="stat-cards">
        <div className="stat-card primary">
          <div className="stat-icon"><FiDollarSign /></div>
          <div className="stat-value">
            ${dashboardData?.totalSpending?.toFixed(2) || '0.00'}
          </div>
          <div className="stat-label">Total Spending This Month</div>
        </div>

        <div className="stat-card success">
          <div className="stat-icon"><FiTrendingUp /></div>
          <div className="stat-value">
            ${budgetData?.remaining?.toFixed(2) || '0.00'}
          </div>
          <div className="stat-label">Budget Remaining</div>
        </div>

        <div className="stat-card warning">
          <div className="stat-icon"><FiPieChart /></div>
          <div className="stat-value">
            {dashboardData?.categoryBreakdown
              ? Object.keys(dashboardData.categoryBreakdown).length
              : 0}
          </div>
          <div className="stat-label">Active Categories</div>
        </div>

        <div className="stat-card danger">
          <div className="stat-icon"><FiActivity /></div>
          <div className="stat-value">
            {insights?.spendingScore || 0}
          </div>
          <div className="stat-label">Financial Health Score</div>
        </div>
      </div>

      {/* Charts Row */}
      <div className="dashboard-grid">
        <div className="card">
          <div className="card-header">
            <h3 className="card-title">📈 Monthly Spending Trend</h3>
          </div>
          <ChartComponent
            type="line"
            data={trendChartData}
            height={300}
          />
        </div>

        <div className="card">
          <div className="card-header">
            <h3 className="card-title">🍩 Category Breakdown</h3>
          </div>
          <ChartComponent
            type="doughnut"
            data={categoryChartData}
            height={300}
          />
        </div>
      </div>

      {/* Daily Spending + Budget */}
      <div className="dashboard-grid-full">
        <div className="card">
          <div className="card-header">
            <h3 className="card-title">📅 Daily Spending</h3>
          </div>
          <ChartComponent
            type="bar"
            data={dailyChartData}
            height={280}
          />
        </div>

        <BudgetCard budgetData={budgetData} />
      </div>

      {/* AI Insights */}
      {insights && (
        <div className="card insights-panel" id="insights-panel">
          <div className="card-header">
            <h3 className="card-title">🧠 AI Spending Insights</h3>
            {insights.spendingScore !== undefined && (
              <span className={`score-badge ${
                insights.spendingScore >= 75 ? 'excellent' :
                insights.spendingScore >= 50 ? 'good' :
                insights.spendingScore >= 30 ? 'fair' : 'poor'
              }`}>
                Score: {insights.spendingScore}/100 — {insights.scoreLabel}
              </span>
            )}
          </div>

          {/* Overspending Alerts */}
          {insights.overspendingAlerts?.length > 0 && (
            <div style={{ marginBottom: 16 }}>
              {insights.overspendingAlerts.map((alert, i) => (
                <div key={i} className="insight-card insight-alert">
                  {alert}
                </div>
              ))}
            </div>
          )}

          {/* Suggestions */}
          {insights.suggestions?.length > 0 && (
            <div>
              {insights.suggestions.map((suggestion, i) => (
                <div key={i} className={`insight-card ${
                  suggestion.includes('Great job') || suggestion.includes('healthy')
                    ? 'insight-positive'
                    : 'insight-suggestion'
                }`}>
                  {suggestion}
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {/* Recent Transactions */}
      <div className="card mt-6" id="recent-transactions">
        <div className="card-header">
          <h3 className="card-title">🕐 Recent Transactions</h3>
        </div>
        {dashboardData?.recentTransactions?.length > 0 ? (
          <ul className="transaction-list">
            {dashboardData.recentTransactions.map((tx, i) => (
              <li key={tx.id || i} className="transaction-item">
                <div className="transaction-info">
                  <div className="transaction-icon">
                    {categoryEmojis[tx.category] || '📦'}
                  </div>
                  <div className="transaction-details">
                    <h4>{tx.title}</h4>
                    <span>{tx.date} • {tx.category}</span>
                  </div>
                </div>
                <div className="transaction-amount">
                  -${tx.amount?.toFixed(2)}
                </div>
              </li>
            ))}
          </ul>
        ) : (
          <div className="empty-state" style={{ padding: 30 }}>
            <p className="text-muted">No recent transactions</p>
          </div>
        )}
      </div>
    </div>
  );
}

export default Dashboard;
