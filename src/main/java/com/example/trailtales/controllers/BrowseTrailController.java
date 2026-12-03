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
                SELECT t.id, t.name, t.location,
                (SELECT COUNT(*)
                FROM waymarkers w
                WHERE w.trail_id = t.id) AS waymarker_count
                FROM trails t
                ORDER by t.name, t.id
                """;
        return jdbc.query(sql, (row, rowNumber) -> new TrailSummary(
                row.getLong("id"),
                row.getString("name"),
                row.getString("location"),
                row.getLong("waymarker_count")
        ));
    }
    // Dan: I just changed w.id to w.trail_id because we now have a foreign key
    @GetMapping("/api/trails/{id}")
    public TrailDetails getTrailDetails(@PathVariable("id") long id) {
        String sql = """
            SELECT t.id, t.name, t.description, t.location,
            (SELECT COUNT(*)
            FROM waymarkers w
            WHERE w.trail_id = t.id) AS waymarker_count
            FROM trails t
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

    // Extended Gak's trail summary record to have location and waymarkerCount
    public record TrailSummary(long id,
                               String name,
                               String location,
                               long waymarkerCount) {}

    @GetMapping("/api/trails/{id}/waymarkers")
        public List<TrailWaymarker> listWaymarkers(@PathVariable("id") long trailId) {
            String sql = """
                SELECT id, name, description, access_code, latitude, longitude, trail_order
                FROM waymarkers
                WHERE trail_id = ?
                ORDER BY trail_order
                """;
            return jdbc.query(sql, (row, rowNumber) -> new TrailWaymarker(
                    row.getLong("id"),
                    row.getString("name"),
                    row.getString("description"),
                    row.getString("access_code"),
                    row.getObject("latitude", Double.class),
                    row.getObject("longitude", Double.class),
                    row.getInt("trail_order")
                    ),
                    trailId
                    );
    
    }
    public record TrailWaymarker(
            long id,
            String name,
            String description,
            String accessCode,
            Double latitude,
            Double longitude,
            int trailOrder
    ){}
    }
