package com.example.trailtales.repositories;

import java.util.List;
import java.util.Optional;
import java.sql.Statement;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.support.GeneratedKeyHolder;

@Repository
public class BrowseTrailRepository {
    private final JdbcTemplate jdbc;

    public BrowseTrailRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }
    // The homepage panel (browser.js) needs each trail's location, waymarker count and image,
    // not just its id and name, otherwise the trail cards show "undefined waymarkers".
    // Both queries below share these columns and the same row mapper so they stay in step.
    // AI-GENERATED (Claude Code, Claude Opus 5.5): the shared SQL, the waymarker count subquery and the row mapper below.
    // Code review by Patrick:
    // - I checked the table and column names against trailtales.sql, and that findAll and findLocationId are
    //   called from BrowseTrailController and AdminTrailController.
    // - I ran BrowseTrailRepositoryTests (2 tests) and checked the trail cards on the homepage.
    // - Error handling: a trail with no waymarkers counts as 0, and locationId is passed with ?.
    private static final String TRAIL_SUMMARY_COLUMNS = """
            SELECT t.id, t.name, l.location, t.image_path,
            (SELECT COUNT(*)
             FROM trail_waymarkers tw
             WHERE tw.trail_id = t.id) AS waymarker_count
            FROM trails t
            JOIN locations l ON l.id = t.location_id
            """;

    private static final RowMapper<TrailSummary> TRAIL_SUMMARY_MAPPER = (row, rowNumber) -> new TrailSummary(
            row.getLong("id"),
            row.getString("name"),
            row.getString("location"),
            row.getLong("waymarker_count"),
            row.getString("image_path")
    );

    public List<TrailSummary> findAll() {
        return jdbc.query(TRAIL_SUMMARY_COLUMNS + " ORDER BY t.name, t.id", TRAIL_SUMMARY_MAPPER);
    }

    public List<TrailSummary> findLocationId(long locationId) {
        return jdbc.query(TRAIL_SUMMARY_COLUMNS + " WHERE t.location_id = ? ORDER BY t.name, t.id",
                TRAIL_SUMMARY_MAPPER, locationId);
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
               SELECT t.id, t.name, t.description, t.image_path, l.location AS location,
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
                        row.getLong("waymarker_count"),
                        row.getString("image_path")
                ), id).stream().findFirst();

    }
    public Optional<TrailDetails> findDetailsByIdAndLocation(long trailId, long locationId) {
        String sql = """
                SELECT t.id, t.name, t.description, t.image_path, l.location as location,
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
                        row.getLong("waymarker_count"),
                        row.getString("image_path")
                ),
                trailId,
                locationId
        ).stream().findFirst();
    }
    public List<TrailWaymarker> findWaymarkersByTrailId(long trailId) {
        String sql = """
                SELECT w.id, w.name, w.description, w.latitude, w.longitude, w.image_path, tw.trail_order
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
                row.getObject("longitude", Double.class),
                row.getString("image_path"),
                row.getInt("trail_order")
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
    public Optional<TrailForEdit> findTrailForEdit(long trailId, Long assignedLocationId) {
        String sql = """
                SELECT t.id, t.name, t.description, l.name AS location_name, t.image_path
                FROM trails t
                JOIN locations l ON l.id = t.location_id
                WHERE t.id = ?
                """;
        Object[] parameters = {trailId};

        if (assignedLocationId != null) {
            sql += "AND t.location_id = ?";
            parameters = new Object[] {trailId, assignedLocationId};
        }
        return jdbc.query(sql, (row, rowNumber) -> new TrailForEdit(
                row.getLong("id"),
                row.getString("name"),
                row.getString("description"),
                row.getString("location_name"),
                row.getString("image_path")
        ), parameters).stream().findFirst();
    }
    public int deleteTrail(long trailId, Long assignedLocationId) {
        String sql = """
                DELETE FROM trails
                WHERE id = ?
                """;

        if (assignedLocationId != null) {
            sql += "AND location_id = ?";
            return jdbc.update(sql, trailId, assignedLocationId);
        }
        return jdbc.update(sql, trailId);
    }

    public int updateTrail(
            long trailId,
            String name,
            String description,
            String imagePath,
            Long assignedLocationId
    ) {
        String sql = """
                UPDATE trails
                SET name = ?,
                description = ?,
                image_path = ?
                WHERE id = ?
                """;
        if (assignedLocationId != null) {
            sql += " AND location_id = ?";

            return jdbc.update(sql, name, description, imagePath, trailId, assignedLocationId);
        }
        return jdbc.update(sql, name, description, imagePath, trailId);
    }
    public record TrailForEdit(
            long id,
            String name,
            String description,
            String locationName,
            String imagePath
    ) {}
    // id and name are used by the admin trails page; location, waymarkerCount and imagePath
    // are used by the homepage panel (GET /api/trails)
    public record TrailSummary(long id,
                               String name,
                               String location,
                               long waymarkerCount,
                               String imagePath) {}

    public record TrailDetails(
            long id,
            String name,
            String description,
            String location,
            long waymarkerCount,
            // Task #103: shown as the photo at the top of the trail page (can be null)
            String imagePath
    ) {}
    public record TrailWaymarker(
            long id,
            String name,
            String description,
            Double latitude,
            Double longitude,
            // Task #103: the trail page shows each stop's photo and number.
            // trail-details.js already used trailOrder for the map labels, but it was
            // missing here, so the labels said "undefined . Old Oak Tree".
            String imagePath,
            int trailOrder
    ){}

}
