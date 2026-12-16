package com.example.trailtales.models;

/**
 * Application-facing user data.
 *
 * <p>Password hashes are deliberately not part of this model. Authentication
 * credentials are kept in the security service and are never passed to views.</p>
 */
public record UserProfile(
        Long id,
        String username,
        UserType userType,
        UserStats stats
) {
}
