package com.example.trailtales.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class BrowseTrailRepository {
    private final JdbcTemplate jdbc;

    public BrowseTrailRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }
    public List<TrailSummary> findAll() {
        return jdbc.query(
                "SELECT id, name FROM trails ORDER BY name, id",
                (row, rowNumber) -> new TrailSummary(
                        row.getLong("id"),
                        row.getString("name")
                )
        );
    }
    public Optional<TrailDetails> findDetailsById(long id) {
        String sql = """
               SELECT t.id, t.name, t.description, t.location,
                   (SELECT COUNT(*) FROM waymarkers w
                   WHERE w.trail_id = t.id) AS waymarker_count
               FROM trails t
               WHERE t.id = ?
               """;
        return jdbc.query(sql,
                (row, rowNumber) -> new TrailDetails(
                        row.getLong("id"),
                        row.getString("name"),
                        row.getString("description"),
                        row.getString("location"),
                        row.getLong("waymarker_count")

                ), id).stream().findFirst();

    }
    public List<TrailWaymarker> findWaymarkersByTrailId(long trailId) {
        String sql = """
                SELECT id, name, description, latitude, longitude
                FROM waymarkers
                WHERE trail_id = ?
                ORDER BY id
                """;
        return jdbc.query(sql, (row, rowNumber) -> new TrailWaymarker(
                row.getLong("id"),
                row.getString("name"),
                row.getString("description"),
                row.getObject("latitude", Double.class),
                row.getObject("longitude", Double.class)

                ), trailId
        );

    }
    public record TrailSummary(long id, String name) {}

    public record TrailDetails(
            long id,
            String name,
            String description,
            String location,
            long waymarkerCount
    ) {}
    public record TrailWaymarker(
            long id,
            String name,
            String description,
            Double latitude,
            Double longitude
    ){}

}
