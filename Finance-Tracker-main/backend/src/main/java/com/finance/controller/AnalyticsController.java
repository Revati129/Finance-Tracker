package com.finance.controller;

import com.finance.model.Expense;
import com.finance.service.AuthService;
import com.finance.service.ExpenseService;
import com.finance.service.InsightService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for analytics and dashboard data.
 * Provides spending breakdowns, trends, and AI insights.
 */
@RestController
@RequestMapping("/api/analytics")
@Tag(name = "Analytics", description = "Analytics and AI insights APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class AnalyticsController {

    private final ExpenseService expenseService;
    private final InsightService insightService;
    private final AuthService authService;

    public AnalyticsController(ExpenseService expenseService,
                                InsightService insightService,
                                AuthService authService) {
        this.expenseService = expenseService;
        this.insightService = insightService;
        this.authService = authService;
    }

    /**
     * Get dashboard overview data.
     * GET /api/analytics/dashboard
     *
     * Returns: total spending, category breakdown, daily spending, recent transactions.
     */
    @GetMapping("/dashboard")
    @Operation(summary = "Dashboard data", description = "Get complete dashboard overview")
    public ResponseEntity<Map<String, Object>> getDashboard(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year,
            Authentication auth) {
        String userId = authService.getUserIdByUsername(auth.getName());

        if (month == null) month = LocalDate.now().getMonthValue();
        if (year == null) year = LocalDate.now().getYear();

        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("totalSpending", expenseService.getTotalSpendingForMonth(userId, month, year));
        dashboard.put("categoryBreakdown", expenseService.getCategoryBreakdown(userId, month, year));
        dashboard.put("dailySpending", expenseService.getDailySpending(userId, month, year));
        dashboard.put("recentTransactions", expenseService.getRecentTransactions(userId, 5));
        dashboard.put("month", month);
        dashboard.put("year", year);

        return ResponseEntity.ok(dashboard);
    }

    /**
     * Get monthly spending trend (last 6 months).
     * GET /api/analytics/monthly-trend
     */
    @GetMapping("/monthly-trend")
    @Operation(summary = "Monthly trend", description = "Get spending trend for the last 6 months")
    public ResponseEntity<List<Map<String, Object>>> getMonthlyTrend(Authentication auth) {
        String userId = authService.getUserIdByUsername(auth.getName());

        LocalDate now = LocalDate.now();
        List<Map<String, Object>> trend = new java.util.ArrayList<>();

        for (int i = 5; i >= 0; i--) {
            LocalDate date = now.minusMonths(i);
            int m = date.getMonthValue();
            int y = date.getYear();

            Map<String, Object> monthData = new HashMap<>();
            monthData.put("month", m);
            monthData.put("year", y);
            monthData.put("label", date.getMonth().toString().substring(0, 3) + " " + y);
            monthData.put("total", expenseService.getTotalSpendingForMonth(userId, m, y));
            trend.add(monthData);
        }

        return ResponseEntity.ok(trend);
    }

    /**
     * Get category breakdown for a specific month.
     * GET /api/analytics/categories
     */
    @GetMapping("/categories")
    @Operation(summary = "Category breakdown", description = "Get spending breakdown by category")
    public ResponseEntity<Map<String, Double>> getCategoryBreakdown(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year,
            Authentication auth) {
        String userId = authService.getUserIdByUsername(auth.getName());

        if (month == null) month = LocalDate.now().getMonthValue();
        if (year == null) year = LocalDate.now().getYear();

        return ResponseEntity.ok(expenseService.getCategoryBreakdown(userId, month, year));
    }

    /**
     * Get AI-powered spending insights.
     * GET /api/analytics/insights
     */
    @GetMapping("/insights")
    @Operation(summary = "AI Insights", description = "Get AI-powered spending analysis and suggestions")
    public ResponseEntity<Map<String, Object>> getInsights(Authentication auth) {
        String userId = authService.getUserIdByUsername(auth.getName());
        Map<String, Object> insights = insightService.generateInsights(userId);
        return ResponseEntity.ok(insights);
    }

    /**
     * Get daily spending for a specific month.
     * GET /api/analytics/daily
     */
    @GetMapping("/daily")
    @Operation(summary = "Daily spending", description = "Get daily spending breakdown")
    public ResponseEntity<Map<String, Double>> getDailySpending(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year,
            Authentication auth) {
        String userId = authService.getUserIdByUsername(auth.getName());

        if (month == null) month = LocalDate.now().getMonthValue();
        if (year == null) year = LocalDate.now().getYear();

        return ResponseEntity.ok(expenseService.getDailySpending(userId, month, year));
    }

    /**
     * Get recent transactions.
     * GET /api/analytics/recent
     */
    @GetMapping("/recent")
    @Operation(summary = "Recent transactions", description = "Get the most recent expense transactions")
    public ResponseEntity<List<Expense>> getRecentTransactions(
            @RequestParam(defaultValue = "10") int limit,
            Authentication auth) {
        String userId = authService.getUserIdByUsername(auth.getName());
        return ResponseEntity.ok(expenseService.getRecentTransactions(userId, limit));
    }
}
