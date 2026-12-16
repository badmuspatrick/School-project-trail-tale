package com.example.trailtales.repositories;

import com.example.trailtales.repositories.BrowseTrailRepository.TrailDetails;
import com.example.trailtales.repositories.BrowseTrailRepository.TrailSummary;
import com.example.trailtales.repositories.BrowseTrailRepository.TrailWaymarker;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

// Makes sure the trail APIs keep sending everything the homepage panel (browser.js)
// and the trail page (trail-details.js) need.
// Without location, waymarkerCount and imagePath the trail cards showed "undefined waymarkers".
// AI-GENERATED (Claude Code, Claude Opus 5.5): the H2 in-memory database setup and the tests in this class.
// Code review by Patrick:
// - I checked the test table and column names against trailtales.sql, and the expected results by hand.
// - I ran all 4 tests and they pass.
// - Not covered: H2 isn't MariaDB, and a trail id that doesn't exist isn't tested here.
// Embedded database guide: https://docs.spring.io/spring-framework/reference/data-access/jdbc/embedded-database-support.html
class BrowseTrailRepositoryTests {

    private EmbeddedDatabase database;
    private BrowseTrailRepository repository;

    @BeforeEach
    void setUp() {
        database = new EmbeddedDatabaseBuilder().generateUniqueName(true).setType(EmbeddedDatabaseType.H2)
                .build();

        JdbcTemplate jdbc = new JdbcTemplate(database);
        repository = new BrowseTrailRepository(jdbc);

        jdbc.execute("CREATE TABLE locations (id INT PRIMARY KEY, name VARCHAR(150), location VARCHAR(150))");
        jdbc.execute("CREATE TABLE trails (id INT PRIMARY KEY, location_id INT, name VARCHAR(150), "
                + "description VARCHAR(500), image_path VARCHAR(255))");
        jdbc.execute("CREATE TABLE waymarkers (id INT PRIMARY KEY, name VARCHAR(150), description VARCHAR(500), "
                + "latitude DOUBLE, longitude DOUBLE, image_path VARCHAR(255))");
        jdbc.execute("CREATE TABLE trail_waymarkers (trail_id INT, waymarker_id INT, trail_order INT)");

        jdbc.update("INSERT INTO locations VALUES (1, 'Bute Park', 'Cardiff, Wales'), (2, 'Test 2 - Bristol', 'Bristol')");
        jdbc.update("INSERT INTO trails VALUES (1, 1, 'Bute Trail', 'A circular walk', '/assets/waymarkers/butepark.jpg'), "
                + "(5, 2, 'Test 2 - Bristol Trail', 'A test trail', NULL)");
        jdbc.update("INSERT INTO waymarkers VALUES (1, 'Old Oak Tree', 'Look up', 51.48, -3.27, '/assets/waymarkers/old-oak-tree.jpeg'), "
                + "(2, 'Duck Pond', 'Watch the pond', 51.49, -3.27, '/assets/waymarkers/duck-pond.webp'), "
                + "(3, 'Stone Bridge', 'Listen', 51.50, -3.28, NULL)");
        // Bute Trail has three waymarkers, visited in the order Duck Pond, Old Oak Tree, Stone Bridge.
        // The Bristol trail has none.
        jdbc.update("INSERT INTO trail_waymarkers VALUES (1, 2, 1), (1, 1, 2), (1, 3, 3)");
    }

    @AfterEach
    void tearDown() {
        database.shutdown();
    }

    @Test
    void allTrailsIncludeLocationWaymarkerCountAndImage() {
        List<TrailSummary> trails = repository.findAll();

        assertEquals(2, trails.size());
        assertEquals(new TrailSummary(1, "Bute Trail", "Cardiff, Wales", 3, "/assets/waymarkers/butepark.jpg"),
                trails.get(0));
        // A trail with no waymarkers counts 0, not null
        assertEquals(new TrailSummary(5, "Test 2 - Bristol Trail", "Bristol", 0, null), trails.get(1));
    }

    @Test
    void trailsForOneLocationOnlyIncludeThatLocation() {
        List<TrailSummary> trails = repository.findLocationId(1);

        assertEquals(1, trails.size());
        assertEquals("Bute Trail", trails.get(0).name());
        assertEquals(3, trails.get(0).waymarkerCount());
    }

    // Task #103: the trail page shows the trail's photo
    @Test
    void trailDetailsIncludeTheTrailPhoto() {
        TrailDetails bute = repository.findDetailsById(1).orElseThrow();

        assertEquals("/assets/waymarkers/butepark.jpg", bute.imagePath());
        assertEquals(3, bute.waymarkerCount());
        // A trail without a photo sends null, and the page shows a green banner instead
        assertNull(repository.findDetailsById(5).orElseThrow().imagePath());
    }

    // Task #103: stops come back in trail order with their number and photo,
    // so the map labels no longer say "undefined"
    @Test
    void trailWaymarkersComeInTrailOrderWithNumberAndPhoto() {
        List<TrailWaymarker> stops = repository.findWaymarkersByTrailId(1);

        assertEquals(3, stops.size());
        assertEquals("Duck Pond", stops.get(0).name());
        assertEquals(1, stops.get(0).trailOrder());
        assertEquals("/assets/waymarkers/duck-pond.webp", stops.get(0).imagePath());
        assertEquals("Old Oak Tree", stops.get(1).name());
        assertEquals(2, stops.get(1).trailOrder());
        assertNull(stops.get(2).imagePath());
    }
}
