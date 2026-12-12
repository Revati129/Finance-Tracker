import React from 'react';
import { FiAlertTriangle, FiCheckCircle } from 'react-icons/fi';

/**
 * Budget card component showing budget vs spending with progress bar.
 */
function BudgetCard({ budgetData }) {
  if (!budgetData) {
    return (
      <div className="card">
        <div className="empty-state" style={{ padding: 20 }}>
          <div className="empty-state-icon">💳</div>
          <h3>No Budget Set</h3>
          <p>Set a monthly budget to track your spending.</p>
        </div>
      </div>
    );
  }

  const {
    budgetAmount = 0,
    totalSpent = 0,
    remaining = 0,
    exceeded = false,
    percentUsed = 0,
    categorySpending = {},
    categoryLimits = {},
    categoryExceeded = {},
  } = budgetData;

  const getProgressClass = () => {
    if (percentUsed >= 100) return 'danger';
    if (percentUsed >= 75) return 'warning';
    return '';
  };

  return (
    <div className="card" id="budget-card">
      <div className="card-header">
        <h3 className="card-title">📊 Budget Overview</h3>
        <span className={`score-badge ${exceeded ? 'poor' : percentUsed > 75 ? 'fair' : 'excellent'}`}>
          {percentUsed}% used
        </span>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: 16, marginBottom: 20 }}>
        <div>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', marginBottom: 4 }}>Budget</div>
          <div style={{ fontSize: '1.3rem', fontWeight: 700, color: 'var(--text-primary)' }}>
            ${budgetAmount.toFixed(2)}
          </div>
        </div>
        <div>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', marginBottom: 4 }}>Spent</div>
          <div style={{ fontSize: '1.3rem', fontWeight: 700, color: 'var(--accent-danger)' }}>
            ${totalSpent.toFixed(2)}
          </div>
        </div>
        <div>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', marginBottom: 4 }}>Remaining</div>
          <div style={{
            fontSize: '1.3rem',
            fontWeight: 700,
            color: remaining >= 0 ? 'var(--accent-success)' : 'var(--accent-danger)'
          }}>
            ${Math.abs(remaining).toFixed(2)}
            {remaining < 0 && ' over'}
          </div>
        </div>
      </div>

      <div className="budget-progress">
        <div className="progress-bar-container">
          <div
            className={`progress-bar ${getProgressClass()}`}
            style={{ width: `${Math.min(percentUsed, 100)}%` }}
          />
        </div>
        <div className="budget-info">
          <span>${totalSpent.toFixed(2)} spent</span>
          <span>${budgetAmount.toFixed(2)} budget</span>
        </div>
      </div>

      {exceeded && (
        <div className="budget-alert">
          <FiAlertTriangle />
          <span>⚠️ You've exceeded your monthly budget!</span>
        </div>
      )}

      {!exceeded && percentUsed < 75 && (
        <div style={{
          display: 'flex', alignItems: 'center', gap: 10,
          padding: '14px 18px', borderRadius: 'var(--radius-md)',
          background: 'rgba(56, 239, 125, 0.1)', color: '#11998e',
          fontWeight: 600, fontSize: '0.9rem', marginTop: 12
        }}>
          <FiCheckCircle />
          <span>You're staying within budget. Great job! 🌟</span>
        </div>
      )}

      {/* Category Spending Breakdown */}
      {Object.keys(categorySpending).length > 0 && (
        <div style={{ marginTop: 24 }}>
          <h4 style={{ fontSize: '0.9rem', fontWeight: 700, marginBottom: 12, color: 'var(--text-primary)' }}>
            Category Spending
          </h4>
          {Object.entries(categorySpending)
            .sort(([, a], [, b]) => b - a)
            .map(([category, amount]) => {
              const limit = categoryLimits?.[category];
              const isOver = categoryExceeded?.[category];
              const pct = limit ? Math.min((amount / limit) * 100, 100) : 0;

              return (
                <div key={category} style={{ marginBottom: 10 }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.85rem', marginBottom: 4 }}>
                    <span style={{ fontWeight: 500, color: 'var(--text-primary)' }}>{category}</span>
                    <span style={{ color: isOver ? 'var(--accent-danger)' : 'var(--text-secondary)' }}>
                      ${amount.toFixed(2)}
                      {limit ? ` / $${limit.toFixed(2)}` : ''}
                    </span>
                  </div>
                  {limit && (
                    <div className="progress-bar-container" style={{ height: 6 }}>
                      <div
                        className={`progress-bar ${isOver ? 'danger' : pct > 75 ? 'warning' : ''}`}
                        style={{ width: `${pct}%` }}
                      />
                    </div>
                  )}
                </div>
              );
            })}
        </div>
      )}
    </div>
  );
}

export default BudgetCard;
