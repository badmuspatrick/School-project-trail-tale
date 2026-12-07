package com.example.trailtales.models;

import org.junit.jupiter.api.Test;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrailWaymarkerProgressTests {

    @Test
    void storesAllWaymarkerDetails() {
        TrailWaymarkerProgress waymarker =
                new TrailWaymarkerProgress(1, "Old Oak Tree", "/assets/waymarkers/old-oak-tree.jpeg", 2, true);

        assertEquals(1, waymarker.id());
        assertEquals("Old Oak Tree", waymarker.name());
        assertEquals("/assets/waymarkers/old-oak-tree.jpeg", waymarker.imagePath());
        assertEquals(2, waymarker.trailOrder());
        assertTrue(waymarker.collected());
    }

    @Test
    void waymarkerNotCollectedYet() {
        TrailWaymarkerProgress waymarker = new TrailWaymarkerProgress(3, "Stone Bridge", null, 3, false);

        assertFalse(waymarker.collected());
    }

    @Test
    void waymarkerWithoutAnImageHasNullImagePath() {
        TrailWaymarkerProgress waymarker = new TrailWaymarkerProgress(5, "Gorse Mill", null, 1, false);

        assertNull(waymarker.imagePath());
    }

    @Test
    void waymarkersWithTheSameValuesAreEqual() {
        TrailWaymarkerProgress first = new TrailWaymarkerProgress(1, "Old Oak Tree", null, 1, true);
        TrailWaymarkerProgress second = new TrailWaymarkerProgress(1, "Old Oak Tree", null, 1, true);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void collectedAndNotCollectedWaymarkersAreNotEqual() {
        TrailWaymarkerProgress collected = new TrailWaymarkerProgress(1, "Old Oak Tree", null, 1, true);
        TrailWaymarkerProgress notCollected = new TrailWaymarkerProgress(1, "Old Oak Tree", null, 1, false);

        assertNotEquals(collected, notCollected);
    }

    // The account page shows waymarkers the user has not found yet, so their access codes
    // (used to collect them) must never be part of this model
    @Test
    void doesNotHoldAnAccessCode() {
        List<String> fields = Arrays.stream(TrailWaymarkerProgress.class.getRecordComponents())
                .map(RecordComponent::getName)
                .toList();

        assertFalse(fields.contains("accessCode"));
    }
}
