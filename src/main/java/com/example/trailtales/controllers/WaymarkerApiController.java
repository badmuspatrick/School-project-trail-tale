package com.example.trailtales.controllers;

// No longer retrieving waymarkers belonging to a specific trail, so a new endpoint is needed

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

import java.util.List;

@RestController
public class WaymarkerApiController {
    private final JdbcTemplate jdbc;

    public WaymarkerApiController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Lists waymarker pertinent data, and attaches starting trails to each waymarker
    @GetMapping("/api/waymarkers")
    public List<WaymarkerSummary> listWaymarkers() {

        Map<Long, List<StartingTrail>> startingTrails = getStartingTrails();

        String sql = """
                SELECT w.id, w.name, w.description, w.latitude, w.longitude, w.image_path,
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
                startingTrails.getOrDefault(row.getLong("id"), List.of())
        ));
    }

    public record WaymarkerSummary(
            long id,
            String name,
            String description,
            Double latitude,
            Double longitude,
            String imagePath,
            String location,
            List<StartingTrail> startingTrails // Trails that stem from this waymarker
    ) {}

    public record StartingTrail(
            long id,
            String name,
            String imagePath,
            String location,
            long waymarkerCount
    ) {}


    // Groups starting trails by waymarker ID
    private Map<Long, List<StartingTrail>> getStartingTrails() {
        // Retrieve trails where the waymarker is the first point on the trail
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

        // waymarker ID is the key and the lists of starting trails are the value
        Map<Long, List<StartingTrail>> startingTrails = new HashMap<>();

        jdbc.query(sql, row -> {
            long waymarkerId = row.getLong("waymarker_id");

            // Data needed for the map popup
            StartingTrail trail = new StartingTrail(
                    row.getLong("id"),
                    row.getString("name"),
                    row.getString("image_path"),
                    row.getString("location"),
                    row.getLong("waymarker_count")
            );

            // Initialise an empty list to store trails for a waymarker
            if (!startingTrails.containsKey(waymarkerId)) {
                startingTrails.put(waymarkerId, new ArrayList<>());
            }
            // Add the trail to the waymarker's list
            startingTrails.get(waymarkerId).add(trail);
        });

        return startingTrails;
    }
}
