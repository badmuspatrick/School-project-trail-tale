package com.example.trailtales.services;

import com.example.trailtales.models.Waymarker;
import com.example.trailtales.repositories.WaymarkerCollectionRepository;
import com.example.trailtales.services.WaymarkerCollectionService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WaymarkerCollectionTest {

    private JdbcTemplate jdbc;
    private WaymarkerCollectionService service;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource =
                new DriverManagerDataSource();

        dataSource.setDriverClassName("org.h2.driver");
        dataSource.setUrl(
                "jdbc:h2:mem:collectiontest;MODE=MariaDB;DB_CLOSE_DELAY=-1"
        );
        dataSource.setUsername("sa");
        dataSource.setPassword("");

        jdbc = new JdbcTemplate(dataSource);

        jdbc.execute("DROP TABLE IF EXISTS user_waymarker_collections");

        jdbc.execute("""
                CREATE TABLE user_waymarker_collections (
                collected_by_user_id BIGINT NOT NULL,
                waymarker_id INT NOT NULL,
                PRIMARY KEY (collected_by_user_id, waymarker_id)
                )""");

        WaymarkerCollectionRepository repository =
                new WaymarkerCollectionRepository(jdbc);

        service = new WaymarkerCollectionService(repository);
    }

    // Check boundary values
    @Test
    void returnsEmptyListWhenNoWaymarkersCollected() {
        List<Integer> results =
                service.getCollectedWaymarkerIds(1L);
        assertTrue(results.isEmpty());
    }

    // Return one waymarker at index zero of the array list
    // Boundary and regression test
    @Test
    void returnsSingleCollectedWaymarker() {
        jdbc.update("""
                INSERT INTO user_waymarker_collections
                (collected_by_user_id, waymarker_id)
                VALUES (1, 10)
                """);

        List<Integer> results = service.getCollectedWaymarkerIds(1L);

        assertEquals(1, results.size());
        assertEquals(10, results.get(0));
    }

    // Normal case test
    // Every waymarker ID is returned
    @Test
    void returnsAllCollectedWaymarkers() {
        jdbc.update("""
                INSERT INTO user_waymarker_collections
                (collected_by_user_id, waymarker_id)
                VALUES (1, 10), (1, 20), (1, 30)
                """);

        List<Integer> results = service.getCollectedWaymarkerIds(1L);

        assertEquals(3, results.size());
        assertEquals(20, results.get(1));
        assertTrue(results.containsAll(List.of(10,20,30)));
    }

    // Data isolation
    @Test
    void doesNotReturnOtherUsersCollectedWaymarkers() {
        jdbc.update("""
                INSERT INTO user_waymarker_collections
                (collected_by_user_id, waymarker_id)
                VALUES (1, 10), (2, 20)
                """);

        List<Integer> results = service.getCollectedWaymarkerIds(1L);

        assertEquals(1, results.size());
        assertTrue(results.contains(10));
        assertFalse(results.contains(20));
    }

}