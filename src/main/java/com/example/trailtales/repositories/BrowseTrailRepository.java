package com.example.trailtales.repositories;

import java.util.List;
import java.util.Optional;
import java.sql.Statement;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.support.GeneratedKeyHolder;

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
    public List<TrailSummary> findLocationId(long locationId) {
        String sql = """
               SELECT id, name
               FROM trails
               WHERE location_id = ?
               ORDER BY name, id
               """;
        return jdbc.query(sql,(
                row, rowNumber) -> new TrailSummary(
                        row.getLong("id"),
                            row.getString("name")
            ),locationId
        );
    }
    public Optional<Long> findAssignedLocationId(String username) {
        String sql = """
                SELECT location_id
                FROM users
                WHERE username = ?
                    AND enabled = TRUE
                    AND location_id IS NOT NULL
                """;
        return jdbc.query(sql, (row, rowNumber) ->
                row.getLong("location_id"), username)
                .stream().findFirst();
    }
    public List<LocationOption> findLocations() {
        return jdbc.query(
                "SELECT id, name FROM locations ORDER BY name, id",
                (row, rowNumber) -> new LocationOption(
                        row.getLong("id"),
                        row.getString("name")
                )
        );
    }
    public record LocationOption(long id, String name) {}

    public Optional<TrailDetails> findDetailsById(long id) {
        String sql = """
               SELECT t.id, t.name, t.description, l.location AS location,
                   (SELECT COUNT(*) FROM trail_waymarkers tw
                   WHERE tw.trail_id = t.id) AS waymarker_count
               FROM trails t
               JOIN locations l ON l.id = t.location_id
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
    public Optional<TrailDetails> findDetailsByIdAndLocation(long trailId, long locationId) {
        String sql = """
                SELECT t.id, t.name, t.description, l.location as location,
                        (SELECT COUNT(*)
                        FROM trail_waymarkers tw
                        WHERE tw.trail_id = t.id) AS waymarker_count
                FROM trails t
                JOIN locations l ON l.id = t.location_id
                WHERE t.id = ? AND t.location_id = ?
                """;
        return jdbc.query(
                sql,
                (row, rowNumber) -> new TrailDetails(
                        row.getLong("id"),
                        row.getString("name"),
                        row.getString("description"),
                        row.getString("location"),
                        row.getLong("waymarker_count")
                ),
                trailId,
                locationId
        ).stream().findFirst();
    }
    public List<TrailWaymarker> findWaymarkersByTrailId(long trailId) {
        String sql = """
                SELECT id, name, description, latitude, longitude
                FROM trail_waymarkers tw
                JOIN waymarkers w on w.id = tw.waymarker_id
                WHERE tw.trail_id = ?
                ORDER BY tw.trail_order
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
    public long createTrail(long locationId, String name, String description, String imagePath) {
        String sql = """
                INSERT INTO trails (location_id, name, description, image_path)
                VALUES (?, ?, ?, ?)
                """;

        var keyHolder = new GeneratedKeyHolder();

        jdbc.update(connection ->{
            var statement  = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1, locationId);
            statement.setString(2, name);
            statement.setString(3, description);
            statement.setString(4, imagePath);
            return statement;
        }, keyHolder);
        return keyHolder.getKey().longValue();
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
