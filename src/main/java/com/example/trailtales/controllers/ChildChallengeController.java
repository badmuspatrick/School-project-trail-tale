package com.example.trailtales.controllers;

import com.example.trailtales.models.ChildChallengeResult;
import com.example.trailtales.security.TrailTalesUserDetails;
import com.example.trailtales.services.ChildChallengeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// Called by waymarker-child-game.js when a child finishes the last mission.
// It lives under /account/** so SecurityConfig only lets logged-in users reach it.
// ResponseEntity lets us choose the HTTP status code:
// https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/responseentity.html
@RestController
@RequiredArgsConstructor
public class ChildChallengeController {

    private final ChildChallengeService childChallengeService;

    @PostMapping("/account/child-challenges")
    public ResponseEntity<?> completeChallenge(@RequestParam String accessCode,
                                               @AuthenticationPrincipal TrailTalesUserDetails currentUser) {
        try {
            ChildChallengeResult result = childChallengeService.completeChallenge(currentUser.getProfile().id(), accessCode);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException exception) {
            // 404: the access code does not match a waymarker
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", exception.getMessage()));
        } catch (IllegalStateException exception) {
            // 403: the user has not scanned (collected) this waymarker
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", exception.getMessage()));
        }
    }
}
