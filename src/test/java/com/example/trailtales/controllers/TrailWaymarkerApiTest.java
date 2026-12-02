package com.example.trailtales.controllers;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TrailWaymarkerApiTest {

    private EmbeddedDatabase database;
    private BrowseTrailController controller;

    @BeforeEach
    void setUp() {
        // CHATGPT PROMPT: Is there a way to create a temporary database and execute real queries without needing to
        // ...connect to or modify our existing database?
        // It suggested importing H2 and using EmbeddedDatabaseBuilder.
        database = new EmbeddedDatabaseBuilder().generateUniqueName(true).setType(EmbeddedDatabaseType.H2)
                .build();

        JdbcTemplate jdbc = new JdbcTemplate(database);

        controller = new BrowseTrailController(jdbc);

        jdbc.execute("""
                CREATE TABLE waymarkers (
                    id INT PRIMARY KEY,
                    trail_id INT NOT NULL,
                    name VARCHAR(100),
                    description VARCHAR(255),
                    access_code VARCHAR(100),
                    latitude DOUBLE,
                    longitude DOUBLE,
                    trail_order INT
                )
                """);

        // Inserted waymarkers out of order.
        // If someone changes the SQL from order by trail_order back to order by id
        // ...this will fail.
        jdbc.update("""
                INSERT INTO waymarkers VALUES
                (1, 1, 'Old Oak Tree', 'Description', 'ABC123',
                 51.4869, -3.2720, 2),
                (2, 1, 'Duck Pond', 'Description', 'DEF456',
                 51.4875, -3.2735, 1),
                (3, 2, 'Stone Bridge', 'Description', 'GHI789',
                 51.4881, -3.2748, 1)
                """);
    }

    @Test
    void shouldReturnAllWaymarkersForSelectedTrail() {
        List<BrowseTrailController.TrailWaymarker> waymarkers = controller.listWaymarkers(1);
        assertEquals(2, waymarkers.size());
    }

    @Test
    void shouldReturnCorrectWaymarkerCoordinates() {
        List<BrowseTrailController.TrailWaymarker> waymarkers = controller.listWaymarkers(1);

        BrowseTrailController.TrailWaymarker waymarker = waymarkers.stream().filter(w -> w.id() == 1)
                .findFirst().orElseThrow();

        assertEquals(51.4869, waymarker.latitude(), 0.000001);
        assertEquals(-3.2720, waymarker.longitude(), 0.000001);
    }

    @Test
    void shouldReturnWaymarkersInTrailOrder() {
        List<BrowseTrailController.TrailWaymarker> waymarkers = controller.listWaymarkers(1);

        assertEquals(1, waymarkers.get(0).trailOrder());
        assertEquals(2, waymarkers.get(1).trailOrder());

        assertEquals("Duck Pond", waymarkers.get(0).name());
        assertEquals("Old Oak Tree", waymarkers.get(1).name());
    }

    @Test
    void shouldNotReturnWaymarkersFromOtherTrails() {
        List<BrowseTrailController.TrailWaymarker> waymarkers = controller.listWaymarkers(1);
        assertFalse(waymarkers.stream().anyMatch(w -> w.id() == 3));
    }

    @Test
    void shouldReturnEmptyListWhenNoWaymarkersExist() {
        List<BrowseTrailController.TrailWaymarker> waymarkers = controller.listWaymarkers(3);
        assertTrue(waymarkers.isEmpty());
    }
}