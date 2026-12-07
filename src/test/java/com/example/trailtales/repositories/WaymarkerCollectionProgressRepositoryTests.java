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

// Tests the queries behind the account page's waymarker collection
class WaymarkerCollectionProgressRepositoryTests {

    private static final long USER = 7L;
    private static final long OTHER_USER = 8L;

    private EmbeddedDatabase database;
    private WaymarkerCollectionRepository repository;

    // Before each test, build a small temporary database with the tables these queries use
    @BeforeEach
    void setUp() {
        database = new EmbeddedDatabaseBuilder().generateUniqueName(true).setType(EmbeddedDatabaseType.H2)
                .build();

        JdbcTemplate jdbc = new JdbcTemplate(database);
        repository = new WaymarkerCollectionRepository(jdbc);

        jdbc.execute("""
                CREATE TABLE trails (
                    id INT PRIMARY KEY,
                    name VARCHAR(150) NOT NULL,
                    description TEXT NOT NULL,
                    image_path VARCHAR(255)
                )
                """);
        jdbc.execute("""
                CREATE TABLE waymarkers (
                    id INT PRIMARY KEY,
                    name VARCHAR(150) NOT NULL,
                    image_path VARCHAR(255)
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
                CREATE TABLE user_waymarker_collections (
                    collection_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    waymarker_id INT NOT NULL,
                    collected_by_user_id BIGINT NOT NULL
                )
                """);

        // Trail 2 is inserted first to check the results come back in id order
        jdbc.update("""
                INSERT INTO trails (id, name, description, image_path) VALUES
                (2, 'Castell Coch', 'A loop around a Victorian lake', '/assets/waymarkers/castellcoch.jpg'),
                (1, 'Bute Trail', 'A circular walk', '/assets/waymarkers/butepark.jpg'),
                (3, 'Pontcanna Fields', 'No waymarkers yet', NULL)
                """);
        jdbc.update("""
                INSERT INTO waymarkers (id, name, image_path) VALUES
                (1, 'Old Oak Tree', '/assets/waymarkers/old-oak-tree.jpeg'),
                (2, 'Duck Pond', '/assets/waymarkers/duck-pond.webp'),
                (3, 'Stone Bridge', NULL)
                """);
        // Bute Trail: Duck Pond (1), Old Oak Tree (2), Stone Bridge (3). Old Oak Tree is shared with Castell Coch.
        jdbc.update("""
                INSERT INTO trail_waymarkers (trail_id, waymarker_id, trail_order) VALUES
                (1, 2, 1),
                (1, 1, 2),
                (1, 3, 3),
                (2, 1, 1)
                """);
        // The user has collected Old Oak Tree; another user has collected Stone Bridge
        jdbc.update("""
                INSERT INTO user_waymarker_collections (waymarker_id, collected_by_user_id) VALUES
                (1, 7),
                (3, 8)
                """);
    }

    // After each test, clear and delete the temporary database
    @AfterEach
    void tearDown() {
        database.shutdown();
    }

    @Test
    void returnsEveryWaymarkerOnTheTrailInTrailOrder() {
        List<TrailWaymarkerProgress> waymarkers = repository.findTrailWaymarkersWithProgress(USER, 1);

        assertEquals(3, waymarkers.size());
        assertEquals("Duck Pond", waymarkers.get(0).name());
        assertEquals("Old Oak Tree", waymarkers.get(1).name());
        assertEquals("Stone Bridge", waymarkers.get(2).name());
        assertEquals(1, waymarkers.get(0).trailOrder());
        assertEquals(3, waymarkers.get(2).trailOrder());
    }

    @Test
    void marksOnlyTheWaymarkersTheUserHasCollected() {
        List<TrailWaymarkerProgress> waymarkers = repository.findTrailWaymarkersWithProgress(USER, 1);

        assertFalse(waymarkers.get(0).collected()); // Duck Pond
        assertTrue(waymarkers.get(1).collected());  // Old Oak Tree
        assertFalse(waymarkers.get(2).collected()); // Stone Bridge
    }

    @Test
    void anotherUsersCollectionsDoNotCount() {
        List<TrailWaymarkerProgress> waymarkers = repository.findTrailWaymarkersWithProgress(USER, 1);

        // Stone Bridge was collected by OTHER_USER, not USER
        assertFalse(waymarkers.get(2).collected());
        assertTrue(repository.findTrailWaymarkersWithProgress(OTHER_USER, 1).get(2).collected());
    }

    @Test
    void sharedWaymarkerShowsAsCollectedOnEveryTrail() {
        List<TrailWaymarkerProgress> castellCoch = repository.findTrailWaymarkersWithProgress(USER, 2);

        assertEquals(1, castellCoch.size());
        assertEquals("Old Oak Tree", castellCoch.get(0).name());
        assertTrue(castellCoch.get(0).collected());
    }

    @Test
    void includesImagePathAndAllowsMissingImages() {
        List<TrailWaymarkerProgress> waymarkers = repository.findTrailWaymarkersWithProgress(USER, 1);

        assertEquals("/assets/waymarkers/duck-pond.webp", waymarkers.get(0).imagePath());
        assertEquals(null, waymarkers.get(2).imagePath());
    }

    @Test
    void trailWithNoWaymarkersReturnsEmptyList() {
        assertTrue(repository.findTrailWaymarkersWithProgress(USER, 3).isEmpty());
    }

    @Test
    void userWithNoCollectionsSeesNothingCollected() {
        List<TrailWaymarkerProgress> waymarkers = repository.findTrailWaymarkersWithProgress(99L, 1);

        assertEquals(3, waymarkers.size());
        assertTrue(waymarkers.stream().noneMatch(TrailWaymarkerProgress::collected));
    }

    @Test
    void collectedTrailsIncludeDescriptionImageAndCountsInIdOrder() {
        List<TrailCollection> trails = repository.findCollectedTrails(USER);

        assertEquals(3, trails.size());
        assertEquals(List.of(1, 2, 3), trails.stream().map(TrailCollection::getId).toList());

        TrailCollection bute = trails.get(0);
        assertEquals("Bute Trail", bute.getName());
        assertEquals("A circular walk", bute.getDescription());
        assertEquals("/assets/waymarkers/butepark.jpg", bute.getImagePath());
        assertEquals(1, bute.getCollectedCount());
        assertEquals(3, bute.getTotalCount());

        TrailCollection pontcanna = trails.get(2);
        assertEquals(0, pontcanna.getTotalCount());
        assertEquals(null, pontcanna.getImagePath());
    }
}
