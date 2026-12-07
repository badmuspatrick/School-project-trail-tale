package com.example.trailtales.models;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrailCollectionTests {

    @Test
    void storesTrailDetailsForTheAccountPage() {
        TrailCollection trail = new TrailCollection();
        trail.setId(1);
        trail.setName("Bute Trail");
        trail.setDescription("A circular walk through a garden and open meadows");
        trail.setImagePath("/assets/waymarkers/butepark.jpg");
        trail.setCollectedCount(2);
        trail.setTotalCount(3);

        assertEquals(1, trail.getId());
        assertEquals("Bute Trail", trail.getName());
        assertEquals("A circular walk through a garden and open meadows", trail.getDescription());
        assertEquals("/assets/waymarkers/butepark.jpg", trail.getImagePath());
        assertEquals(2, trail.getCollectedCount());
        assertEquals(3, trail.getTotalCount());
    }

    @Test
    void storesEveryWaymarkerOnTheTrailWithProgress() {
        TrailCollection trail = new TrailCollection();
        List<TrailWaymarkerProgress> waymarkers = List.of(
                new TrailWaymarkerProgress(1, "Old Oak Tree", null, 1, true),
                new TrailWaymarkerProgress(3, "Stone Bridge", null, 2, false)
        );

        trail.setWaymarkers(waymarkers);

        assertEquals(2, trail.getWaymarkers().size());
        assertTrue(trail.getWaymarkers().get(0).collected());
        assertEquals("Stone Bridge", trail.getWaymarkers().get(1).name());
    }

    @Test
    void newTrailCollectionStartsEmpty() {
        TrailCollection trail = new TrailCollection();

        assertNull(trail.getDescription());
        assertNull(trail.getImagePath());
        assertNull(trail.getWaymarkers());
    }
}
