package com.example.trailtales.services;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

// Shares username and password validation between public signup and admin registration
public class AccountCredentialValidator {
    static final String USERNAME_TAKEN = "Username is already taken, try a different variation.";

    // Returns errors using the username lookup
    static List<String> validate(
            String username,
            String password,
            String confirmPassword,
            Predicate<String> usernameExists
    ) {
        List<String> errors = new ArrayList<>();

        // Check username and password format before querying
        if (username == null || username.isBlank()) {
            errors.add("Username is required");
        } else if (username.length() < 3 || username.length() > 40) {
            errors.add("Username must be between 3 and 40 characters.");
        } else if (usernameExists.test(username)) {
            errors.add(USERNAME_TAKEN);
        }

        if (password == null || password.isBlank()) {
            errors.add("Password is required.");
        } else if (password.length() < 8) {
            errors.add("Password is too simple, use more than 8 characters.");
        }

        if (password == null || !password.equals(confirmPassword)) {
            errors.add("Passwords do not match.");
        }

        return errors;
    }
}
