package com.example.trailtales.models;

// What the server sends back (as JSON) when a child finishes every mission on a waymarker.
// pointsEarned:     bonus points added to the account this time (0 if already earned before)
// alreadyCompleted: true if this user had already finished this waymarker's missions
// totalPoints:      the user's new points total, so the page can show it straight away
// Spring turns a record into JSON automatically: https://docs.spring.io/spring-boot/reference/features/json.html
public record ChildChallengeResult(int pointsEarned, boolean alreadyCompleted, int totalPoints) {
}
