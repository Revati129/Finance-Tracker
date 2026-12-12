package com.finance.service;

import com.finance.model.Expense;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI-powered insight service for analyzing spending patterns.
 * Provides overspending detection, monthly comparisons, and actionable suggestions.
 */
@Service
public class InsightService {

    private static final Logger logger = LoggerFactory.getLogger(InsightService.class);

    private final ExpenseService expenseService;
    private final BudgetService budgetService;

    public InsightService(ExpenseService expenseService, BudgetService budgetService) {
        this.expenseService = expenseService;
        this.budgetService = budgetService;
    }

    /**
     * Generate comprehensive spending insights for a user.
     * Analyzes current month spending, compares with previous month,
     * and provides actionable suggestions.
     */
    public Map<String, Object> generateInsights(String userId) {
        logger.info("Generating insights for user: {}", userId);

        LocalDate now = LocalDate.now();
        int currentMonth = now.getMonthValue();
        int currentYear = now.getYear();

        // Previous month calculation
        int prevMonth = currentMonth == 1 ? 12 : currentMonth - 1;
        int prevYear = currentMonth == 1 ? currentYear - 1 : currentYear;

        // Current month data
        double currentTotal = expenseService.getTotalSpendingForMonth(userId, currentMonth, currentYear);
        Map<String, Double> currentCategories = expenseService.getCategoryBreakdown(userId, currentMonth, currentYear);

        // Previous month data
        double prevTotal = expenseService.getTotalSpendingForMonth(userId, prevMonth, prevYear);
        Map<String, Double> prevCategories = expenseService.getCategoryBreakdown(userId, prevMonth, prevYear);

        Map<String, Object> insights = new LinkedHashMap<>();

        // ========================
        // 1. Monthly Summary
        // ========================
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("currentMonthSpending", currentTotal);
        summary.put("previousMonthSpending", prevTotal);
        summary.put("changeAmount", currentTotal - prevTotal);
        summary.put("changePercent", prevTotal > 0
                ? Math.round(((currentTotal - prevTotal) / prevTotal) * 100.0)
                : 0);
        summary.put("trend", currentTotal > prevTotal ? "INCREASING" : "DECREASING");
        insights.put("monthlySummary", summary);

        // ========================
        // 2. Category Analysis
        // ========================
        List<Map<String, Object>> categoryAnalysis = new ArrayList<>();
        Set<String> allCategories = new HashSet<>();
        allCategories.addAll(currentCategories.keySet());
        allCategories.addAll(prevCategories.keySet());

        for (String category : allCategories) {
            double current = currentCategories.getOrDefault(category, 0.0);
            double previous = prevCategories.getOrDefault(category, 0.0);
            double change = current - previous;

            Map<String, Object> catInfo = new LinkedHashMap<>();
            catInfo.put("category", category);
            catInfo.put("currentSpending", current);
            catInfo.put("previousSpending", previous);
            catInfo.put("change", change);
            catInfo.put("changePercent", previous > 0
                    ? Math.round((change / previous) * 100.0)
                    : (current > 0 ? 100 : 0));
            catInfo.put("trend", current > previous ? "UP" : "DOWN");
            categoryAnalysis.add(catInfo);
        }

        // Sort by current spending descending
        categoryAnalysis.sort((a, b) ->
                Double.compare((double) b.get("currentSpending"), (double) a.get("currentSpending")));
        insights.put("categoryAnalysis", categoryAnalysis);

        // ========================
        // 3. Overspending Detection
        // ========================
        List<String> overspendingAlerts = new ArrayList<>();
        boolean budgetExceeded = budgetService.isBudgetExceeded(userId, currentMonth, currentYear);
        if (budgetExceeded) {
            overspendingAlerts.add("⚠️ Your total spending has EXCEEDED your monthly budget!");
        }

        // Detect categories with >30% increase
        for (Map<String, Object> cat : categoryAnalysis) {
            long changePercent = (long) cat.get("changePercent");
            if (changePercent > 30 && (double) cat.get("currentSpending") > 50) {
                overspendingAlerts.add(String.format(
                        "⚠️ %s spending increased by %d%% compared to last month",
                        cat.get("category"), changePercent));
            }
        }
        insights.put("overspendingAlerts", overspendingAlerts);

        // ========================
        // 4. AI Suggestions
        // ========================
        List<String> suggestions = generateSuggestions(currentCategories, prevCategories, currentTotal, prevTotal);
        insights.put("suggestions", suggestions);

        // ========================
        // 5. Top Spending Categories
        // ========================
        List<Map<String, Object>> topCategories = categoryAnalysis.stream()
                .limit(5)
                .collect(Collectors.toList());
        insights.put("topCategories", topCategories);

        // ========================
        // 6. Spending Score (0-100)
        // ========================
        int score = calculateSpendingScore(currentTotal, prevTotal, budgetExceeded, overspendingAlerts.size());
        insights.put("spendingScore", score);
        insights.put("scoreLabel", getScoreLabel(score));

        return insights;
    }

