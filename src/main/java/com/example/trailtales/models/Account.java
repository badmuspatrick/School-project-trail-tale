package com.example.trailtales.models;

// NOT new code. Moved from DatabaseUserDetailsService

// Holds account data before building authenticated principal
public record Account(
        UserProfile profile,
        String password,
        boolean enabled,
        boolean mustChangePassword
) {
}