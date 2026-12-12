package com.finance.repository;

import com.finance.model.Budget;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Repository for Budget CRUD operations on Firebase Firestore.
 * Collection: "budgets"
 */
@Repository
public class BudgetRepository {

    private static final Logger logger = LoggerFactory.getLogger(BudgetRepository.class);
    private static final String COLLECTION_NAME = "budgets";

    private final Firestore firestore;

    public BudgetRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    /**
     * Save a new budget to Firestore.
     * Returns the auto-generated document ID.
     */
    public String save(Budget budget) {
        try {
            ApiFuture<DocumentReference> future = firestore.collection(COLLECTION_NAME)
                    .add(budget.toMap());
            String id = future.get().getId();
            logger.info("Budget saved with ID: {}", id);
            return id;
        } catch (InterruptedException | ExecutionException e) {
            logger.error("Error saving budget: {}", e.getMessage());
            throw new RuntimeException("Failed to save budget", e);
        }
    }

    /**
     * Update an existing budget in Firestore.
     */
    public void update(String id, Budget budget) {
        try {
            firestore.collection(COLLECTION_NAME)
                    .document(id)
                    .set(budget.toMap())
                    .get();
            logger.info("Budget updated: {}", id);
        } catch (InterruptedException | ExecutionException e) {
            logger.error("Error updating budget: {}", e.getMessage());
            throw new RuntimeException("Failed to update budget", e);
        }
    }

    /**
     * Delete a budget from Firestore.
     */
    public void delete(String id) {
        try {
            firestore.collection(COLLECTION_NAME)
                    .document(id)
                    .delete()
                    .get();
            logger.info("Budget deleted: {}", id);
        } catch (InterruptedException | ExecutionException e) {
            logger.error("Error deleting budget: {}", e.getMessage());
            throw new RuntimeException("Failed to delete budget", e);
        }
    }

    /**
     * Find a budget by its document ID.
     */
    public Budget findById(String id) {
        try {
            DocumentSnapshot doc = firestore.collection(COLLECTION_NAME)
                    .document(id).get().get();
            if (doc.exists()) {
                return Budget.fromMap(doc.getData(), doc.getId());
            }
            return null;
        } catch (InterruptedException | ExecutionException e) {
            logger.error("Error finding budget: {}", e.getMessage());
            throw new RuntimeException("Failed to find budget", e);
        }
    }

    /**
     * Find a budget for a specific user, month, and year.
     * Returns null if no budget is set.
     */
    public Budget findByUserIdAndMonthAndYear(String userId, int month, int year) {
        try {
            ApiFuture<QuerySnapshot> future = firestore.collection(COLLECTION_NAME)
                    .whereEqualTo("userId", userId)
                    .whereEqualTo("month", month)
                    .whereEqualTo("year", year)
                    .limit(1)
                    .get();

            List<QueryDocumentSnapshot> documents = future.get().getDocuments();
            if (!documents.isEmpty()) {
                QueryDocumentSnapshot doc = documents.get(0);
                return Budget.fromMap(doc.getData(), doc.getId());
            }
            return null;
        } catch (InterruptedException | ExecutionException e) {
            logger.error("Error finding budget by month/year: {}", e.getMessage());
            throw new RuntimeException("Failed to find budget", e);
        }
    }

    public List<Budget> findByUserId(String userId) {
        try {
            ApiFuture<QuerySnapshot> future = firestore.collection(COLLECTION_NAME)
                    .whereEqualTo("userId", userId)
                    .get();

            List<Budget> budgets = new ArrayList<>();
            for (QueryDocumentSnapshot doc : future.get().getDocuments()) {
                budgets.add(Budget.fromMap(doc.getData(), doc.getId()));
            }
            
            budgets.sort((b1, b2) -> {
                if (b1.getYear() != b2.getYear()) {
                    return Integer.compare(b2.getYear(), b1.getYear());
                }
                return Integer.compare(b2.getMonth(), b1.getMonth());
            });
            
            return budgets;
        } catch (InterruptedException | ExecutionException e) {
            logger.error("Error finding budgets by userId: {}", e.getMessage());
            throw new RuntimeException("Failed to find budgets", e);
        }
    }
}
