package com.example.trailtales.controllers;

import com.example.trailtales.models.StartTrailRequest;
import com.example.trailtales.models.TrailSession;
import com.example.trailtales.models.TrailWaymarkerProgress;
import com.example.trailtales.models.UpdateTrailSessionRequest;
import com.example.trailtales.security.TrailTalesUserDetails;
import com.example.trailtales.services.TrailSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/me/trail-session")
public class TrailSessionApiController {
    private final TrailSessionService service;

    // Retrieve the authenticated user's current session
    @GetMapping
    public ResponseEntity<TrailSession> getTrailSession(
            @AuthenticationPrincipal TrailTalesUserDetails user) {

        Long userId = user.getProfile().id();

        Optional<TrailSession> session = service.getTrailSession(userId);

        // Return a 204 No content, not an error
        if (session.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(session.get());
    }

    // Return the authenticated user's collection progress on their active trail
    @GetMapping("/waymarkers")
    public ResponseEntity<List<TrailWaymarkerProgress>> getTrailProgress(
            @AuthenticationPrincipal TrailTalesUserDetails user) {
        // Retrieve user ID from authenticated principal
        Long userId = user.getProfile().id();

        return ResponseEntity.ok(
               service.getTrailProgress(userId)
        );
    }

    // Create the trail session for an authed user
    @PostMapping
    public ResponseEntity<TrailSession> startTrail(
            @AuthenticationPrincipal TrailTalesUserDetails user,
            @RequestBody StartTrailRequest request) {

        if(request.trailId() == null || request.trailId() <= 0) {
            return ResponseEntity.badRequest().build();
        }

        Long userId = user.getProfile().id();

        TrailSession session = service.startTrail(userId, request.trailId());

        return ResponseEntity.status(HttpStatus.CREATED).body(session);
    }

    // Update the paused status of the user's trail session
    // Patch rather than Put because we modify only one property of the resource rather than the whole session
    @PatchMapping
    public ResponseEntity<TrailSession> updateTrailSession(
            @AuthenticationPrincipal TrailTalesUserDetails user,
            @RequestBody UpdateTrailSessionRequest request) {

        if(request.paused() == null) {
            return ResponseEntity.badRequest().build();
        }

        Long userId = user.getProfile().id();

        TrailSession session = service.setTrailPaused(userId, request.paused());

        return ResponseEntity.ok(session);
    }

    // Cancel a user's trail
    @DeleteMapping
    public ResponseEntity<Void> cancelTrail(
            @AuthenticationPrincipal TrailTalesUserDetails user) {
        Long userId = user.getProfile().id();

        service.cancelTrail(userId);

        return ResponseEntity.noContent().build();
    }

    // Used: https://spring.io/blog/2013/11/01/exception-handling-in-spring-mvc
    //... to discover the @ExceptionHandler method

    // TrailSessionService throws IllegalArgument and IllegalState
    // These two translate those exceptions to HTTP responses
    // If this is not done it returns a 500 for everything
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleInvalidArgument(
            IllegalArgumentException exception) {

        // 400 bad request
        return ResponseEntity.badRequest().body(exception.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleInvalidState(
            IllegalStateException exception) {

        // 409 conflict
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(exception.getMessage());
    }
}
