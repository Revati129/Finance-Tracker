package com.finance.repository;

import com.finance.model.User;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

/**
 * Repository for User CRUD operations on Firebase Firestore.
 * Collection: "users"
 *
 * IMPORTANT: All username/email lookups are case-insensitive.
 * Usernames and emails are stored in lowercase in Firestore.
 */
@Repository
public class UserRepository {

    private static final Logger logger = LoggerFactory.getLogger(UserRepository.class);
    private static final String COLLECTION_NAME = "users";

    private final Firestore firestore;

    public UserRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    /**
     * Save a new user to Firestore.
     * Returns the auto-generated document ID.
     * Logs the stored data (excluding password) for debugging.
     */
    public String save(User user) {
        try {
            Map<String, Object> data = user.toMap();

            // Debug: log what we're about to save (mask the password)
            logger.info("FIRESTORE SAVE: username='{}', email='{}', passwordHash starts with='{}', role='{}'",
                    data.get("username"),
                    data.get("email"),
                    data.get("password") != null ? ((String) data.get("password")).substring(0, Math.min(10, ((String) data.get("password")).length())) : "NULL",
                    data.get("role"));

            ApiFuture<DocumentReference> future = firestore.collection(COLLECTION_NAME).add(data);
            String id = future.get().getId();
            logger.info("FIRESTORE SAVE SUCCESS: User saved with ID: {}", id);

            // VERIFICATION: immediately read back to confirm data integrity
            DocumentSnapshot savedDoc = firestore.collection(COLLECTION_NAME).document(id).get().get();
            if (savedDoc.exists()) {
                String savedPassword = (String) savedDoc.getData().get("password");
                String originalPassword = (String) data.get("password");
                boolean hashMatch = originalPassword != null && originalPassword.equals(savedPassword);
                logger.info("FIRESTORE VERIFY: Saved hash matches original: {} (savedHash starts with: {})",
                        hashMatch,
                        savedPassword != null ? savedPassword.substring(0, Math.min(10, savedPassword.length())) : "NULL");
                if (!hashMatch) {
                    logger.error("FIRESTORE CRITICAL: Password hash was CORRUPTED during save! " +
                            "Original: {} | Saved: {}", originalPassword, savedPassword);
                }
            }

            return id;
        } catch (InterruptedException | ExecutionException e) {
            logger.error("Error saving user: {}", e.getMessage());
            throw new RuntimeException("Failed to save user", e);
        }
    }

    /**
     * Find a user by their username (case-insensitive).
     * Returns null if not found.
     */
    public User findByUsername(String username) {
        try {
            // Normalize to lowercase for case-insensitive search
            String normalizedUsername = username != null ? username.trim().toLowerCase() : "";
            logger.debug("FIRESTORE QUERY: findByUsername('{}') [normalized]", normalizedUsername);

            ApiFuture<QuerySnapshot> future = firestore.collection(COLLECTION_NAME)
                    .whereEqualTo("username", normalizedUsername)
                    .limit(1)
                    .get();

            List<QueryDocumentSnapshot> documents = future.get().getDocuments();
            if (!documents.isEmpty()) {
                QueryDocumentSnapshot doc = documents.get(0);
                User user = User.fromMap(doc.getData(), doc.getId());
                logger.debug("FIRESTORE QUERY: Found user by username '{}' - id='{}', email='{}', passwordHash starts with='{}'",
                        normalizedUsername,
                        user.getId(),
                        user.getEmail(),
                        user.getPassword() != null ? user.getPassword().substring(0, Math.min(10, user.getPassword().length())) : "NULL");
                return user;
            }
            logger.debug("FIRESTORE QUERY: No user found with username '{}'", normalizedUsername);
            return null;
        } catch (InterruptedException | ExecutionException e) {
            logger.error("Error finding user by username: {}", e.getMessage());
            throw new RuntimeException("Failed to find user", e);
        }
    }

    /**
     * Find a user by their email (case-insensitive).
     * Returns null if not found.
     */
    public User findByEmail(String email) {
        try {
            // Normalize to lowercase for case-insensitive search
            String normalizedEmail = email != null ? email.trim().toLowerCase() : "";
            logger.debug("FIRESTORE QUERY: findByEmail('{}') [normalized]", normalizedEmail);

            ApiFuture<QuerySnapshot> future = firestore.collection(COLLECTION_NAME)
                    .whereEqualTo("email", normalizedEmail)
                    .limit(1)
                    .get();

            List<QueryDocumentSnapshot> documents = future.get().getDocuments();
            if (!documents.isEmpty()) {
                QueryDocumentSnapshot doc = documents.get(0);
                User user = User.fromMap(doc.getData(), doc.getId());
                logger.debug("FIRESTORE QUERY: Found user by email '{}' - id='{}', username='{}'",
                        normalizedEmail, user.getId(), user.getUsername());
                return user;
            }
            logger.debug("FIRESTORE QUERY: No user found with email '{}'", normalizedEmail);
            return null;
        } catch (InterruptedException | ExecutionException e) {
            logger.error("Error finding user by email: {}", e.getMessage());
            throw new RuntimeException("Failed to find user", e);
        }
    }

    /**
     * Find a user by their Firestore document ID.
     */
    public User findById(String id) {
        try {
            DocumentSnapshot doc = firestore.collection(COLLECTION_NAME)
                    .document(id).get().get();
            if (doc.exists()) {
                return User.fromMap(doc.getData(), doc.getId());
            }
            return null;
        } catch (InterruptedException | ExecutionException e) {
            logger.error("Error finding user by ID: {}", e.getMessage());
            throw new RuntimeException("Failed to find user", e);
        }
    }

    /**
     * Update a user's refresh token in Firestore.
     * Setting to null effectively invalidates the token (used during logout).
     */
    public void updateRefreshToken(String userId, String refreshToken) {
        try {
            firestore.collection(COLLECTION_NAME)
                    .document(userId)
                    .update("refreshToken", refreshToken)
                    .get();
            logger.debug("Refresh token {} for user: {}",
                    refreshToken != null ? "updated" : "cleared (logout)", userId);
        } catch (InterruptedException | ExecutionException e) {
            logger.error("Error updating refresh token: {}", e.getMessage());
            throw new RuntimeException("Failed to update refresh token", e);
        }
    }

    /**
     * Check if a username already exists (case-insensitive).
     */
    public boolean existsByUsername(String username) {
        return findByUsername(username) != null;
    }

    /**
     * Check if an email already exists (case-insensitive).
     */
    public boolean existsByEmail(String email) {
        return findByEmail(email) != null;
    }
}
