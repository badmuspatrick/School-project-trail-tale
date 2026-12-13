package com.example.trailtales.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

// JUnit tests for the WaymarkerScanTotal record (one row of the admin "Waymarker scans" page).
// JUnit 5 guide: https://junit.org/junit5/docs/current/user-guide/#writing-tests
class WaymarkerScanTotalTests {

    @Test
    void storesTheScanTotals() {
        WaymarkerScanTotal total = new WaymarkerScanTotal(1, "Old Oak Tree", 2, 5, 2);

        assertEquals(1, total.waymarkerId());
        assertEquals("Old Oak Tree", total.waymarkerName());
        assertEquals(2, total.trailCount());
        assertEquals(5, total.scanCount());
        assertEquals(2, total.uniqueUserCount());
    }

    @Test
    void waymarkerThatIsNotOnATrailHasATrailCountOfZero() {
        // Fern Grove is not on any trail, but its scans are still recorded and shown
        WaymarkerScanTotal fernGrove = new WaymarkerScanTotal(4, "Fern Grove", 0, 2, 1);

        assertEquals(0, fernGrove.trailCount());
        assertEquals(2, fernGrove.scanCount());
    }

    @Test
    void waymarkerScannedOnlyByGuestsHasNoUniqueUsers() {
        WaymarkerScanTotal total = new WaymarkerScanTotal(5, "Gorse Mill", 0, 3, 0);

        assertEquals(3, total.scanCount());
        assertEquals(0, total.uniqueUserCount());
    }

    @Test
    void totalsWithTheSameValuesAreEqual() {
        assertEquals(new WaymarkerScanTotal(4, "Fern Grove", 0, 2, 1),
                new WaymarkerScanTotal(4, "Fern Grove", 0, 2, 1));
    }

    @Test
    void totalsForDifferentWaymarkersAreNotEqual() {
        assertNotEquals(new WaymarkerScanTotal(4, "Fern Grove", 0, 2, 1),
                new WaymarkerScanTotal(5, "Gorse Mill", 0, 2, 1));
    }
}
