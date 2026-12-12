package com.finance.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

/**
 * DTO for budget creation and update requests.
 */
public class BudgetDTO {

    private String id;

    @NotNull(message = "Month is required")
    private Integer month;

    @NotNull(message = "Year is required")
    private Integer year;

    @NotNull(message = "Budget amount is required")
    @Min(value = 0, message = "Budget amount must be positive")
    private Double budgetAmount;

    private Map<String, Double> categoryLimits;

    // ========================
    // Constructors
    // ========================

    public BudgetDTO() {}

    public BudgetDTO(Integer month, Integer year, Double budgetAmount) {
        this.month = month;
        this.year = year;
        this.budgetAmount = budgetAmount;
    }

    // ========================
    // Getters and Setters
    // ========================

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Integer getMonth() { return month; }
    public void setMonth(Integer month) { this.month = month; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public Double getBudgetAmount() { return budgetAmount; }
    public void setBudgetAmount(Double budgetAmount) { this.budgetAmount = budgetAmount; }

    public Map<String, Double> getCategoryLimits() { return categoryLimits; }
    public void setCategoryLimits(Map<String, Double> categoryLimits) { this.categoryLimits = categoryLimits; }
}
