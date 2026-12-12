package com.finance.service;

import com.finance.dto.AuthRequest;
import com.finance.dto.AuthResponse;
import com.finance.exception.CustomException;
import com.finance.model.User;
import com.finance.repository.UserRepository;
import com.finance.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Authentication service handling user registration, login, logout, and token refresh.
 * Passwords are hashed with BCrypt before storage in Firestore.
 *
 * KEY DESIGN DECISIONS:
 * - Usernames are stored and compared in lowercase to prevent case-sensitivity issues.
 * - Login supports both username and email lookup.
 * - Debug logging traces every step of password encoding/matching.
 */
@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Register a new user.
     * Validates unique username and email, hashes password with BCrypt, saves to Firestore.
     */
    public AuthResponse register(AuthRequest request) {
        // Normalize inputs - lowercase username and email to prevent case issues
        String username = request.getUsername() != null ? request.getUsername().trim().toLowerCase() : "";
        String email = request.getEmail() != null ? request.getEmail().trim().toLowerCase() : "";
        String rawPassword = request.getPassword();

        logger.info("=== REGISTER START === username='{}', email='{}'", username, email);

        if (username.isEmpty()) {
            throw new CustomException("Username is required", HttpStatus.BAD_REQUEST);
        }
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new CustomException("Password is required", HttpStatus.BAD_REQUEST);
        }

        // Check if username already exists
        if (userRepository.existsByUsername(username)) {
            logger.warn("REGISTER FAILED: Username '{}' already exists", username);
            throw new CustomException("Username already exists", HttpStatus.CONFLICT);
        }

        // Check if email already exists (if provided)
        if (!email.isEmpty()) {
            if (userRepository.existsByEmail(email)) {
                logger.warn("REGISTER FAILED: Email '{}' already registered", email);
                throw new CustomException("Email already registered", HttpStatus.CONFLICT);
            }
        }

        // Hash password with BCrypt
        logger.debug("REGISTER: Encoding password for '{}' (raw password length: {})", username, rawPassword.length());
        String hashedPassword = passwordEncoder.encode(rawPassword);
        logger.debug("REGISTER: Password encoded for '{}'. Hash: {}", username, hashedPassword);

        // VERIFICATION: immediately verify the hash works before saving
        boolean verifyBeforeSave = passwordEncoder.matches(rawPassword, hashedPassword);
        logger.info("REGISTER: Pre-save BCrypt verification for '{}': {}", username, verifyBeforeSave);
        if (!verifyBeforeSave) {
            logger.error("REGISTER CRITICAL: BCrypt encode/verify mismatch BEFORE save! This should never happen.");
            throw new CustomException("Internal error during registration", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        // Create and save user with hashed password
        User user = new User(username, email, hashedPassword);
        String userId = userRepository.save(user);
        user.setId(userId);

        // POST-SAVE VERIFICATION: fetch back from Firestore and verify password hash was stored correctly
        User savedUser = userRepository.findByUsername(username);
        if (savedUser != null) {
            logger.info("REGISTER: Post-save verification - stored hash: {}", savedUser.getPassword());
            boolean postSaveVerify = passwordEncoder.matches(rawPassword, savedUser.getPassword());
            logger.info("REGISTER: Post-save BCrypt verification for '{}': {}", username, postSaveVerify);
            if (!postSaveVerify) {
                logger.error("REGISTER CRITICAL: Password hash was CORRUPTED during Firestore save! " +
                        "Original hash: {} | Stored hash: {}", hashedPassword, savedUser.getPassword());
            }
        } else {
            logger.error("REGISTER: Could not fetch user '{}' back from Firestore after save!", username);
        }

        // Generate JWT tokens
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
        String refreshToken = jwtUtil.generateRefreshToken(user.getUsername());

        // Store refresh token in Firestore
        userRepository.updateRefreshToken(userId, refreshToken);

        logger.info("=== REGISTER SUCCESS === username='{}', id='{}'", username, userId);
        return new AuthResponse(token, refreshToken, user.getUsername(), user.getRole());
    }

    /**
     * Authenticate a user with username (or email) and password.
     * Returns JWT access and refresh tokens on success.
     *
     * Login supports both username and email:
     * - First tries to find user by username
     * - If not found, tries to find by email
     * Both lookups are case-insensitive.
     */
    public AuthResponse login(AuthRequest request) {
        // Normalize the input - could be username or email
        String inputIdentifier = request.getUsername() != null ? request.getUsername().trim().toLowerCase() : "";
        String rawPassword = request.getPassword();

        logger.info("=== LOGIN START === identifier='{}'", inputIdentifier);

        if (inputIdentifier.isEmpty()) {
            throw new CustomException("Username or email is required", HttpStatus.BAD_REQUEST);
        }
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new CustomException("Password is required", HttpStatus.BAD_REQUEST);
        }

        // Step 1: Find user - try by username first, then by email
        User user = userRepository.findByUsername(inputIdentifier);
        if (user == null) {
            logger.debug("LOGIN: No user found by username '{}', trying email lookup...", inputIdentifier);
            user = userRepository.findByEmail(inputIdentifier);
        }

        if (user == null) {
            logger.warn("LOGIN FAILED: No user found with username or email '{}'. " +
                    "Check: is the username spelled correctly? Was it registered with different casing?",
                    inputIdentifier);
            throw new CustomException("Invalid username or password", HttpStatus.UNAUTHORIZED);
        }

        logger.info("LOGIN: User found - id='{}', username='{}', email='{}'",
                user.getId(), user.getUsername(), user.getEmail());

        // Step 2: Get stored password hash
        String storedHash = user.getPassword();
        logger.debug("LOGIN: Stored password hash for '{}': {}", user.getUsername(), storedHash);
        logger.debug("LOGIN: Raw password length: {}", rawPassword.length());

        // Step 3: Validate stored hash
        if (storedHash == null || storedHash.isEmpty()) {
            logger.error("LOGIN FAILED: Stored password hash is NULL or EMPTY for user '{}' (id: {}). " +
                    "The password was not saved correctly during registration.", user.getUsername(), user.getId());
            throw new CustomException("Invalid username or password", HttpStatus.UNAUTHORIZED);
        }

        // Step 4: Check if stored password is actually a BCrypt hash
        if (!storedHash.startsWith("$2")) {
            logger.error("LOGIN FAILED: Stored password is NOT a BCrypt hash for user '{}'. " +
                    "Value starts with: '{}'. It appears to be plain text or corrupted. " +
                    "The password was likely saved without encoding during registration.",
                    user.getUsername(),
                    storedHash.substring(0, Math.min(5, storedHash.length())));
            throw new CustomException("Invalid username or password", HttpStatus.UNAUTHORIZED);
        }

        // Step 5: Verify password using BCrypt matches(rawPassword, encodedPassword)
        logger.debug("LOGIN: Calling passwordEncoder.matches(rawPassword, storedHash) for '{}'", user.getUsername());
        boolean passwordMatch = passwordEncoder.matches(rawPassword, storedHash);
        logger.info("LOGIN: BCrypt password match result for '{}': {}", user.getUsername(), passwordMatch);

        if (!passwordMatch) {
            logger.warn("LOGIN FAILED: Password mismatch for user '{}' (id: {}). " +
                    "The entered password does not match the stored BCrypt hash. " +
                    "Raw password length: {}, Stored hash: {}",
                    user.getUsername(), user.getId(), rawPassword.length(), storedHash);
            throw new CustomException("Invalid username or password", HttpStatus.UNAUTHORIZED);
        }

        // Step 6: Generate JWT tokens (only after successful password match)
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
        String refreshToken = jwtUtil.generateRefreshToken(user.getUsername());

        // Step 7: Update refresh token in Firestore
        userRepository.updateRefreshToken(user.getId(), refreshToken);

        logger.info("=== LOGIN SUCCESS === username='{}'", user.getUsername());
        return new AuthResponse(token, refreshToken, user.getUsername(), user.getRole());
    }

    /**
     * Logout a user by invalidating their refresh token.
     * This prevents the refresh token from being used to generate new access tokens.
     */
    public void logout(String username) {
        logger.info("=== LOGOUT === username='{}'", username);

        if (username == null || username.trim().isEmpty()) {
            logger.warn("LOGOUT: No username provided, skipping server-side logout");
            return;
        }

        User user = userRepository.findByUsername(username.trim().toLowerCase());
        if (user != null) {
            // Clear the refresh token so it can't be reused
            userRepository.updateRefreshToken(user.getId(), null);
            logger.info("LOGOUT SUCCESS: Refresh token cleared for user '{}'", username);
        } else {
            logger.warn("LOGOUT: User '{}' not found in Firestore", username);
        }
    }

    /**
     * Refresh an expired access token using a valid refresh token.
     */
    public AuthResponse refreshToken(String refreshToken) {
        logger.info("=== REFRESH TOKEN ===");

        if (refreshToken == null || refreshToken.isEmpty()) {
            throw new CustomException("Refresh token is required", HttpStatus.BAD_REQUEST);
        }

        if (!jwtUtil.isTokenValid(refreshToken)) {
            logger.warn("REFRESH FAILED: Token is invalid or expired");
            throw new CustomException("Invalid or expired refresh token", HttpStatus.UNAUTHORIZED);
        }

        String username = jwtUtil.extractUsername(refreshToken);
        User user = userRepository.findByUsername(username);

        if (user == null) {
            logger.warn("REFRESH FAILED: User '{}' not found", username);
            throw new CustomException("User not found", HttpStatus.NOT_FOUND);
        }

        // Verify the refresh token matches what's stored
        if (user.getRefreshToken() == null || !refreshToken.equals(user.getRefreshToken())) {
            logger.warn("REFRESH FAILED: Token mismatch for user '{}'. " +
                    "This may happen after logout (token was invalidated).", username);
            throw new CustomException("Refresh token mismatch - please log in again", HttpStatus.UNAUTHORIZED);
        }

        // Generate new tokens
        String newToken = jwtUtil.generateToken(user.getUsername(), user.getRole());
        String newRefreshToken = jwtUtil.generateRefreshToken(user.getUsername());

        // Update stored refresh token
        userRepository.updateRefreshToken(user.getId(), newRefreshToken);

        logger.info("REFRESH SUCCESS: New tokens generated for '{}'", username);
        return new AuthResponse(newToken, newRefreshToken, user.getUsername(), user.getRole());
    }

    /**
     * Get user ID from username.
     * Used internally by other services to associate data with users.
     */
    public String getUserIdByUsername(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new CustomException("User not found", HttpStatus.NOT_FOUND);
        }
        return user.getId();
    }
}
