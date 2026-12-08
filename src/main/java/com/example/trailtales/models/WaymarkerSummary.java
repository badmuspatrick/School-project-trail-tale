package com.example.trailtales.models;

import java.util.List;

// Waymarker data returned to frontend
public record WaymarkerSummary(
        long id,
        String name,
        String description,
        Double latitude,
        Double longitude,
        String imagePath,
        String location,
        List<StartingTrail> startingTrails
) {}