package com.example.trailtales.repositories;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Tests the SQL in ChildChallengeRepository against a temporary in-memory H2 database,
// the same set-up as WaymarkerScanRepositoryTests.
// Embedded database guide: https://docs.spring.io/spring-framework/reference/data-access/jdbc/embedded-database-support.html
// AI-GENERATED (Claude Code, Claude Opus 5.5): the H2 database set-up and the tests in this class.
// Code review by Patrick:
// - I checked that the test table has the same columns and UNIQUE key as trailtales.sql.
// - I ran all 4 tests and they pass.
// - Error handling: saving the same user and waymarker twice is tested and refused by the database.
class ChildChallengeRepositoryTests {

    private EmbeddedDatabase database;
    private ChildChallengeRepository repository;

    @BeforeEach
    void setUp() {
        database = new EmbeddedDatabaseBuilder().generateUniqueName(true).setType(EmbeddedDatabaseType.H2)
                .build();

        JdbcTemplate jdbc = new JdbcTemplate(database);
        repository = new ChildChallengeRepository(jdbc);

        // Only the columns the repository uses, plus the same UNIQUE key as trailtales.sql
        jdbc.execute("""
                CREATE TABLE child_challenge_completions (
                    completion_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    user_id BIGINT NOT NULL,
                    waymarker_id INT NOT NULL,
                    points_earned INT NOT NULL,
                    completed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT uq_child_challenge_user_waymarker UNIQUE (user_id, waymarker_id)
                )
                """);
    }

    @AfterEach
    void tearDown() {
        database.shutdown();
    }

    @Test
    void newUserHasNotCompletedAnything() {
        assertFalse(repository.hasCompleted(2L, 1));
        assertEquals(0, repository.totalBonusPoints(2L));
    }

    @Test
    void recordedCompletionIsFound() {
        repository.recordCompletion(2L, 1, 10);

        assertTrue(repository.hasCompleted(2L, 1));
        // A different waymarker, or a different user, is still not completed
        assertFalse(repository.hasCompleted(2L, 2));
        assertFalse(repository.hasCompleted(3L, 1));
    }

    @Test
    void bonusPointsAreAddedUpForOneUserOnly() {
        repository.recordCompletion(2L, 1, 10);
        repository.recordCompletion(2L, 2, 8);
        repository.recordCompletion(3L, 1, 10);

        assertEquals(18, repository.totalBonusPoints(2L));
        assertEquals(10, repository.totalBonusPoints(3L));
    }

    @Test
    void sameUserAndWaymarkerCannotBeSavedTwice() {
        repository.recordCompletion(2L, 1, 10);

        // Spring turns the database's unique key error into a DuplicateKeyException
        assertThrows(DuplicateKeyException.class, () -> repository.recordCompletion(2L, 1, 10));
    }
}
