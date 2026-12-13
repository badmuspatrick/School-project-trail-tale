package com.example.trailtales.models;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TrailCollectionTests {

    @Test
    void storesTheTrailDetailsAndProgressCounts() {
        TrailCollection trail = new TrailCollection();
        trail.setName("Bute Trail");
        trail.setCollectedCount(2);
        trail.setTotalCount(3);

        assertEquals("Bute Trail", trail.getName());
        assertEquals(2, trail.getCollectedCount());
        assertEquals(3, trail.getTotalCount());
    }

    @Test
    void storesTheWaymarkersOnTheTrail() {
        TrailCollection trail = new TrailCollection();
        List<TrailWaymarkerProgress> waymarkers = List.of(
                new TrailWaymarkerProgress(1, "Old Oak Tree", null, 1, true),
                new TrailWaymarkerProgress(2, "Duck Pond", null, 2, false));

        trail.setWaymarkers(waymarkers);

        assertEquals(2, trail.getWaymarkers().size());
        assertEquals("Duck Pond", trail.getWaymarkers().get(1).name());
    }
}
