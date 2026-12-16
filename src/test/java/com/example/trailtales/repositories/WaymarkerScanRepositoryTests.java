package com.example.trailtales.repositories;

import com.example.trailtales.models.WaymarkerScanCount;
import com.example.trailtales.models.WaymarkerScanTotal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// AI-GENERATED (Claude Code, Claude Opus 5.5): the H2 database set-up and the tests in this class.
// Code review by Patrick:
// - I checked the test table and column names against trailtales.sql, and the expected counts by hand.
// - I ran all 11 tests and they pass.
// - Error handling: zero scans, guest scans and waymarkers at another location are all tested.
// - Not covered: H2 isn't MariaDB, and these small tables have no foreign keys.
// Tests the SQL in WaymarkerScanRepository against a small in-memory H2 database,
// using the same set-up as WaymarkerCollectionRepositoryTests.
// Embedded database guide: https://docs.spring.io/spring-framework/reference/data-access/jdbc/embedded-database-support.html
class WaymarkerScanRepositoryTests {

    private EmbeddedDatabase database;
    private JdbcTemplate jdbc;
    private WaymarkerScanRepository repository;

    // Before each test, build a temporary database with one trail of three waymarkers
    @BeforeEach
    void setUp() {
        database = new EmbeddedDatabaseBuilder().generateUniqueName(true).setType(EmbeddedDatabaseType.H2)
                .build();

        jdbc = new JdbcTemplate(database);
        repository = new WaymarkerScanRepository(jdbc);

        jdbc.execute("""
                CREATE TABLE waymarkers (
                    id INT PRIMARY KEY,
                    location_id INT NOT NULL,
                    name VARCHAR(150) NOT NULL
                )
                """);
        jdbc.execute("""
                CREATE TABLE trail_waymarkers (
                    trail_id INT NOT NULL,
                    waymarker_id INT NOT NULL,
                    trail_order INT NOT NULL
                )
                """);
        jdbc.execute("""
                CREATE TABLE waymarker_scans (
                    scan_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    waymarker_id INT NOT NULL,
                    scanned_by_user_id BIGINT NULL,
                    scanned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
                """);

        // Location 1 has four waymarkers: three on trail 1, and Fern Grove which is not on any trail.
        // Location 2 has one waymarker, which an admin of location 1 should never see.
        jdbc.update("""
                INSERT INTO waymarkers (id, location_id, name) VALUES
                (1, 1, 'Old Oak Tree'), (2, 1, 'Duck Pond'), (3, 1, 'Stone Bridge'),
                (4, 1, 'Fern Grove'), (5, 2, 'Bristol Bench')
                """);
        // Trail 1 visits the waymarkers in the order 2, 1, 3
        jdbc.update("INSERT INTO trail_waymarkers (trail_id, waymarker_id, trail_order) VALUES (1, 2, 1), (1, 1, 2), (1, 3, 3)");
    }

    // After each test, delete the temporary database
    @AfterEach
    void tearDown() {
        database.shutdown();
    }

    @Test
    void waymarkerWithNoScansHasCountOfZero() {
        assertEquals(0, repository.countScansForWaymarker(1));
    }

    @Test
    void everyScanIsCountedEvenFromTheSameUser() {
        repository.recordScan(1, 7L);
        repository.recordScan(1, 7L);

        assertEquals(2, repository.countScansForWaymarker(1));
    }

    @Test
    void guestScanIsSavedWithNoUser() {
        repository.recordScan(1, null);

        assertEquals(1, repository.countScansForWaymarker(1));
        Integer guestRows = jdbc.queryForObject(
                "SELECT COUNT(*) FROM waymarker_scans WHERE scanned_by_user_id IS NULL", Integer.class);
        assertEquals(1, guestRows);
    }

    @Test
    void scansAreOnlyCountedForTheirOwnWaymarker() {
        repository.recordScan(1, 7L);
        repository.recordScan(2, 7L);

        assertEquals(1, repository.countScansForWaymarker(1));
        assertEquals(0, repository.countScansForWaymarker(3));
    }

