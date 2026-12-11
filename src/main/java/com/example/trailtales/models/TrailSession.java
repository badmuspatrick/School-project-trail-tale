package com.example.trailtales.models;

import java.time.LocalDateTime;

public record TrailSession(
        Long userId,
        Integer trailId,
        LocalDateTime startedAt,
        boolean paused
) {
}