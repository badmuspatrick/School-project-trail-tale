package com.example.trailtales.controllers;

import com.example.trailtales.models.ChildChallengeResult;
import com.example.trailtales.models.UserProfile;
import com.example.trailtales.models.UserStats;
import com.example.trailtales.models.UserType;
import com.example.trailtales.security.TrailTalesUserDetails;
import com.example.trailtales.services.ChildChallengeService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// Mockito tests for ChildChallengeController: checks the HTTP status codes it sends back.
class ChildChallengeControllerTests {

    private final ChildChallengeService service = mock(ChildChallengeService.class);
    private final ChildChallengeController controller = new ChildChallengeController(service);

    // A logged-in user with id 2, built the same way as in WaymarkerControllerTests
    private TrailTalesUserDetails loggedInUser() {
        UserProfile profile = new UserProfile(2L, "testchild", UserType.CHILD, new UserStats(0));
        return new TrailTalesUserDetails(profile, "password", true, new String[]{"USER"});
    }

    @Test
    void finishedChallengeReturnsOkWithThePoints() {
        ChildChallengeResult result = new ChildChallengeResult(10, false, 40);
        when(service.completeChallenge(2L, "ABC123")).thenReturn(result);

        ResponseEntity<?> response = controller.completeChallenge("ABC123", loggedInUser());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(result, response.getBody());
    }

    @Test
    void unknownCodeReturnsNotFound() {
        when(service.completeChallenge(2L, "NOPE")).thenThrow(new IllegalArgumentException("not found"));

        ResponseEntity<?> response = controller.completeChallenge("NOPE", loggedInUser());

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void notScannedReturnsForbidden() {
        when(service.completeChallenge(2L, "ABC123")).thenThrow(new IllegalStateException("scan first"));

        ResponseEntity<?> response = controller.completeChallenge("ABC123", loggedInUser());

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }
}
