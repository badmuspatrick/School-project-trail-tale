package com.example.trailtales.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrailWaymarkerProgressTests {

    @Test
    void storesTheWaymarkerDetails() {
        TrailWaymarkerProgress waymarker = new TrailWaymarkerProgress(1, "Old Oak Tree", "oak.jpeg", 2, true);

        assertEquals(1, waymarker.id());
        assertEquals("Old Oak Tree", waymarker.name());
        assertEquals("oak.jpeg", waymarker.imagePath());
        assertEquals(2, waymarker.trailOrder());
        assertTrue(waymarker.collected());
    }

    @Test
    void waymarkerCanBeNotCollectedYet() {
        TrailWaymarkerProgress waymarker = new TrailWaymarkerProgress(2, "Duck Pond", null, 1, false);

        assertFalse(waymarker.collected());
    }
}
