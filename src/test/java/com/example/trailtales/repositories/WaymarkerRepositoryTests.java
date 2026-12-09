package com.example.trailtales.repositories;

import com.example.trailtales.models.Waymarker;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WaymarkerRepositoryTests {

    private EmbeddedDatabase database;
    private WaymarkerRepository repository;

    // Before each test, build a small temporary database for testing
    @BeforeEach
    void setUp() {
        database = new EmbeddedDatabaseBuilder().generateUniqueName(true).setType(EmbeddedDatabaseType.H2)
                .build();

        JdbcTemplate jdbc = new JdbcTemplate(database);

        repository = new WaymarkerRepository(jdbc);

        jdbc.execute("""
                CREATE TABLE waymarkers (
                    id INT PRIMARY KEY,
                    name VARCHAR(150) NOT NULL,
                    description VARCHAR(255),
                    adult_description VARCHAR(255) NOT NULL,
                    access_code VARCHAR(20) NOT NULL UNIQUE,
                    latitude DOUBLE,
                    longitude DOUBLE,
                    image_path VARCHAR(255)
                )
                """);

        jdbc.update("""
                INSERT INTO waymarkers (id, name, description, adult_description, access_code, latitude, longitude, image_path) VALUES
                (2, 'Duck Pond', 'Ducks live here', 'A pond with ducks', 'DEF456', 51.4875, -3.2735, '/assets/waymarkers/duck-pond.webp'),
                (1, 'Oak Tree', 'A very old tree', 'An old oak tree', 'ABC123', 51.4869, -3.2720, '/assets/waymarkers/old-oak-tree.jpeg'),
                (3, 'Stone Bridge', 'A bridge over the river', 'An old stone bridge', 'GHI789', 51.4881, -3.2748, '/assets/waymarkers/stone-bridge.jpg')
                """);

    }

    // After each test, clear and delete the temporary database
    @AfterEach
    void tearDown() {
        database.shutdown();
    }

    @Test
    void findAllWaymarkersReturnsEveryWaymarker() {
        List<Waymarker> waymarkerList = repository.findAllWaymarkers();

        assertEquals(3, waymarkerList.size());
    }

    @Test
    void findAllWaymarkersOrdersById() {
        List<Waymarker> waymarkerList = repository.findAllWaymarkers();

        assertEquals(1, waymarkerList.get(0).getId());
        assertEquals(2, waymarkerList.get(1).getId());
        assertEquals(3, waymarkerList.get(2).getId());
    }

    @Test
    void findAllWaymarkersReturnsStoredNameAndAccessCode() {
        List<Waymarker> waymarkerList = repository.findAllWaymarkers();
        List<String> nameList = new ArrayList<>();
        List<String> accessCodeList = new ArrayList<>();

        for (Waymarker waymarker : waymarkerList) {
            nameList.add(waymarker.getName());
            accessCodeList.add(waymarker.getAccessCode());
        }

        List<String> expectedNames = List.of("Oak Tree", "Duck Pond", "Stone Bridge");
        List<String> expectedCodes = List.of("ABC123", "DEF456", "GHI789");

        assertEquals(expectedNames, nameList);
        assertEquals(expectedCodes, accessCodeList);
    }
}
