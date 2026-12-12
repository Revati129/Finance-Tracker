package com.finance.controller;

import com.finance.dto.BudgetDTO;
import com.finance.model.Budget;
import com.finance.service.AuthService;
import com.finance.service.BudgetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Controller for budget management endpoints.
 * All endpoints require JWT authentication.
 */
@RestController
@RequestMapping("/api/budgets")
@Tag(name = "Budgets", description = "Budget management APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class BudgetController {

    private final BudgetService budgetService;
    private final AuthService authService;

    public BudgetController(BudgetService budgetService, AuthService authService) {
        this.budgetService = budgetService;
        this.authService = authService;
    }

    /**
     * Set (create or update) a monthly budget.
     * POST /api/budgets
     */
    @PostMapping
    @Operation(summary = "Set budget", description = "Create or update a monthly budget")
    public ResponseEntity<Budget> setBudget(@Valid @RequestBody BudgetDTO dto,
                                             Authentication auth) {
        String userId = authService.getUserIdByUsername(auth.getName());
        Budget budget = budgetService.setBudget(userId, dto);
        return new ResponseEntity<>(budget, HttpStatus.CREATED);
    }

    /**
     * Get budget status for current month.
     * GET /api/budgets/status
     */
    @GetMapping("/status")
    @Operation(summary = "Get budget status", description = "Get budget vs spending status for a specific month")
    public ResponseEntity<Map<String, Object>> getBudgetStatus(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year,
            Authentication auth) {
        String userId = authService.getUserIdByUsername(auth.getName());

        // Default to current month/year
        if (month == null) month = LocalDate.now().getMonthValue();
        if (year == null) year = LocalDate.now().getYear();

        Map<String, Object> status = budgetService.getBudgetStatus(userId, month, year);
        return ResponseEntity.ok(status);
    }

    /**
     * Get all budgets for the authenticated user.
     * GET /api/budgets
     */
    @GetMapping
    @Operation(summary = "List budgets", description = "Get all budgets for the user")
    public ResponseEntity<List<Budget>> getAllBudgets(Authentication auth) {
        String userId = authService.getUserIdByUsername(auth.getName());
        List<Budget> budgets = budgetService.getAllBudgets(userId);
        return ResponseEntity.ok(budgets);
    }

    /**
     * Delete a budget.
     * DELETE /api/budgets/{id}
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete budget", description = "Delete a budget by ID")
    public ResponseEntity<Map<String, String>> deleteBudget(@PathVariable String id,
                                                              Authentication auth) {
        String userId = authService.getUserIdByUsername(auth.getName());
        budgetService.deleteBudget(userId, id);
        return ResponseEntity.ok(Map.of("message", "Budget deleted successfully"));
    }
}
