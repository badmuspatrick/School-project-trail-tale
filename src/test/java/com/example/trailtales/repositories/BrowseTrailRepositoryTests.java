package com.example.trailtales.repositories;

import com.example.trailtales.repositories.BrowseTrailRepository.TrailSummary;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Makes sure GET /api/trails keeps sending everything the homepage panel (browser.js) needs.
// Without location, waymarkerCount and imagePath the trail cards showed "undefined waymarkers".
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
        jdbc.execute("CREATE TABLE trails (id INT PRIMARY KEY, location_id INT, name VARCHAR(150), image_path VARCHAR(255))");
        jdbc.execute("CREATE TABLE trail_waymarkers (trail_id INT, waymarker_id INT, trail_order INT)");

        jdbc.update("INSERT INTO locations VALUES (1, 'Bute Park', 'Cardiff, Wales'), (2, 'Test 2 - Bristol', 'Bristol')");
        jdbc.update("INSERT INTO trails VALUES (1, 1, 'Bute Trail', '/assets/waymarkers/butepark.jpg'), "
                + "(5, 2, 'Test 2 - Bristol Trail', NULL)");
        // Bute Trail has three waymarkers, the Bristol trail has none
        jdbc.update("INSERT INTO trail_waymarkers VALUES (1, 1, 1), (1, 2, 2), (1, 3, 3)");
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
}