    /**
     * Generate actionable suggestions based on spending patterns.
     */
    private List<String> generateSuggestions(Map<String, Double> current,
                                              Map<String, Double> previous,
                                              double currentTotal,
                                              double prevTotal) {
        List<String> suggestions = new ArrayList<>();

        // Overall spending suggestion
        if (currentTotal > prevTotal * 1.2) {
            suggestions.add("💡 Your spending is 20%+ higher than last month. Consider reviewing non-essential purchases.");
        }

        // Category-specific suggestions
        Map<String, String> categoryTips = Map.of(
                "Food", "🍽️ Consider meal prepping to reduce food expenses. Cooking at home can save 40-60% vs eating out.",
                "Entertainment", "🎬 Look for free entertainment options like parks, libraries, and community events.",
                "Shopping", "🛍️ Try the 48-hour rule: wait 48 hours before non-essential purchases to avoid impulse buying.",
                "Transport", "🚗 Consider carpooling, public transit, or biking to reduce transportation costs.",
                "Subscriptions", "📱 Audit your subscriptions monthly. Cancel any you haven't used in the past 30 days.",
                "Utilities", "💡 Switch to energy-efficient appliances and be mindful of electricity usage.",
                "Healthcare", "🏥 Check if generic medications are available for prescriptions to save money.",
                "Education", "📚 Look for free online courses and open-source learning resources."
        );

        for (Map.Entry<String, Double> entry : current.entrySet()) {
            String category = entry.getKey();
            double currentAmount = entry.getValue();
            double prevAmount = previous.getOrDefault(category, 0.0);

            if (currentAmount > prevAmount * 1.3 && currentAmount > 100) {
                String tip = categoryTips.getOrDefault(category,
                        "💰 Consider setting a stricter budget limit for " + category + ".");
                suggestions.add(tip);
            }
        }

        // Positive reinforcement
        if (currentTotal < prevTotal) {
            suggestions.add("🌟 Great job! You've reduced your spending compared to last month. Keep it up!");
        }

        if (suggestions.isEmpty()) {
            suggestions.add("✅ Your spending patterns look healthy! Keep maintaining your current habits.");
        }

        return suggestions;
    }

    /**
     * Calculate a spending health score (0-100).
     * 100 = excellent financial health, 0 = critical overspending.
     */
    private int calculateSpendingScore(double current, double previous,
                                        boolean budgetExceeded, int alertCount) {
        int score = 100;

        // Deduct for spending increase
        if (previous > 0) {
            double changePercent = ((current - previous) / previous) * 100;
            if (changePercent > 50) score -= 30;
            else if (changePercent > 30) score -= 20;
            else if (changePercent > 10) score -= 10;
            else if (changePercent < -10) score += 5; // Bonus for reduction
        }

        // Deduct for budget exceeded
        if (budgetExceeded) score -= 25;

        // Deduct for each alert
        score -= alertCount * 5;

        return Math.max(0, Math.min(100, score));
    }

    /**
     * Get a human-readable label for the spending score.
     */
    private String getScoreLabel(int score) {
        if (score >= 90) return "Excellent";
        if (score >= 75) return "Good";
        if (score >= 60) return "Fair";
        if (score >= 40) return "Needs Attention";
        return "Critical";
    }
}
