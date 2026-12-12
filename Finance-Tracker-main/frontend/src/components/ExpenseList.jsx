import React from 'react';
import { FiEdit2, FiTrash2, FiRepeat } from 'react-icons/fi';

/**
 * Expense list component with table display.
 * Shows expenses with edit and delete actions.
 */

const categoryEmojis = {
  Food: '🍽️',
  Transport: '🚗',
  Entertainment: '🎬',
  Shopping: '🛍️',
  Utilities: '💡',
  Healthcare: '🏥',
  Education: '📚',
  Subscriptions: '📱',
  Other: '📦',
};

function ExpenseList({ expenses, onEdit, onDelete }) {
  if (!expenses || expenses.length === 0) {
    return (
      <div className="empty-state">
        <div className="empty-state-icon">📋</div>
        <h3>No Expenses Found</h3>
        <p>Start tracking your spending by adding your first expense.</p>
      </div>
    );
  }

  return (
    <div className="table-container">
      <table className="data-table" id="expense-table">
        <thead>
          <tr>
            <th>Title</th>
            <th>Amount</th>
            <th>Category</th>
            <th>Date</th>
            <th>Notes</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {expenses.map((expense, index) => (
            <tr
              key={expense.id || index}
              style={{ animationDelay: `${index * 0.05}s` }}
            >
              <td>
                <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                  <span style={{ fontWeight: 600, color: 'var(--text-primary)' }}>
                    {expense.title}
                  </span>
                  {expense.recurring && (
                    <FiRepeat
                      size={14}
                      style={{ color: 'var(--accent-primary)' }}
                      title="Recurring expense"
                    />
                  )}
                </div>
              </td>
              <td className="amount">
                ${expense.amount?.toFixed(2)}
              </td>
              <td>
                <span className={`category-tag ${expense.category?.toLowerCase()}`}>
                  {categoryEmojis[expense.category] || '📦'} {expense.category}
                </span>
              </td>
              <td>{expense.date}</td>
              <td style={{ maxWidth: 200, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                {expense.notes || '—'}
              </td>
              <td>
                <div className="btn-group">
                  <button
                    className="btn btn-outline btn-sm btn-icon"
                    onClick={() => onEdit(expense)}
                    title="Edit expense"
                    id={`edit-expense-${expense.id}`}
                  >
                    <FiEdit2 size={14} />
                  </button>
                  <button
                    className="btn btn-danger btn-sm btn-icon"
                    onClick={() => onDelete(expense.id)}
                    title="Delete expense"
                    id={`delete-expense-${expense.id}`}
                  >
                    <FiTrash2 size={14} />
                  </button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default ExpenseList;
