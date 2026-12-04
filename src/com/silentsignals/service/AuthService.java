package com.silentsignals.service;

import com.silentsignals.db.UserRepository;
import com.silentsignals.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

/**
 * Handles user registration, login, logout, BCrypt password hashing,
 * input validation, and cryptographically random session management.
 */
public class AuthService {

    public static final String SESSION_COOKIE_NAME = "ss_session";
    private static final Duration SESSION_TTL = Duration.ofDays(7);

    private final UserRepository userRepository;
    private final SecureRandom secureRandom = new SecureRandom();
    private final String sessionPepper;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
        String envSecret = System.getenv("SILENT_SIGNALS_SESSION_SECRET");
        if (envSecret != null && !envSecret.trim().isEmpty()) {
            this.sessionPepper = envSecret.trim();
        } else {
            byte[] randomBytes = new byte[32];
            secureRandom.nextBytes(randomBytes);
            this.sessionPepper = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        }
    }

    public AuthResult register(String fullName, String email, String password) throws SQLException {
        validateRegistrationInput(fullName, email, password);

        String normalizedEmail = email.trim().toLowerCase();
        if (userRepository.findUserByEmail(normalizedEmail).isPresent()) {
            throw new IllegalStateException("An account with this email already exists.");
        }

        String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt(12));
        User user = userRepository.createUser(fullName.trim(), normalizedEmail, passwordHash);
        String rawToken = issueSession(user.getId());
        return new AuthResult(user, rawToken);
    }

    public AuthResult login(String email, String password) throws SQLException {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Please enter both email and password.");
        }

        Optional<User> found = userRepository.findUserByEmail(email.trim().toLowerCase());
        if (found.isEmpty() || !BCrypt.checkpw(password, found.get().getPasswordHash())) {
            throw new SecurityException("Invalid email or password.");
        }

        User user = found.get();
        String rawToken = issueSession(user.getId());
        return new AuthResult(user, rawToken);
    }

    public void changePassword(long userId, String currentPassword, String newPassword) throws SQLException {
        if (currentPassword == null || currentPassword.isEmpty()) {
            throw new IllegalArgumentException("Please enter your current password.");
        }
        validatePasswordStrength(newPassword);

        User user = userRepository.findUserById(userId)
                .orElseThrow(() -> new SecurityException("User account not found."));
        if (!BCrypt.checkpw(currentPassword, user.getPasswordHash())) {
            throw new SecurityException("Current password is incorrect.");
        }

        String updatedHash = BCrypt.hashpw(newPassword, BCrypt.gensalt(12));
        userRepository.updatePasswordHash(userId, updatedHash);
    }

    public Optional<User> authenticateToken(String rawToken) throws SQLException {
        if (rawToken == null || rawToken.trim().isEmpty()) {
            return Optional.empty();
        }
        return userRepository.findUserBySessionTokenHash(hashToken(rawToken));
    }

    public void logout(String rawToken) throws SQLException {
        if (rawToken != null && !rawToken.trim().isEmpty()) {
            userRepository.deleteSession(hashToken(rawToken));
        }
    }

    private String issueSession(long userId) throws SQLException {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        userRepository.createSession(hashToken(rawToken), userId, Instant.now().plus(SESSION_TTL));
        return rawToken;
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest((rawToken + ":" + sessionPepper).getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }

    private void validateRegistrationInput(String fullName, String email, String password) {
        if (fullName == null || fullName.trim().length() < 2) {
            throw new IllegalArgumentException("Full name must be at least 2 characters.");
        }
        if (email == null || !email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        validatePasswordStrength(password);
    }

    private void validatePasswordStrength(String password) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters long.");
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);
            if (Character.isLetter(ch)) hasLetter = true;
            if (Character.isDigit(ch)) hasDigit = true;
        }
        if (!hasLetter || !hasDigit) {
            throw new IllegalArgumentException("Password must include at least one letter and one number.");
        }
    }

    public static final class AuthResult {
        private final User user;
        private final String sessionToken;

        public AuthResult(User user, String sessionToken) {
            this.user = user;
            this.sessionToken = sessionToken;
        }

        public User getUser() {
            return user;
        }

        public String getSessionToken() {
            return sessionToken;
        }
    }
}
