package com.example.trailtales.services;

import com.example.trailtales.models.TrailSession;
import com.example.trailtales.models.TrailWaymarkerProgress;
import com.example.trailtales.repositories.TrailSessionRepository;
import com.example.trailtales.repositories.WaymarkerCollectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TrailSessionService {
    private final TrailSessionRepository repository;
    private final WaymarkerCollectionRepository waymarkerCollectionRepository;

    // Get the user's current trail session
    // Used whenever a user returns to the map including after a refresh or login
    public Optional<TrailSession> getTrailSession(Long userId) {
        return repository.findTrailSession(userId);
    }

    // Start a trail if the user does not have an existing session
    public TrailSession startTrail(Long userId, Integer trailId) {
        Optional<TrailSession> existingSession = getTrailSession(userId);

        if(existingSession.isPresent()) {
            throw new IllegalStateException(
                    "You already have an active trail."
            );
        }

        if (!repository.trailHasWaymarkers(trailId)) {
            throw new IllegalArgumentException(
                    "The trail does not exist or contains no waymarkers."
            );
        }

        /* CHATGPT: I used ChatGPT here to understand race conditions, particularly the race between
        * checking for an active session and inserting one. I learned that two requests for the same user
        * can both see no active session before either reaches the insert.
        *
        * I then asked for a reference to further understand this concept:
        Reference: https://www.itechguides.com/how-to-save-an-entity-in-spring-only-if-it-does-not-exist/
        * Because the database's unique constraint only allows one insert to succeed, I translated it to the
        * same active-trail conflict above. */

        // Handle an event where two requests passing the existingSession.isPresent check
        // This can happen if someone clicks the start trail button very quickly
        try {
            repository.createTrailSession(userId, trailId);
            // The DB already prevents duplicate sessions
        } catch (DuplicateKeyException exception) {
            throw new IllegalStateException(
                    "You already have an active trail.", exception
            );
        }

        return getTrailSession(userId).orElseThrow();
    }

    // Cancel a trail session without affecting the user's collection
    public void cancelTrail(Long userId) {
        int deletedRows = repository.deleteTrailSession(userId);

        if(deletedRows == 0) {
            throw new IllegalStateException("You do not have an active trail.");
        }
    }

    // Retrieve a user's progress along a trail in the trails order
    // Including their collection status
    public List<TrailWaymarkerProgress> getTrailProgress(Long userId) {

        // Retrieve a persistent trail session
        TrailSession session = getTrailSession(userId)
                .orElseThrow(() -> new IllegalStateException(
                        "User does not have an active trail session."
                ));

        // Reusing existing collection query to find progress
        return waymarkerCollectionRepository.findTrailWaymarkersWithProgress(userId, session.trailId());
    }
}
