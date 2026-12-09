package com.example.trailtales.models;

// Contains the data required to display trails in a waymarker's popup
public record StartingTrail(
        long id,
        String name,
        String imagePath,
        String location,
        long waymarkerCount
) {}