package com.finance.repository;

import com.finance.model.Expense;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Repository for Expense CRUD operations on Firebase Firestore.
 * Collection: "expenses"
 * Supports filtering by category, date range, amount range, and pagination.
 */
@Repository
public class ExpenseRepository {

    private static final Logger logger = LoggerFactory.getLogger(ExpenseRepository.class);
    private static final String COLLECTION_NAME = "expenses";

    private final Firestore firestore;

    public ExpenseRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    /**
     * Save a new expense to Firestore.
     * Returns the auto-generated document ID.
     */
    public String save(Expense expense) {
        try {
            ApiFuture<DocumentReference> future = firestore.collection(COLLECTION_NAME)
                    .add(expense.toMap());
            String id = future.get().getId();
            logger.info("Expense saved with ID: {}", id);
            return id;
        } catch (InterruptedException | ExecutionException e) {
            logger.error("Error saving expense: {}", e.getMessage());
            throw new RuntimeException("Failed to save expense", e);
        }
    }

    /**
     * Update an existing expense in Firestore.
     */
    public void update(String id, Expense expense) {
        try {
            firestore.collection(COLLECTION_NAME)
                    .document(id)
                    .set(expense.toMap())
                    .get();
            logger.info("Expense updated: {}", id);
        } catch (InterruptedException | ExecutionException e) {
            logger.error("Error updating expense: {}", e.getMessage());
            throw new RuntimeException("Failed to update expense", e);
        }
    }

    /**
     * Delete an expense from Firestore.
     */
    public void delete(String id) {
        try {
            firestore.collection(COLLECTION_NAME)
                    .document(id)
                    .delete()
                    .get();
            logger.info("Expense deleted: {}", id);
        } catch (InterruptedException | ExecutionException e) {
            logger.error("Error deleting expense: {}", e.getMessage());
            throw new RuntimeException("Failed to delete expense", e);
        }
    }

    /**
     * Find an expense by its document ID.
     */
    public Expense findById(String id) {
        try {
            DocumentSnapshot doc = firestore.collection(COLLECTION_NAME)
                    .document(id).get().get();
            if (doc.exists()) {
                return Expense.fromMap(doc.getData(), doc.getId());
            }
            return null;
        } catch (InterruptedException | ExecutionException e) {
            logger.error("Error finding expense: {}", e.getMessage());
            throw new RuntimeException("Failed to find expense", e);
        }
    }

    private List<Expense> sortExpensesDesc(List<Expense> expenses) {
        expenses.sort((e1, e2) -> {
            if (e1.getDate() == null && e2.getDate() == null) return 0;
            if (e1.getDate() == null) return 1;
            if (e2.getDate() == null) return -1;
            return e2.getDate().compareTo(e1.getDate());
        });
        return expenses;
    }

    /**
     * Find all expenses for a specific user.
     */
    public List<Expense> findByUserId(String userId) {
        try {
            ApiFuture<QuerySnapshot> future = firestore.collection(COLLECTION_NAME)
                    .whereEqualTo("userId", userId)
                    .get();

            List<Expense> expenses = mapDocumentsToExpenses(future.get().getDocuments());
            return sortExpensesDesc(expenses);
        } catch (InterruptedException | ExecutionException e) {
            logger.error("Error finding expenses by userId: {}", e.getMessage());
            throw new RuntimeException("Failed to find expenses", e);
        }
    }

    /**
     * Find expenses for a user with pagination.
     * @param userId    User ID
     * @param page      Page number (0-indexed)
     * @param size      Number of items per page
     */
    public List<Expense> findByUserIdPaginated(String userId, int page, int size) {
        List<Expense> all = findByUserId(userId);
        int start = Math.min(page * size, all.size());
        int end = Math.min((page + 1) * size, all.size());
        return all.subList(start, end);
    }

    /**
     * Find expenses for a user filtered by category.
     */
    public List<Expense> findByUserIdAndCategory(String userId, String category) {
        List<Expense> all = findByUserId(userId);
        List<Expense> filtered = new ArrayList<>();
        for (Expense e : all) {
            if (category.equals(e.getCategory())) {
                filtered.add(e);
            }
        }
        return filtered;
    }

    /**
     * Find expenses for a user within a date range.
     * Dates should be in "YYYY-MM-DD" format (stored as strings).
     */
    public List<Expense> findByUserIdAndDateRange(String userId, String startDate, String endDate) {
        List<Expense> all = findByUserId(userId);
        List<Expense> filtered = new ArrayList<>();
        for (Expense e : all) {
            if (e.getDate() != null) {
                String dStr = e.getDate().toString();
                if (dStr.compareTo(startDate) >= 0 && dStr.compareTo(endDate) <= 0) {
                    filtered.add(e);
                }
            }
        }
        return filtered;
    }

    /**
     * Count total number of expenses for a user.
     */
    public long countByUserId(String userId) {
        return findByUserId(userId).size();
    }

    /**
     * Helper: Convert Firestore documents to Expense objects.
     */
    private List<Expense> mapDocumentsToExpenses(List<QueryDocumentSnapshot> documents) {
        List<Expense> expenses = new ArrayList<>();
        for (QueryDocumentSnapshot doc : documents) {
            expenses.add(Expense.fromMap(doc.getData(), doc.getId()));
        }
        return expenses;
    }
}
