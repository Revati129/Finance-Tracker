package com.finance.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Budget model representing a monthly budget for a user.
 * Stored in Firestore 'budgets' collection.
 */
public class Budget {

    private String id;
    private String userId;
    private int month;   // 1-12
    private int year;    // e.g., 2024
    private double budgetAmount;
    private Map<String, Double> categoryLimits; // e.g., {"Food": 500.0, "Entertainment": 200.0}
    private LocalDateTime createdAt;

    // ========================
    // Constructors
    // ========================

    public Budget() {
        this.createdAt = LocalDateTime.now();
        this.categoryLimits = new HashMap<>();
    }

    public Budget(String userId, int month, int year, double budgetAmount) {
        this();
        this.userId = userId;
        this.month = month;
        this.year = year;
        this.budgetAmount = budgetAmount;
    }

    // ========================
    // Firestore Conversion
    // ========================

    /**
     * Convert Budget object to a Map for Firestore storage.
     */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("userId", userId);
        map.put("month", month);
        map.put("year", year);
        map.put("budgetAmount", budgetAmount);
        map.put("categoryLimits", categoryLimits);
        map.put("createdAt", createdAt != null ? createdAt.toString() : LocalDateTime.now().toString());
        return map;
    }

    /**
     * Create a Budget object from a Firestore document map.
     */
    @SuppressWarnings("unchecked")
    public static Budget fromMap(Map<String, Object> map, String id) {
        Budget budget = new Budget();
        budget.setId(id);
        budget.setUserId((String) map.get("userId"));

        Object monthObj = map.get("month");
        if (monthObj instanceof Number) {
            budget.setMonth(((Number) monthObj).intValue());
        }

        Object yearObj = map.get("year");
        if (yearObj instanceof Number) {
            budget.setYear(((Number) yearObj).intValue());
        }

        Object budgetAmountObj = map.get("budgetAmount");
        if (budgetAmountObj instanceof Number) {
            budget.setBudgetAmount(((Number) budgetAmountObj).doubleValue());
        }

        Object categoryLimitsObj = map.get("categoryLimits");
        if (categoryLimitsObj instanceof Map) {
            Map<String, Object> rawLimits = (Map<String, Object>) categoryLimitsObj;
            Map<String, Double> limits = new HashMap<>();
            rawLimits.forEach((key, value) -> {
                if (value instanceof Number) {
                    limits.put(key, ((Number) value).doubleValue());
                }
            });
            budget.setCategoryLimits(limits);
        }

        String createdAtStr = (String) map.get("createdAt");
        if (createdAtStr != null) {
            budget.setCreatedAt(LocalDateTime.parse(createdAtStr));
        }
        return budget;
    }

    // ========================
    // Getters and Setters
    // ========================

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public double getBudgetAmount() { return budgetAmount; }
    public void setBudgetAmount(double budgetAmount) { this.budgetAmount = budgetAmount; }

    public Map<String, Double> getCategoryLimits() { return categoryLimits; }
    public void setCategoryLimits(Map<String, Double> categoryLimits) { this.categoryLimits = categoryLimits; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
