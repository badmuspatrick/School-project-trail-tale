package com.example.trailtales.models;

// One waymarker on a trail, and whether the current user has collected it.
// Used by the account page's waymarker grid. Deliberately has no access code, so
// codes for waymarkers the user has not found yet are never sent to the page.
public record TrailWaymarkerProgress(
        Integer id,
        String name,
        String imagePath,
        int trailOrder,
        boolean collected
) {
}
