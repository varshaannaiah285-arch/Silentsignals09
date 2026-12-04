package com.silentsignals.model;

/**
 * Represents a registered Silent Signals user account.
 *
 * OOPS Concept: ENCAPSULATION (private fields with input validation; passwordHash never exposed in JSON).
 */
public class User {

    private long id;
    private String fullName;
    private String email;
    private String passwordHash;

    public User(long id, String fullName, String email, String passwordHash) {
        this.id = id;
        setFullName(fullName);
        setEmail(email);
        setPasswordHash(passwordHash);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().length() < 2) {
            throw new IllegalArgumentException("Full name must be at least 2 characters.");
        }
        this.fullName = fullName.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        this.email = email.trim().toLowerCase();
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isEmpty()) {
            throw new IllegalArgumentException("Password hash cannot be empty.");
        }
        this.passwordHash = passwordHash;
    }
}
