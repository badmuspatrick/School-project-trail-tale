package com.example.trailtales.controllers;
import com.example.trailtales.models.WaymarkerSummary;
import com.example.trailtales.models.StartingTrail;
import com.example.trailtales.repositories.WaymarkerMapRepository;
import com.example.trailtales.services.WaymarkerMapService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import com.example.trailtales.repositories.WaymarkerCollectionRepository;
import com.example.trailtales.services.WaymarkerCollectionService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WaymarkerApiTest {

    private EmbeddedDatabase database;
    private WaymarkerApiController controller;

    @BeforeEach
    void setUp() {
        // Use the same H2 and embedded database builder from TrailWaymarkerApiTest
        database = new EmbeddedDatabaseBuilder().generateUniqueName(true)
                .setType(EmbeddedDatabaseType.H2).build();

        JdbcTemplate jdbc = new JdbcTemplate(database);

        WaymarkerMapRepository repository = new WaymarkerMapRepository(jdbc);
        WaymarkerMapService service = new WaymarkerMapService(repository);

        // Added because I introduced WaymarkerCollectionService as a second dependency in WaymarkerApiController
        WaymarkerCollectionRepository collectionRepository = new WaymarkerCollectionRepository(jdbc);
        WaymarkerCollectionService collectionService = new WaymarkerCollectionService(collectionRepository);
        controller = new WaymarkerApiController(service, collectionService);

        // Emulate the new DB schema
        jdbc.execute("""
                CREATE TABLE locations (
                    id INT PRIMARY KEY,
                    name VARCHAR(150) NOT NULL,
                    location VARCHAR(150) NOT NULL
                )
                """);

        jdbc.execute("""
                CREATE TABLE trails (
                    id INT PRIMARY KEY,
                    location_id INT NOT NULL,
                    name VARCHAR(150),
                    description VARCHAR(255),
                    image_path VARCHAR(255),
                    FOREIGN KEY (location_id) REFERENCES locations(id)
                )
                """);

        jdbc.execute("""
                CREATE TABLE waymarkers (
                    id INT PRIMARY KEY,
                    location_id INT NOT NULL,
                    name VARCHAR(150),
                    description VARCHAR(255),
                    access_code VARCHAR(100),
                    latitude DOUBLE,
                    longitude DOUBLE,
                    image_path VARCHAR(255),
                    FOREIGN KEY (location_id) REFERENCES locations(id)
                )
                """);

        jdbc.execute("""
                CREATE TABLE trail_waymarkers (
                    trail_id INT NOT NULL,
                    waymarker_id INT NOT NULL,
                    trail_order INT NOT NULL,
                    PRIMARY KEY (trail_id, waymarker_id),
                    UNIQUE (trail_id, trail_order),
                    FOREIGN KEY (trail_id) REFERENCES trails(id),
                    FOREIGN KEY (waymarker_id) REFERENCES waymarkers(id)
                )
                """);

        // Adds a different location (not in the real DB schema)
        jdbc.update("""
                INSERT INTO locations VALUES
                (1, 'Bute Park', 'Cardiff, Wales'),
                (2, 'Testing Park', 'Test, Wales')
                """);

        // Adds different trails (not in real DB schema)
        jdbc.update("""
                INSERT INTO trails VALUES
                (1, 1, 'Woodland Trail', 'Description',
                 '/assets/waymarkers/old-oak-tree.jpeg'),
                (2, 1, 'Nature Trail', 'Description',
                 '/assets/waymarkers/duck-pond.webp'),
                (3, 1, 'Lakeside Trail', 'Description',
                 '/assets/waymarkers/stone-bridge.jpg')
                """);

        jdbc.update("""
                INSERT INTO waymarkers VALUES
                (1, 1, 'Old Oak Tree', 'Description', 'ABC123',
                 51.4869, -3.2720, '/assets/waymarkers/old-oak-tree.jpeg'),
                (2, 1, 'Duck Pond', 'Description', 'DEF456',
                 51.4875, -3.2735, '/assets/waymarkers/duck-pond.webp'),
                (3, 1, 'Stone Bridge', 'Description', 'GHI789',
                 51.4881, -3.2748, '/assets/waymarkers/stone-bridge.jpg'),
                (4, 1, 'Fern Grove', 'Description', 'JKL012',
                 51.4890, -3.2755, '/assets/waymarkers/fern-grove.jpg'),
                (5, 2, 'Gorse Mill', 'Description', 'CVD111',
                 51.4892, -3.2752, NULL)
                """);

        jdbc.update("""
                INSERT INTO trail_waymarkers VALUES
                (1, 1, 1),
                (1, 2, 2),
                (1, 3, 3),
                (2, 1, 1),
                (2, 3, 2),
                (3, 2, 1),
                (3, 3, 2)
                """);
    }

    // Checks that all waymarkers are returned regardless of if they belong to a trail
    @Test
    void shouldReturnAllWaymarkers() {
        List<WaymarkerSummary> waymarkers = controller.listWaymarkers();
        assertEquals(5, waymarkers.size());
    }

    // Check that waymarkers do not need to belong to a trail to appear on the map
    @Test
    void shouldReturnStandaloneWaymarker() {
        List<WaymarkerSummary> waymarkers =
                controller.listWaymarkers();

        assertTrue(waymarkers.stream().anyMatch(w -> w.id() ==4));
        assertTrue(waymarkers.stream().anyMatch(w -> w.id() == 5));
    }

    // Check the hashmap is correctly grouping starting trails under the same waymarkerId
    @Test
    void shouldReturnMultipleStartingTrails() {
        WaymarkerSummary waymarker =
                controller.listWaymarkers().stream()
                        .filter(w -> w.id() == 1)
                        .findFirst().orElseThrow();
        assertEquals(2, waymarker.startingTrails().size());
        assertTrue(waymarker.startingTrails().stream().anyMatch(
                t -> t.id() == 1));
        assertTrue(waymarker.startingTrails().stream().anyMatch(
                t -> t.id() == 2));
    }

    // Duck pond belongs to Woodland Trail and Lakeside Trail, but only Lakeside starts there
    // Check only trails that originate from a waymarker are returned
    @Test
    void shouldOnlyReturnTrailsStartingAtWaymarker() {
        WaymarkerSummary waymarker =
                controller.listWaymarkers().stream()
                        .filter(w -> w.id() == 2)
                        .findFirst()
                        .orElseThrow();

        assertEquals(1, waymarker.startingTrails().size());
        assertEquals("Lakeside Trail", waymarker.startingTrails().get(0).name());
    }

    // Stone bridge belongs to three trails, but none start at it
    // Check waymarkers can belong to trails but do not become start points
    @Test
    void shouldNotReturnStartingTrailsForIntermediateWaymarkers() {
        WaymarkerSummary waymarker =
                controller.listWaymarkers().stream()
                        .filter(w -> w.id() == 3)
                        .findFirst().orElseThrow();

        assertTrue(waymarker.startingTrails().isEmpty());
    }

    // The returned list has to be empty rather than null or JS will fail
    @Test
    void shouldReturnEmptyStartingTrailsForStandaloneWaymarker() {
        WaymarkerSummary waymarker =
                controller.listWaymarkers().stream()
                        .filter(w -> w.id() == 4)
                        .findFirst().orElseThrow();
        assertNotNull(waymarker.startingTrails());
        assertTrue(waymarker.startingTrails().isEmpty());
    }

    // Check the SQL join is getting the correct location for each waymarker
    // Also check that CONCAT is formatting them correctly
    @Test
    void shouldReturnCorrectWaymarkerLocation() {
        List<WaymarkerSummary> waymarkers =
                controller.listWaymarkers();

        WaymarkerSummary firstWaymarker =
                waymarkers.stream()
                        .filter(w -> w.id() == 1)
                        .findFirst()
                        .orElseThrow();

        WaymarkerSummary secondWaymarker =
                waymarkers.stream()
                        .filter(w -> w.id() == 5)
                        .findFirst()
                        .orElseThrow();

        assertEquals("Bute Park, Cardiff, Wales", firstWaymarker.location());
        assertEquals("Testing Park, Test, Wales", secondWaymarker.location());
    }

    // Test that the SQL is correctly returning the number of waymarkers in each trail
    @Test
    void shouldReturnCorrectTrailWaymarkerCount() {
        WaymarkerSummary waymarker =
                controller.listWaymarkers().stream()
                        .filter(w -> w.id() == 1)
                        .findFirst()
                        .orElseThrow();

        StartingTrail woodlandTrail =
                waymarker.startingTrails().stream()
                        .filter(t -> t.id() == 1)
                        .findFirst()
                        .orElseThrow();

        StartingTrail natureTrail =
                waymarker.startingTrails().stream()
                        .filter(t -> t.id() == 2)
                        .findFirst()
                        .orElseThrow();

        assertEquals(3, woodlandTrail.waymarkerCount());
        assertEquals(2, natureTrail.waymarkerCount());
    }

    // Shutdown H2 after each test
    @AfterEach
    void tearDown() {
        database.shutdown();
    }

}
