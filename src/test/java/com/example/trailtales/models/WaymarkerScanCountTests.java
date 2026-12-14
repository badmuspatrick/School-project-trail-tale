package com.example.trailtales.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

// JUnit tests for the WaymarkerScanCount record (one row of the admin trail "Scans per waymarker" table).
// JUnit 5 guide: https://junit.org/junit5/docs/current/user-guide/#writing-tests
class WaymarkerScanCountTests {

    @Test
    void storesTheScanDetails() {
        WaymarkerScanCount count = new WaymarkerScanCount(1, "Old Oak Tree", 2, 5, 2);

        assertEquals(1, count.waymarkerId());
        assertEquals("Old Oak Tree", count.waymarkerName());
        assertEquals(2, count.trailOrder());
        assertEquals(5, count.scanCount());
        assertEquals(2, count.uniqueUserCount());
    }

    @Test
    void waymarkerThatWasNeverScannedHasZeroCounts() {
        WaymarkerScanCount count = new WaymarkerScanCount(3, "Stone Bridge", 3, 0, 0);

        assertEquals(0, count.scanCount());
        assertEquals(0, count.uniqueUserCount());
    }

    @Test
    void uniqueUsersCanBeLowerThanScansBecauseGuestsAndRepeatScansAreNotUnique() {
        // 5 scans: one user twice, another user once, and 2 guests = only 2 unique users
        WaymarkerScanCount count = new WaymarkerScanCount(1, "Old Oak Tree", 1, 5, 2);

        assertEquals(3, count.scanCount() - count.uniqueUserCount());
    }

    // Records compare their values, which is what lets the repository tests use assertEquals on them
    @Test
    void countsWithTheSameValuesAreEqual() {
        assertEquals(new WaymarkerScanCount(1, "Old Oak Tree", 1, 4, 2),
                new WaymarkerScanCount(1, "Old Oak Tree", 1, 4, 2));
    }

    @Test
    void countsWithDifferentUniqueUsersAreNotEqual() {
        assertNotEquals(new WaymarkerScanCount(1, "Old Oak Tree", 1, 4, 2),
                new WaymarkerScanCount(1, "Old Oak Tree", 1, 4, 3));
    }
}
