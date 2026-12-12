package com.finance.service;

import com.finance.dto.ExpenseDTO;
import com.finance.exception.CustomException;
import com.finance.model.Expense;
import com.finance.repository.ExpenseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for managing expenses.
 * Handles CRUD operations, filtering, and pagination.
 */
@Service
public class ExpenseService {

    private static final Logger logger = LoggerFactory.getLogger(ExpenseService.class);

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    /**
     * Add a new expense for a user.
     */
    public Expense addExpense(String userId, ExpenseDTO dto) {
        logger.info("Adding expense for user: {}", userId);

        Expense expense = new Expense();
        expense.setUserId(userId);
        expense.setTitle(dto.getTitle());
        expense.setAmount(dto.getAmount());
        expense.setCategory(dto.getCategory());
        expense.setDate(LocalDate.parse(dto.getDate()));
        expense.setNotes(dto.getNotes());
        expense.setRecurring(dto.isRecurring());

        String id = expenseRepository.save(expense);
        expense.setId(id);
        return expense;
    }

    /**
     * Update an existing expense.
     * Verifies ownership before updating.
     */
    public Expense updateExpense(String userId, String expenseId, ExpenseDTO dto) {
        logger.info("Updating expense {} for user: {}", expenseId, userId);

        Expense existing = expenseRepository.findById(expenseId);
        if (existing == null) {
            throw new CustomException("Expense not found", HttpStatus.NOT_FOUND);
        }
        if (!existing.getUserId().equals(userId)) {
            throw new CustomException("Unauthorized access to expense", HttpStatus.FORBIDDEN);
        }

        existing.setTitle(dto.getTitle());
        existing.setAmount(dto.getAmount());
        existing.setCategory(dto.getCategory());
        existing.setDate(LocalDate.parse(dto.getDate()));
        existing.setNotes(dto.getNotes());
        existing.setRecurring(dto.isRecurring());

        expenseRepository.update(expenseId, existing);
        return existing;
    }

    /**
     * Delete an expense.
     * Verifies ownership before deleting.
     */
    public void deleteExpense(String userId, String expenseId) {
        logger.info("Deleting expense {} for user: {}", expenseId, userId);

        Expense existing = expenseRepository.findById(expenseId);
        if (existing == null) {
            throw new CustomException("Expense not found", HttpStatus.NOT_FOUND);
        }
        if (!existing.getUserId().equals(userId)) {
            throw new CustomException("Unauthorized access to expense", HttpStatus.FORBIDDEN);
        }

        expenseRepository.delete(expenseId);
    }

    /**
     * Get a single expense by ID.
     */
    public Expense getExpense(String userId, String expenseId) {
        Expense expense = expenseRepository.findById(expenseId);
        if (expense == null) {
            throw new CustomException("Expense not found", HttpStatus.NOT_FOUND);
        }
        if (!expense.getUserId().equals(userId)) {
            throw new CustomException("Unauthorized access to expense", HttpStatus.FORBIDDEN);
        }
        return expense;
    }

    /**
     * Get all expenses for a user with optional filters.
     */
    public Map<String, Object> getExpenses(String userId, String category,
                                            String startDate, String endDate,
                                            Double minAmount, Double maxAmount,
                                            int page, int size) {
        List<Expense> expenses;

        // Apply filters based on provided parameters
        if (category != null && !category.isEmpty()) {
            expenses = expenseRepository.findByUserIdAndCategory(userId, category);
        } else if (startDate != null && endDate != null) {
            expenses = expenseRepository.findByUserIdAndDateRange(userId, startDate, endDate);
        } else {
            expenses = expenseRepository.findByUserIdPaginated(userId, page, size);
        }

        // Apply amount range filter in-memory (Firestore limitation with multiple ranges)
        if (minAmount != null || maxAmount != null) {
            expenses = expenses.stream()
                    .filter(e -> (minAmount == null || e.getAmount() >= minAmount))
                    .filter(e -> (maxAmount == null || e.getAmount() <= maxAmount))
                    .collect(Collectors.toList());
        }

        long totalCount = expenseRepository.countByUserId(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("expenses", expenses);
        result.put("currentPage", page);
        result.put("pageSize", size);
        result.put("totalItems", totalCount);
        result.put("totalPages", (int) Math.ceil((double) totalCount / size));

        return result;
    }

    /**
     * Get all expenses for a user (no pagination).
     */
    public List<Expense> getAllExpenses(String userId) {
        return expenseRepository.findByUserId(userId);
    }

    /**
     * Get total spending for a user in a specific month/year.
     */
    public double getTotalSpendingForMonth(String userId, int month, int year) {
        String startDate = String.format("%d-%02d-01", year, month);
        String endDate = String.format("%d-%02d-31", year, month);

        List<Expense> expenses = expenseRepository.findByUserIdAndDateRange(userId, startDate, endDate);
        return expenses.stream().mapToDouble(Expense::getAmount).sum();
    }

    /**
     * Get spending breakdown by category for a specific month/year.
     */
    public Map<String, Double> getCategoryBreakdown(String userId, int month, int year) {
        String startDate = String.format("%d-%02d-01", year, month);
        String endDate = String.format("%d-%02d-31", year, month);

        List<Expense> expenses = expenseRepository.findByUserIdAndDateRange(userId, startDate, endDate);

        return expenses.stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.summingDouble(Expense::getAmount)
                ));
    }

    /**
     * Get daily spending for a specific month/year.
     */
    public Map<String, Double> getDailySpending(String userId, int month, int year) {
        String startDate = String.format("%d-%02d-01", year, month);
        String endDate = String.format("%d-%02d-31", year, month);

        List<Expense> expenses = expenseRepository.findByUserIdAndDateRange(userId, startDate, endDate);

        return expenses.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getDate().toString(),
                        Collectors.summingDouble(Expense::getAmount)
                ));
    }

    /**
     * Get recent transactions (last N expenses).
     */
    public List<Expense> getRecentTransactions(String userId, int limit) {
        return expenseRepository.findByUserIdPaginated(userId, 0, limit);
    }
}
