package com.finance.controller;

import com.finance.dto.ExpenseDTO;
import com.finance.model.Expense;
import com.finance.service.AuthService;
import com.finance.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller for expense management endpoints.
 * All endpoints require JWT authentication.
 */
@RestController
@RequestMapping("/api/expenses")
@Tag(name = "Expenses", description = "Expense management APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final AuthService authService;

    public ExpenseController(ExpenseService expenseService, AuthService authService) {
        this.expenseService = expenseService;
        this.authService = authService;
    }

    /**
     * Add a new expense.
     * POST /api/expenses
     */
    @PostMapping
    @Operation(summary = "Add expense", description = "Create a new expense entry")
    public ResponseEntity<Expense> addExpense(@Valid @RequestBody ExpenseDTO dto,
                                               Authentication auth) {
        String userId = authService.getUserIdByUsername(auth.getName());
        Expense expense = expenseService.addExpense(userId, dto);
        return new ResponseEntity<>(expense, HttpStatus.CREATED);
    }

    /**
     * Update an existing expense.
     * PUT /api/expenses/{id}
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update expense", description = "Update an existing expense by ID")
    public ResponseEntity<Expense> updateExpense(@PathVariable String id,
                                                  @Valid @RequestBody ExpenseDTO dto,
                                                  Authentication auth) {
        String userId = authService.getUserIdByUsername(auth.getName());
        Expense expense = expenseService.updateExpense(userId, id, dto);
        return ResponseEntity.ok(expense);
    }

    /**
     * Delete an expense.
     * DELETE /api/expenses/{id}
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete expense", description = "Delete an expense by ID")
    public ResponseEntity<Map<String, String>> deleteExpense(@PathVariable String id,
                                                              Authentication auth) {
        String userId = authService.getUserIdByUsername(auth.getName());
        expenseService.deleteExpense(userId, id);
        return ResponseEntity.ok(Map.of("message", "Expense deleted successfully"));
    }

    /**
     * Get a single expense by ID.
     * GET /api/expenses/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get expense", description = "Retrieve a single expense by ID")
    public ResponseEntity<Expense> getExpense(@PathVariable String id,
                                               Authentication auth) {
        String userId = authService.getUserIdByUsername(auth.getName());
        Expense expense = expenseService.getExpense(userId, id);
        return ResponseEntity.ok(expense);
    }

    /**
     * Get all expenses with optional filters and pagination.
     * GET /api/expenses
     *
     * Query parameters:
     * - category: Filter by category
     * - startDate: Filter by date range start (YYYY-MM-DD)
     * - endDate: Filter by date range end (YYYY-MM-DD)
     * - minAmount: Filter by minimum amount
     * - maxAmount: Filter by maximum amount
     * - page: Page number (default: 0)
     * - size: Page size (default: 10)
     */
    @GetMapping
    @Operation(summary = "List expenses", description = "Get all expenses with optional filters and pagination")
    public ResponseEntity<Map<String, Object>> getExpenses(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Double minAmount,
            @RequestParam(required = false) Double maxAmount,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication auth) {
        String userId = authService.getUserIdByUsername(auth.getName());
        Map<String, Object> result = expenseService.getExpenses(
                userId, category, startDate, endDate, minAmount, maxAmount, page, size);
        return ResponseEntity.ok(result);
    }
}
