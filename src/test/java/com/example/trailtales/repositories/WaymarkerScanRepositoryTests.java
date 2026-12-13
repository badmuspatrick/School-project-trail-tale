package com.example.trailtales.repositories;

import com.example.trailtales.models.WaymarkerScanCount;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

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

        jdbc.update("INSERT INTO waymarkers (id, name) VALUES (1, 'Old Oak Tree'), (2, 'Duck Pond'), (3, 'Stone Bridge')");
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
}
