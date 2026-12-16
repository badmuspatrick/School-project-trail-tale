package com.example.trailtales.repositories;

import com.example.trailtales.models.WaymarkerIssueReportCount;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WaymarkerIssueReportRepositoryTests {

    private EmbeddedDatabase database;
    private JdbcTemplate jdbc;
    private WaymarkerIssueReportRepository repository;

    // Before each test, build a small temporary database for testing
    @BeforeEach
    void setUp() {
        database = new EmbeddedDatabaseBuilder().generateUniqueName(true).setType(EmbeddedDatabaseType.H2)
                .build();

        jdbc = new JdbcTemplate(database);

        repository = new WaymarkerIssueReportRepository(jdbc);

        jdbc.execute("""
                CREATE TABLE waymarkers (
                    id INT PRIMARY KEY,
                    name VARCHAR(150) NOT NULL,
                    access_code VARCHAR(20) NOT NULL UNIQUE
                )
                """);

        jdbc.execute("""
                CREATE TABLE waymarker_issue_reports (
                    report_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    waymarker_id INT NOT NULL,
                    reported_by_user_id BIGINT NOT NULL,
                    issue_type VARCHAR(20) NOT NULL,
                    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (waymarker_id) REFERENCES waymarkers (id)
                )
                """);

        jdbc.update("""
                INSERT INTO waymarkers (id, name, access_code) VALUES
                (1, 'Oak Tree', 'ABC123'),
                (2, 'Duck Pond', 'DEF456'),
                (3, 'Stone Bridge', 'GHI789')
                """);

        jdbc.update("""
                INSERT INTO waymarker_issue_reports (waymarker_id, reported_by_user_id, issue_type, status) VALUES
                (1, 7, 'DAMAGED', 'OPEN'),
                (2, 7, 'DAMAGED', 'OPEN'),
                (2, 8, 'DAMAGED', 'IN_PROGRESS'),
                (2, 9, 'MISSING', 'OPEN'),
                (2, 10, 'MISSING', 'RESOLVED'),
                (3, 7, 'MISSING', 'RESOLVED')
                """);
    }

    // After each test, clear and delete the temporary database
    @AfterEach
    void tearDown() {
        database.shutdown();
    }

    @Test
    public void correctTotalReportCountByWaymarker() {
        List<WaymarkerIssueReportCount> countList = repository.findReportCountsByWaymarker();

        // Check the list doesn't contain waymarker 3, as its report is resolved
        assertEquals(2, countList.size());

        // Check that the first waymarker in the count list is Duck Pond, as it sorts by report count
        assertEquals(2L, countList.get(0).waymarkerId());
        assertEquals(3, countList.get(0).totalReportCount());

        // Check that the second waymarker in the count list is Oak Tree with the correct report count
        assertEquals(1L, countList.get(1).waymarkerId());
        assertEquals(1, countList.get(1).totalReportCount());
    }

    @Test
    public void resolvesOnlyTheChosenWaymarkersIssues() {
        repository.resolveAllWaymarkerIssues(2);

        // Check that all of Duck Pond's reports are now resolved, including the one that already was
        Integer duckPondResolvedReports = jdbc.queryForObject(
                "SELECT COUNT(*) FROM waymarker_issue_reports WHERE waymarker_id = 2 AND status = 'RESOLVED'",
                Integer.class
        );
        assertEquals(4, duckPondResolvedReports);

        // Check that Oak Tree's report has been left open
        String oakTreeStatus = jdbc.queryForObject(
                "SELECT status FROM waymarker_issue_reports WHERE waymarker_id = 1",
                String.class
        );
        assertEquals("OPEN", oakTreeStatus);
    }

    
}
