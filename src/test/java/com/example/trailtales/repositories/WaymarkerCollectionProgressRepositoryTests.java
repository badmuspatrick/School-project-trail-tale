package com.example.trailtales.repositories;

import com.example.trailtales.models.TrailCollection;
import com.example.trailtales.models.TrailWaymarkerProgress;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// AI-GENERATED (Claude Code, Claude Opus 5.5): the H2 database set-up and the tests in this class.
// Code review by Patrick:
// - I checked the test table and column names against trailtales.sql, and the expected results by hand.
// - I ran all 3 tests and they pass.
// - Error handling: a second user is included, to prove that progress isn't mixed up between users.
// - Not covered: a trail with no waymarkers.
class WaymarkerCollectionProgressRepositoryTests {

    private EmbeddedDatabase database;
    private WaymarkerCollectionRepository repository;

    // Before each test, build a small temporary database for testing
    @BeforeEach
    void setUp() {
        database = new EmbeddedDatabaseBuilder().generateUniqueName(true).setType(EmbeddedDatabaseType.H2)
                .build();

        JdbcTemplate jdbc = new JdbcTemplate(database);

        repository = new WaymarkerCollectionRepository(jdbc);

        jdbc.execute("CREATE TABLE trails (id INT, name VARCHAR(150), description TEXT, image_path VARCHAR(255))");
        jdbc.execute("CREATE TABLE waymarkers (id INT, name VARCHAR(150), image_path VARCHAR(255))");
        jdbc.execute("CREATE TABLE trail_waymarkers (trail_id INT, waymarker_id INT, trail_order INT)");
        jdbc.execute("CREATE TABLE user_waymarker_collections (waymarker_id INT, collected_by_user_id BIGINT)");

        // One trail called Bute Trail
        jdbc.update("INSERT INTO trails VALUES (1, 'Bute Trail', 'A circular walk', NULL)");

        // Two waymarkers
        jdbc.update("INSERT INTO waymarkers VALUES (1, 'Old Oak Tree', NULL)");
        jdbc.update("INSERT INTO waymarkers VALUES (2, 'Duck Pond', NULL)");

        // Both waymarkers are on Bute Trail: Old Oak Tree first, Duck Pond second
        jdbc.update("INSERT INTO trail_waymarkers VALUES (1, 1, 1)");
        jdbc.update("INSERT INTO trail_waymarkers VALUES (1, 2, 2)");

        // User 7 has collected Old Oak Tree. User 8 has collected Duck Pond.
        jdbc.update("INSERT INTO user_waymarker_collections VALUES (1, 7)");
        jdbc.update("INSERT INTO user_waymarker_collections VALUES (2, 8)");
    }

    // After each test, clear and delete the temporary database
    @AfterEach
    void tearDown() {
        database.shutdown();
    }

    @Test
    void returnsEveryWaymarkerOnTheTrailInOrder() {
        List<TrailWaymarkerProgress> waymarkers = repository.findTrailWaymarkersWithProgress(7L, 1);

        assertEquals(2, waymarkers.size());
        assertEquals("Old Oak Tree", waymarkers.get(0).name());
        assertEquals("Duck Pond", waymarkers.get(1).name());
    }

    @Test
    void marksOnlyTheUsersOwnWaymarkersAsCollected() {
        List<TrailWaymarkerProgress> waymarkers = repository.findTrailWaymarkersWithProgress(7L, 1);

        assertTrue(waymarkers.get(0).collected());  // Old Oak Tree was collected by user 7
        assertFalse(waymarkers.get(1).collected()); // Duck Pond was collected by user 8, not user 7
    }

    @Test
    void trailShowsHowManyWaymarkersTheUserHasCollected() {
        List<TrailCollection> trails = repository.findCollectedTrails(7L);

        assertEquals(1, trails.size());
        assertEquals("Bute Trail", trails.get(0).getName());
        assertEquals(1, trails.get(0).getCollectedCount());
        assertEquals(2, trails.get(0).getTotalCount());
    }
}
