package com.example.trailtales.repositories;

import com.example.trailtales.models.WaymarkerSummary;
import com.example.trailtales.models.StartingTrail;
import com.example.trailtales.models.StartingTrailAssociation;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

// Retrieves waymarker and starting trail information from DB
@Repository
public class WaymarkerMapRepository {

    private final JdbcTemplate jdbc;

    public WaymarkerMapRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Retrieve all waymarkers in a single query without their trail relationships
    public List<WaymarkerSummary> findAllWaymarkers() {

        String sql = """
                SELECT w.id, w.name, w.description,
                       w.latitude, w.longitude, w.image_path,
                       CONCAT(l.name, ', ', l.location) AS location
                FROM waymarkers w
                JOIN locations l ON w.location_id = l.id
                ORDER BY w.name, w.id
                """;

        return jdbc.query(sql, (row, rowNumber) -> new WaymarkerSummary(
                row.getLong("id"),
                row.getString("name"),
                row.getString("description"),
                row.getObject("latitude", Double.class),
                row.getObject("longitude", Double.class),
                row.getString("image_path"),
                row.getString("location"),
                List.of()
        ));
    }

    // Retrieve all trail starting points in a single query
    public List<StartingTrailAssociation> findAllStartingTrails() {

        String sql = """
                SELECT tw.waymarker_id,
                       t.id,
                       t.name,
                       t.image_path,
                       CONCAT(l.name, ', ', l.location) AS location,
                       (SELECT COUNT(*)
                        FROM trail_waymarkers tw2
                        WHERE tw2.trail_id = t.id) AS waymarker_count
                FROM trail_waymarkers tw
                JOIN trails t ON tw.trail_id = t.id
                JOIN locations l ON t.location_id = l.id
                WHERE tw.trail_order = 1
                ORDER BY t.name, t.id
                """;

        return jdbc.query(sql, (row, rowNumber) ->
                new StartingTrailAssociation(
                        row.getLong("waymarker_id"),
                        new StartingTrail(
                                row.getLong("id"),
                                row.getString("name"),
                                row.getString("image_path"),
                                row.getString("location"),
                                row.getLong("waymarker_count") // Total number of waymarkers belonging to each trail
                        )
                )
        );
    }
}