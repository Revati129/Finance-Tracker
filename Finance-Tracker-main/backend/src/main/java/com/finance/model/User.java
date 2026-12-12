package com.finance.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * User model representing a registered user in the system.
 * Stored in Firestore 'users' collection.
 */
public class User {

    private String id;
    private String username;
    private String email;
    private String password; // BCrypt hashed
    private String role; // USER or ADMIN
    private String refreshToken;
    private LocalDateTime createdAt;

    // ========================
    // Constructors
    // ========================

    public User() {
        this.createdAt = LocalDateTime.now();
        this.role = "USER";
    }

    public User(String username, String email, String password) {
        this();
        this.username = username != null ? username.trim().toLowerCase() : "";
        this.email = email != null ? email.trim().toLowerCase() : "";
        this.password = password;
    }

    // ========================
    // Firestore Conversion
    // ========================

    /**
     * Convert User object to a Map for Firestore storage.
     */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("username", username);
        map.put("email", email);
        map.put("password", password);
        map.put("role", role);
        map.put("refreshToken", refreshToken);
        map.put("createdAt", createdAt != null ? createdAt.toString() : LocalDateTime.now().toString());
        return map;
    }

    /**
     * Create a User object from a Firestore document map.
     */
    public static User fromMap(Map<String, Object> map, String id) {
        User user = new User();
        user.setId(id);
        user.setUsername((String) map.get("username"));
        user.setEmail((String) map.get("email"));
        user.setPassword((String) map.get("password"));
        user.setRole((String) map.getOrDefault("role", "USER"));
        user.setRefreshToken((String) map.get("refreshToken"));
        String createdAtStr = (String) map.get("createdAt");
        if (createdAtStr != null) {
            user.setCreatedAt(LocalDateTime.parse(createdAtStr));
        }
        return user;
    }

    // ========================
    // Getters and Setters
    // ========================

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getRefreshToken() { return refreshToken; }
    public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
