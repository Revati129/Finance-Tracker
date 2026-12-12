import React, { useState, useEffect } from 'react';
import { toast } from 'react-toastify';
import { expenseAPI } from '../services/api';
import ExpenseForm from '../components/ExpenseForm';
import ExpenseList from '../components/ExpenseList';
import { FiPlus, FiFilter } from 'react-icons/fi';

/**
 * Expenses page - full expense management.
 * Supports CRUD operations, filtering, and pagination.
 */

const CATEGORIES = [
  '', 'Food', 'Transport', 'Entertainment', 'Shopping',
  'Utilities', 'Healthcare', 'Education', 'Subscriptions', 'Other'
];

function Expenses() {
  const [expenses, setExpenses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [editingExpense, setEditingExpense] = useState(null);

  // Pagination
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalItems, setTotalItems] = useState(0);
  const pageSize = 10;

  // Filters
  const [filters, setFilters] = useState({
    category: '',
    startDate: '',
    endDate: '',
    minAmount: '',
    maxAmount: '',
  });

  useEffect(() => {
    fetchExpenses();
  }, [currentPage]);

  const fetchExpenses = async () => {
    setLoading(true);
    try {
      const params = {
        page: currentPage,
        size: pageSize,
      };

      // Apply active filters
      if (filters.category) params.category = filters.category;
      if (filters.startDate) params.startDate = filters.startDate;
      if (filters.endDate) params.endDate = filters.endDate;
      if (filters.minAmount) params.minAmount = parseFloat(filters.minAmount);
      if (filters.maxAmount) params.maxAmount = parseFloat(filters.maxAmount);

      const response = await expenseAPI.getAll(params);
      setExpenses(response.data.expenses || []);
      setTotalPages(response.data.totalPages || 0);
      setTotalItems(response.data.totalItems || 0);
    } catch (error) {
      toast.error('Failed to load expenses');
    } finally {
      setLoading(false);
    }
  };

  const handleAddExpense = async (data) => {
    try {
      await expenseAPI.create(data);
      toast.success('Expense added successfully! ✅');
      setShowForm(false);
      fetchExpenses();
    } catch (error) {
      const message = error.response?.data?.message || 'Failed to add expense';
      toast.error(message);
    }
  };

  const handleUpdateExpense = async (data) => {
    try {
      await expenseAPI.update(editingExpense.id, data);
      toast.success('Expense updated successfully! ✅');
      setShowForm(false);
      setEditingExpense(null);
      fetchExpenses();
    } catch (error) {
      const message = error.response?.data?.message || 'Failed to update expense';
      toast.error(message);
    }
  };

  const handleDeleteExpense = async (id) => {
    if (!window.confirm('Are you sure you want to delete this expense?')) return;

    try {
      await expenseAPI.delete(id);
      toast.success('Expense deleted! 🗑️');
      fetchExpenses();
    } catch (error) {
      toast.error('Failed to delete expense');
    }
  };

  const handleEdit = (expense) => {
    setEditingExpense(expense);
    setShowForm(true);
  };

  const handleFilterChange = (e) => {
    setFilters({
      ...filters,
      [e.target.name]: e.target.value,
    });
  };

  const applyFilters = () => {
    setCurrentPage(0);
    fetchExpenses();
  };

  const clearFilters = () => {
    setFilters({
      category: '',
      startDate: '',
      endDate: '',
      minAmount: '',
      maxAmount: '',
    });
    setCurrentPage(0);
    setTimeout(fetchExpenses, 100);
  };

  return (
    <div id="expenses-page">
      {/* Page Header */}
      <div className="page-header">
        <h1 className="page-title">
          <span className="page-title-icon">💰</span>
          Expenses
        </h1>
        <div className="btn-group">
          <button
            className="btn btn-primary"
            onClick={() => { setEditingExpense(null); setShowForm(true); }}
            id="add-expense-btn"
          >
            <FiPlus /> Add Expense
          </button>
        </div>
      </div>

      {/* Filter Bar */}
      <div className="filter-bar" id="expense-filters">
        <select name="category" value={filters.category} onChange={handleFilterChange}>
          <option value="">All Categories</option>
          {CATEGORIES.filter(c => c).map(cat => (
            <option key={cat} value={cat}>{cat}</option>
          ))}
        </select>

        <input
          type="date"
          name="startDate"
          value={filters.startDate}
          onChange={handleFilterChange}
          placeholder="Start Date"
        />

        <input
          type="date"
          name="endDate"
          value={filters.endDate}
          onChange={handleFilterChange}
          placeholder="End Date"
        />

        <input
          type="number"
          name="minAmount"
          value={filters.minAmount}
          onChange={handleFilterChange}
          placeholder="Min Amount"
          step="0.01"
          min="0"
          style={{ width: 120 }}
        />

        <input
          type="number"
          name="maxAmount"
          value={filters.maxAmount}
          onChange={handleFilterChange}
          placeholder="Max Amount"
          step="0.01"
          min="0"
          style={{ width: 120 }}
        />

        <button className="btn btn-primary btn-sm" onClick={applyFilters}>
          <FiFilter /> Filter
        </button>
        <button className="btn btn-outline btn-sm" onClick={clearFilters}>
          Clear
        </button>
      </div>

      {/* Results Info */}
      <p style={{ color: 'var(--text-muted)', marginBottom: 16, fontSize: '0.85rem' }}>
        Showing {expenses.length} of {totalItems} expenses
      </p>

      {/* Expense Table */}
      <div className="card">
        {loading ? (
          <div className="loading-spinner">
            <div className="spinner"></div>
          </div>
        ) : (
          <ExpenseList
            expenses={expenses}
            onEdit={handleEdit}
            onDelete={handleDeleteExpense}
          />
        )}
      </div>

      {/* Pagination */}
      {totalPages > 1 && (
        <div className="pagination" id="expense-pagination">
          <button
            onClick={() => setCurrentPage(prev => Math.max(0, prev - 1))}
            disabled={currentPage === 0}
          >
            ← Previous
          </button>

          {Array.from({ length: Math.min(totalPages, 5) }, (_, i) => {
            const pageNum = currentPage < 3
              ? i
              : Math.min(currentPage - 2 + i, totalPages - 1);
            return (
              <button
                key={pageNum}
                className={currentPage === pageNum ? 'active' : ''}
                onClick={() => setCurrentPage(pageNum)}
              >
                {pageNum + 1}
              </button>
            );
          })}

          <span className="pagination-info">
            Page {currentPage + 1} of {totalPages}
          </span>

          <button
            onClick={() => setCurrentPage(prev => Math.min(totalPages - 1, prev + 1))}
            disabled={currentPage >= totalPages - 1}
          >
            Next →
          </button>
        </div>
      )}

      {/* Expense Form Modal */}
      {showForm && (
        <ExpenseForm
          expense={editingExpense}
          onSubmit={editingExpense ? handleUpdateExpense : handleAddExpense}
          onClose={() => { setShowForm(false); setEditingExpense(null); }}
        />
      )}
    </div>
  );
}

export default Expenses;
