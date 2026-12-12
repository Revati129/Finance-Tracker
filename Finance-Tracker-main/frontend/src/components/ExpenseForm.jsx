import React, { useState, useEffect } from 'react';
import { FiX } from 'react-icons/fi';

/**
 * Expense form modal for adding or editing expenses.
 * Handles validation and supports all expense fields including recurring.
 */

const CATEGORIES = [
  'Food', 'Transport', 'Entertainment', 'Shopping',
  'Utilities', 'Healthcare', 'Education', 'Subscriptions', 'Other'
];

function ExpenseForm({ expense, onSubmit, onClose }) {
  const [formData, setFormData] = useState({
    title: '',
    amount: '',
    category: 'Food',
    date: new Date().toISOString().split('T')[0],
    notes: '',
    recurring: false,
  });
  const [errors, setErrors] = useState({});

  // Populate form if editing
  useEffect(() => {
    if (expense) {
      setFormData({
        title: expense.title || '',
        amount: expense.amount || '',
        category: expense.category || 'Food',
        date: expense.date || new Date().toISOString().split('T')[0],
        notes: expense.notes || '',
        recurring: expense.recurring || false,
      });
    }
  }, [expense]);

  const validate = () => {
    const newErrors = {};
    if (!formData.title.trim()) newErrors.title = 'Title is required';
    if (!formData.amount || formData.amount <= 0) newErrors.amount = 'Valid amount is required';
    if (!formData.date) newErrors.date = 'Date is required';
    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    if (validate()) {
      onSubmit({
        ...formData,
        amount: parseFloat(formData.amount),
      });
    }
  };

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : value,
    }));
    // Clear error for field being edited
    if (errors[name]) {
      setErrors(prev => ({ ...prev, [name]: undefined }));
    }
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content dashboard-form" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h2 className="modal-title">
            {expense ? '✏️ Edit Expense' : '➕ Add Expense'}
          </h2>
          <button className="modal-close" onClick={onClose} id="close-expense-form">
            <FiX />
          </button>
        </div>

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="expense-title">Title</label>
            <input
              type="text"
              id="expense-title"
              name="title"
              value={formData.title}
              onChange={handleChange}
              placeholder="e.g., Grocery shopping"
              className="form-input"
            />
            {errors.title && <small style={{ color: 'var(--accent-danger)' }}>{errors.title}</small>}
          </div>

          <div className="form-row">
            <div className="form-group">
              <label htmlFor="expense-amount">Amount ($)</label>
              <input
                type="number"
                id="expense-amount"
                name="amount"
                value={formData.amount}
                onChange={handleChange}
                placeholder="0.00"
                step="0.01"
                min="0"
                className="form-input"
              />
              {errors.amount && <small style={{ color: 'var(--accent-danger)' }}>{errors.amount}</small>}
            </div>

            <div className="form-group">
              <label htmlFor="expense-category">Category</label>
              <select
                id="expense-category"
                name="category"
                value={formData.category}
                onChange={handleChange}
              >
                {CATEGORIES.map(cat => (
                  <option key={cat} value={cat}>{cat}</option>
                ))}
              </select>
            </div>
          </div>

          <div className="form-group">
            <label htmlFor="expense-date">Date</label>
            <input
              type="date"
              id="expense-date"
              name="date"
              value={formData.date}
              onChange={handleChange}
              className="form-input"
            />
            {errors.date && <small style={{ color: 'var(--accent-danger)' }}>{errors.date}</small>}
          </div>

          <div className="form-group">
            <label htmlFor="expense-notes">Notes (optional)</label>
            <textarea
              id="expense-notes"
              name="notes"
              value={formData.notes}
              onChange={handleChange}
              placeholder="Add any additional notes..."
              rows="3"
            />
          </div>

          <div className="checkbox-group">
            <input
              type="checkbox"
              id="expense-recurring"
              name="recurring"
              checked={formData.recurring}
              onChange={handleChange}
            />
            <label htmlFor="expense-recurring">🔄 Recurring expense</label>
          </div>

          <div style={{ marginTop: 24, display: 'flex', gap: 12 }}>
            <button type="submit" className="btn btn-primary" style={{ flex: 1 }} id="submit-expense">
              {expense ? 'Update Expense' : 'Add Expense'}
            </button>
            <button type="button" className="btn btn-outline" onClick={onClose}>
              Cancel
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

export default ExpenseForm;