    @Test
    void trailScanCountsListEveryWaymarkerInTrailOrder() {
        repository.recordScan(1, 7L);
        repository.recordScan(1, null);
        repository.recordScan(2, 8L);

        List<WaymarkerScanCount> counts = repository.findScanCountsForTrail(1);

        // All three waymarkers are listed, including Stone Bridge which has never been scanned
        assertEquals(3, counts.size());
        assertEquals(new WaymarkerScanCount(2, "Duck Pond", 1, 1, 1), counts.get(0));
        assertEquals(new WaymarkerScanCount(1, "Old Oak Tree", 2, 2, 1), counts.get(1));
        assertEquals(new WaymarkerScanCount(3, "Stone Bridge", 3, 0, 0), counts.get(2));
    }

    @Test
    void uniqueUsersCountsEachLoggedInUserOnce() {
        // User 7 scans twice, user 8 scans once: 3 scans but only 2 different users
        repository.recordScan(1, 7L);
        repository.recordScan(1, 7L);
        repository.recordScan(1, 8L);

        WaymarkerScanCount oldOakTree = repository.findScanCountsForTrail(1).get(1);

        assertEquals(3, oldOakTree.scanCount());
        assertEquals(2, oldOakTree.uniqueUserCount());
    }

    @Test
    void guestScansAreNotPartOfTheUniqueCount() {
        // Guests can't be told apart, so 2 guest scans add to the total but not to unique users
        repository.recordScan(1, null);
        repository.recordScan(1, null);
        repository.recordScan(1, 7L);

        WaymarkerScanCount oldOakTree = repository.findScanCountsForTrail(1).get(1);

        assertEquals(3, oldOakTree.scanCount());
        assertEquals(1, oldOakTree.uniqueUserCount());
    }

    // ---------- Scan totals for every waymarker at a location ----------

    @Test
    void locationTotalsIncludeWaymarkersThatAreNotOnATrail() {
        repository.recordScan(4, 7L);
        repository.recordScan(4, null);

        List<WaymarkerScanTotal> totals = repository.findScanTotalsForLocation(1);

        // Fern Grove is not on any trail, but it is still listed with its scans
        assertEquals(new WaymarkerScanTotal(4, "Fern Grove", 0, 2, 1), totals.get(0));
    }

    @Test
    void locationTotalsOnlyShowThatLocationsWaymarkers() {
        repository.recordScan(5, 7L);

        List<WaymarkerScanTotal> totals = repository.findScanTotalsForLocation(1);

        // 4 waymarkers at location 1, and Bristol Bench (location 2) is not one of them
        assertEquals(4, totals.size());
        assertEquals(0, totals.stream().filter(total -> total.waymarkerId() == 5).count());
    }

    @Test
    void locationTotalsListMostScannedFirstAndUnscannedAsZero() {
        repository.recordScan(2, 7L);
        repository.recordScan(2, 8L);
        repository.recordScan(2, 8L);
        repository.recordScan(1, null);

        List<WaymarkerScanTotal> totals = repository.findScanTotalsForLocation(1);

        assertEquals(new WaymarkerScanTotal(2, "Duck Pond", 1, 3, 2), totals.get(0));
        assertEquals(new WaymarkerScanTotal(1, "Old Oak Tree", 1, 1, 0), totals.get(1));
        // Unscanned waymarkers come last, in name order
        assertEquals(new WaymarkerScanTotal(4, "Fern Grove", 0, 0, 0), totals.get(2));
        assertEquals(new WaymarkerScanTotal(3, "Stone Bridge", 1, 0, 0), totals.get(3));
    }

    @Test
    void allWaymarkerTotalsIncludeEveryLocation() {
        assertEquals(5, repository.findScanTotalsForAllWaymarkers().size());
    }
}
