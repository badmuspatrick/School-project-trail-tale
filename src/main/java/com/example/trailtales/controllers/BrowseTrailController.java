package com.example.trailtales.controllers;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class BrowseTrailController {
    private final JdbcTemplate jdbc;
    public BrowseTrailController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }
    @GetMapping("/api/trails")
    public List<TrailSummary> listTrails() {
        String sql = """
                SELECT t.id, t.name, l.location, t.image_path,
                (SELECT COUNT(*)
                FROM trail_waymarkers tw
                WHERE tw.trail_id = t.id) AS waymarker_count
                FROM trails t
                JOIN locations l ON l.id = t.location_id
                ORDER by t.name, t.id
                """;
        return jdbc.query(sql, (row, rowNumber) -> new TrailSummary(
                row.getLong("id"),
                row.getString("name"),
                row.getString("location"),
                row.getLong("waymarker_count"),
                row.getString("image_path")
        ));
    }
    // Waymarkers link to trails through trail_waymarkers (which also holds trail_order),
    // and a trail's location text now lives in the locations table.
    @GetMapping("/api/trails/{id}")
    public TrailDetails getTrailDetails(@PathVariable("id") long id) {
        String sql = """
            SELECT t.id, t.name, t.description, l.location,
            (SELECT COUNT(*)
            FROM trail_waymarkers tw
            WHERE tw.trail_id = t.id) AS waymarker_count
            FROM trails t
            JOIN locations l ON l.id = t.location_id
            WHERE t.id = ?
            """;
        return jdbc.query(sql, (row, rowNumber) -> new TrailDetails(
                row.getLong("id"),
                row.getString("name"),
                row.getString("description"),
                row.getString("location"),
                row.getLong("waymarker_count")
        ),
                id).stream().findFirst().orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Trail not found")
            );
        }

        public record TrailDetails(
                long id, String name, String description, String location, long waymarkerCount
        ){}

    // Extended Gak's trail summary record to have location, waymarkerCount and imagePath
    public record TrailSummary(long id,
                               String name,
                               String location,
                               long waymarkerCount,
                               String imagePath) {}

    @GetMapping("/api/trails/{id}/waymarkers")
        public List<TrailWaymarker> listWaymarkers(@PathVariable("id") long trailId) {
            String sql = """
                SELECT w.id, w.name, w.description, w.latitude, w.longitude, w.image_path, tw.trail_order
                FROM trail_waymarkers tw
                JOIN waymarkers w ON w.id = tw.waymarker_id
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
                    ),
                    trailId
                    );
    
    }
    public record TrailWaymarker(
            long id,
            String name,
            String description,
            Double latitude,
            Double longitude,
            String imagePath,
            int trailOrder
    ){}
    }
