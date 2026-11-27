package com.example.trailtales.models;

/**
 * Statistics displayed for a user. (implemented later)
 *
 * <p>The source for these values will be added when the progress data is
 * persisted. Until then, this object provides the application-facing shape.</p>
 */
public record UserStats(
        int trailsCompleted
) {
}
