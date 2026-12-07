package com.example.trailtales.repositories;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WaymarkerCollectionRepositoryTests {

    private EmbeddedDatabase database;
    private WaymarkerCollectionRepository repository;

    // Before each test, build a small temporary database for testing
    @BeforeEach
    void setUp() {
        database = new EmbeddedDatabaseBuilder().generateUniqueName(true).setType(EmbeddedDatabaseType.H2)
                .build();

        JdbcTemplate jdbc = new JdbcTemplate(database);

        repository = new WaymarkerCollectionRepository(jdbc);

        jdbc.execute("""
                CREATE TABLE user_waymarker_collections (
                    collection_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    waymarker_id INT NOT NULL,
                    collected_by_user_id BIGINT NOT NULL
                )
                """);

        jdbc.update("""
                INSERT INTO user_waymarker_collections (waymarker_id, collected_by_user_id) VALUES
                (1, 7),
                (2, 7),
                (1, 8)
                """);
    }

    // After each test, clear and delete the temporary database
    @AfterEach
    void tearDown() {
        database.shutdown();
    }

    @Test
    void countsOnlyTheGivenUsersCollections() {
        assertEquals(2, repository.countCollectedWaymarkers(7L));
    }

    @Test
    void userWithNoCollectionsHasCountOfZero() {
        assertEquals(0, repository.countCollectedWaymarkers(99L));
    }

    @Test
    void newCollectionRecordIncreasesTheCount() {
        repository.createCollectionRecord(7L, 3);

        assertEquals(3, repository.countCollectedWaymarkers(7L));
    }
}
