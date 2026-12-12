import React, { useState, useEffect } from 'react';
import { toast } from 'react-toastify';
import { budgetAPI } from '../services/api';
import BudgetCard from '../components/BudgetCard';
import ChartComponent from '../components/ChartComponent';
import { FiDollarSign, FiSave, FiTrash2 } from 'react-icons/fi';

/**
 * Budget management page.
 * Set monthly budgets with category limits and view spending status.
 */

const CATEGORIES = [
  'Food', 'Transport', 'Entertainment', 'Shopping',
  'Utilities', 'Healthcare', 'Education', 'Subscriptions', 'Other'
];

function Budget() {
  const [budgets, setBudgets] = useState([]);
  const [budgetStatus, setBudgetStatus] = useState(null);
  const [loading, setLoading] = useState(true);

  // Budget form
  const [formData, setFormData] = useState({
    month: new Date().getMonth() + 1,
    year: new Date().getFullYear(),
    budgetAmount: '',
    categoryLimits: {},
  });

  const [showCategoryLimits, setShowCategoryLimits] = useState(false);

  useEffect(() => {
    fetchBudgetData();
  }, []);

  const fetchBudgetData = async () => {
    setLoading(true);
    try {
      const [budgetsRes, statusRes] = await Promise.allSettled([
        budgetAPI.getAll(),
        budgetAPI.getStatus(),
      ]);

      if (budgetsRes.status === 'fulfilled') setBudgets(budgetsRes.value.data);
      if (statusRes.status === 'fulfilled') {
        setBudgetStatus(statusRes.value.data);
        // Pre-fill form with existing budget data
        if (statusRes.value.data.budgetAmount > 0) {
          setFormData(prev => ({
            ...prev,
            budgetAmount: statusRes.value.data.budgetAmount,
            categoryLimits: statusRes.value.data.categoryLimits || {},
          }));
        }
      }
    } catch (error) {
      toast.error('Failed to load budget data');
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!formData.budgetAmount || formData.budgetAmount <= 0) {
      toast.error('Please enter a valid budget amount');
      return;
    }

    try {
      const data = {
        month: parseInt(formData.month),
        year: parseInt(formData.year),
        budgetAmount: parseFloat(formData.budgetAmount),
        categoryLimits: Object.keys(formData.categoryLimits).length > 0
          ? formData.categoryLimits
          : null,
      };

      await budgetAPI.set(data);
      toast.success('Budget saved successfully! ✅');
      fetchBudgetData();
    } catch (error) {
      toast.error('Failed to save budget');
    }
  };

  const handleDeleteBudget = async (id) => {
    if (!window.confirm('Are you sure you want to delete this budget?')) return;

    try {
      await budgetAPI.delete(id);
      toast.success('Budget deleted! 🗑️');
      fetchBudgetData();
    } catch (error) {
      toast.error('Failed to delete budget');
    }
  };

  const handleCategoryLimitChange = (category, value) => {
    setFormData(prev => ({
      ...prev,
      categoryLimits: {
        ...prev.categoryLimits,
        [category]: value ? parseFloat(value) : undefined,
      },
    }));
  };

  // Category spending chart
  const categoryChartData = budgetStatus?.categorySpending
    ? {
        labels: Object.keys(budgetStatus.categorySpending),
        datasets: [{
          label: 'Spending',
          data: Object.values(budgetStatus.categorySpending),
        }],
      }
    : null;

  const monthNames = [
    'January', 'February', 'March', 'April', 'May', 'June',
    'July', 'August', 'September', 'October', 'November', 'December'
  ];

  if (loading) {
    return (
      <div className="loading-spinner">
        <div className="spinner"></div>
      </div>
    );
  }

  return (
    <div id="budget-page">
      {/* Page Header */}
      <div className="page-header">
        <h1 className="page-title">
          <span className="page-title-icon">💳</span>
          Budget Management
        </h1>
      </div>

      <div className="dashboard-grid">
        {/* Budget Form */}
        <div className="card dashboard-form">
          <div className="card-header">
            <h3 className="card-title">📝 Set Monthly Budget</h3>
          </div>

          <form onSubmit={handleSubmit}>
            <div className="form-row">
              <div className="form-group">
                <label htmlFor="budget-month">Month</label>
                <select
                  id="budget-month"
                  value={formData.month}
                  onChange={(e) => setFormData({ ...formData, month: e.target.value })}
                >
                  {monthNames.map((name, i) => (
                    <option key={i} value={i + 1}>{name}</option>
                  ))}
                </select>
              </div>

              <div className="form-group">
                <label htmlFor="budget-year">Year</label>
                <select
                  id="budget-year"
                  value={formData.year}
                  onChange={(e) => setFormData({ ...formData, year: e.target.value })}
                >
                  {[2024, 2025, 2026, 2027].map(y => (
                    <option key={y} value={y}>{y}</option>
                  ))}
                </select>
              </div>
            </div>

            <div className="form-group">
              <label htmlFor="budget-amount">
                <FiDollarSign style={{ marginRight: 4, verticalAlign: 'middle' }} />
                Total Monthly Budget ($)
              </label>
              <input
                type="number"
                id="budget-amount"
                value={formData.budgetAmount}
                onChange={(e) => setFormData({ ...formData, budgetAmount: e.target.value })}
                placeholder="Enter your monthly budget"
                min="0"
                step="0.01"
                className="form-input"
              />
            </div>

            {/* Category Limits Toggle */}
            <div className="checkbox-group" style={{ marginBottom: 16 }}>
              <input
                type="checkbox"
                id="show-category-limits"
                checked={showCategoryLimits}
                onChange={() => setShowCategoryLimits(!showCategoryLimits)}
              />
              <label htmlFor="show-category-limits">Set category-specific limits</label>
            </div>

            {showCategoryLimits && (
              <div style={{
                padding: 16,
                background: 'var(--bg-primary)',
                borderRadius: 'var(--radius-md)',
                marginBottom: 16,
              }}>
                {CATEGORIES.map(cat => (
                  <div key={cat} style={{
                    display: 'flex', alignItems: 'center', gap: 12,
                    marginBottom: 8,
                  }}>
                    <span style={{ width: 120, fontSize: '0.85rem', fontWeight: 500 }}>{cat}</span>
                    <input
                      type="number"
                      value={formData.categoryLimits[cat] || ''}
                      onChange={(e) => handleCategoryLimitChange(cat, e.target.value)}
                      placeholder="No limit"
                      min="0"
                      step="0.01"
                      className="form-input"
                      style={{ flex: 1 }}
                    />
                  </div>
                ))}
              </div>
            )}

            <button type="submit" className="btn btn-primary" style={{ width: '100%' }} id="save-budget">
              <FiSave /> Save Budget
            </button>
          </form>
        </div>

        {/* Budget Status Card */}
        <BudgetCard budgetData={budgetStatus} />
      </div>

      {/* Category Spending Chart */}
      {categoryChartData && (
        <div className="card mt-6">
          <div className="card-header">
            <h3 className="card-title">📊 Category Spending</h3>
          </div>
          <ChartComponent
            type="bar"
            data={categoryChartData}
            height={300}
          />
        </div>
      )}

      {/* Budget History */}
      {budgets.length > 0 && (
        <div className="card mt-6">
          <div className="card-header">
            <h3 className="card-title">📋 Budget History</h3>
          </div>
          <div className="table-container">
            <table className="data-table" id="budget-history-table">
              <thead>
                <tr>
                  <th>Month</th>
                  <th>Year</th>
                  <th>Budget Amount</th>
                  <th>Category Limits</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {budgets.map((budget) => (
                  <tr key={budget.id}>
                    <td>{monthNames[budget.month - 1]}</td>
                    <td>{budget.year}</td>
                    <td className="amount">${budget.budgetAmount?.toFixed(2)}</td>
                    <td>
                      {budget.categoryLimits && Object.keys(budget.categoryLimits).length > 0
                        ? Object.entries(budget.categoryLimits)
                            .map(([cat, limit]) => `${cat}: $${limit}`)
                            .join(', ')
                        : 'None set'
                      }
                    </td>
                    <td>
                      <button
                        className="btn btn-danger btn-sm btn-icon"
                        onClick={() => handleDeleteBudget(budget.id)}
                        title="Delete budget"
                      >
                        <FiTrash2 size={14} />
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}

export default Budget;
