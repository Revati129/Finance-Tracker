package com.finance.security;

import com.finance.model.User;
import com.finance.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * Custom UserDetailsService implementation.
 * Loads user details from Firebase Firestore for Spring Security authentication.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(CustomUserDetailsService.class);

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Load user by username from Firestore.
     * Returns Spring Security UserDetails with encoded password and granted authorities.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Normalize username for case-insensitive lookup
        String normalizedUsername = username != null ? username.trim().toLowerCase() : "";
        logger.debug("Loading user details for: '{}' (normalized)", normalizedUsername);

        User user = userRepository.findByUsername(normalizedUsername);
        if (user == null) {
            logger.warn("UserDetailsService: User not found: '{}'", normalizedUsername);
            throw new UsernameNotFoundException("User not found: " + normalizedUsername);
        }

        logger.debug("UserDetailsService: Found user '{}', passwordHash starts with: '{}'",
                user.getUsername(),
                user.getPassword() != null ? user.getPassword().substring(0, Math.min(10, user.getPassword().length())) : "NULL");

        // Create Spring Security user with ROLE_ prefix for hasRole() checks
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                Collections.singletonList(
                        new SimpleGrantedAuthority("ROLE_" + user.getRole())
                )
        );
    }
}
