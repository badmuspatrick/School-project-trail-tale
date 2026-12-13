package com.example.trailtales.models;

// Used to keep the relationship retrieved from the DB so that WaymarkerMapService
//... can group starting trails by waymarker ID
public record StartingTrailAssociation(
        long waymarkerId,
        StartingTrail trail
) {}