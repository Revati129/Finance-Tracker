package com.finance.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Expense model representing a single financial transaction.
 * Stored in Firestore 'expenses' collection.
 */
public class Expense {

    private String id;
    private String userId;
    private String title;
    private double amount;
    private String category;
    private LocalDate date;
    private String notes;
    private boolean recurring;
    private LocalDateTime createdAt;

    // ========================
    // Constructors
    // ========================

    public Expense() {
        this.createdAt = LocalDateTime.now();
        this.recurring = false;
    }

    public Expense(String userId, String title, double amount, String category, LocalDate date) {
        this();
        this.userId = userId;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    // ========================
    // Firestore Conversion
    // ========================

    /**
     * Convert Expense object to a Map for Firestore storage.
     */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("userId", userId);
        map.put("title", title);
        map.put("amount", amount);
        map.put("category", category);
        map.put("date", date != null ? date.toString() : null);
        map.put("notes", notes);
        map.put("recurring", recurring);
        map.put("createdAt", createdAt != null ? createdAt.toString() : LocalDateTime.now().toString());
        return map;
    }

    /**
     * Create an Expense object from a Firestore document map.
     */
    public static Expense fromMap(Map<String, Object> map, String id) {
        Expense expense = new Expense();
        expense.setId(id);
        expense.setUserId((String) map.get("userId"));
        expense.setTitle((String) map.get("title"));

        // Handle amount - Firestore may return Long or Double
        Object amountObj = map.get("amount");
        if (amountObj instanceof Number) {
            expense.setAmount(((Number) amountObj).doubleValue());
        }

        expense.setCategory((String) map.get("category"));

        String dateStr = (String) map.get("date");
        if (dateStr != null) {
            expense.setDate(LocalDate.parse(dateStr));
        }

        expense.setNotes((String) map.get("notes"));

        Object recurringObj = map.get("recurring");
        if (recurringObj instanceof Boolean) {
            expense.setRecurring((Boolean) recurringObj);
        }

        String createdAtStr = (String) map.get("createdAt");
        if (createdAtStr != null) {
            expense.setCreatedAt(LocalDateTime.parse(createdAtStr));
        }
        return expense;
    }

    // ========================
    // Getters and Setters
    // ========================

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public boolean isRecurring() { return recurring; }
    public void setRecurring(boolean recurring) { this.recurring = recurring; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
