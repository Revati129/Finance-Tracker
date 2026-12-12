package com.finance.service;

import com.finance.dto.BudgetDTO;
import com.finance.exception.CustomException;
import com.finance.model.Budget;
import com.finance.repository.BudgetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for managing user budgets.
 * Handles budget creation, tracking, and overspending alerts.
 */
@Service
public class BudgetService {

    private static final Logger logger = LoggerFactory.getLogger(BudgetService.class);

    private final BudgetRepository budgetRepository;
    private final ExpenseService expenseService;

    public BudgetService(BudgetRepository budgetRepository, ExpenseService expenseService) {
        this.budgetRepository = budgetRepository;
        this.expenseService = expenseService;
    }

    /**
     * Set (create or update) a monthly budget for a user.
     */
    public Budget setBudget(String userId, BudgetDTO dto) {
        logger.info("Setting budget for user: {} - {}/{}", userId, dto.getMonth(), dto.getYear());

        // Check if a budget already exists for this month/year
        Budget existing = budgetRepository.findByUserIdAndMonthAndYear(
                userId, dto.getMonth(), dto.getYear());

        if (existing != null) {
            // Update existing budget
            existing.setBudgetAmount(dto.getBudgetAmount());
            if (dto.getCategoryLimits() != null) {
                existing.setCategoryLimits(dto.getCategoryLimits());
            }
            budgetRepository.update(existing.getId(), existing);
            return existing;
        }

        // Create new budget
        Budget budget = new Budget(userId, dto.getMonth(), dto.getYear(), dto.getBudgetAmount());
        if (dto.getCategoryLimits() != null) {
            budget.setCategoryLimits(dto.getCategoryLimits());
        }

        String id = budgetRepository.save(budget);
        budget.setId(id);
        return budget;
    }

    /**
     * Get budget details with spending information for a specific month.
     * Returns budget amount, total spent, remaining, and category breakdown.
     */
    public Map<String, Object> getBudgetStatus(String userId, int month, int year) {
        Budget budget = budgetRepository.findByUserIdAndMonthAndYear(userId, month, year);

        double totalSpent = expenseService.getTotalSpendingForMonth(userId, month, year);
        Map<String, Double> categorySpending = expenseService.getCategoryBreakdown(userId, month, year);

        Map<String, Object> status = new HashMap<>();
        status.put("month", month);
        status.put("year", year);
        status.put("totalSpent", totalSpent);
        status.put("categorySpending", categorySpending);

        if (budget != null) {
            status.put("budgetId", budget.getId());
            status.put("budgetAmount", budget.getBudgetAmount());
            status.put("remaining", budget.getBudgetAmount() - totalSpent);
            status.put("exceeded", totalSpent > budget.getBudgetAmount());
            status.put("percentUsed",
                    budget.getBudgetAmount() > 0
                            ? Math.round((totalSpent / budget.getBudgetAmount()) * 100.0)
                            : 0);
            status.put("categoryLimits", budget.getCategoryLimits());

            // Check which categories exceeded their limits
            Map<String, Boolean> categoryExceeded = new HashMap<>();
            if (budget.getCategoryLimits() != null) {
                budget.getCategoryLimits().forEach((category, limit) -> {
                    double spent = categorySpending.getOrDefault(category, 0.0);
                    categoryExceeded.put(category, spent > limit);
                });
            }
            status.put("categoryExceeded", categoryExceeded);
        } else {
            status.put("budgetAmount", 0);
            status.put("remaining", 0);
            status.put("exceeded", false);
            status.put("percentUsed", 0);
            status.put("message", "No budget set for this month");
        }

        return status;
    }

    /**
     * Get all budgets for a user.
     */
    public List<Budget> getAllBudgets(String userId) {
        return budgetRepository.findByUserId(userId);
    }

    /**
     * Delete a budget.
     */
    public void deleteBudget(String userId, String budgetId) {
        Budget budget = budgetRepository.findById(budgetId);
        if (budget == null) {
            throw new CustomException("Budget not found", HttpStatus.NOT_FOUND);
        }
        if (!budget.getUserId().equals(userId)) {
            throw new CustomException("Unauthorized access to budget", HttpStatus.FORBIDDEN);
        }
        budgetRepository.delete(budgetId);
    }

    /**
     * Check if user has exceeded their budget for the current month.
     * Used by the notification scheduler.
     */
    public boolean isBudgetExceeded(String userId, int month, int year) {
        Budget budget = budgetRepository.findByUserIdAndMonthAndYear(userId, month, year);
        if (budget == null) return false;

        double totalSpent = expenseService.getTotalSpendingForMonth(userId, month, year);
        return totalSpent > budget.getBudgetAmount();
    }
}
