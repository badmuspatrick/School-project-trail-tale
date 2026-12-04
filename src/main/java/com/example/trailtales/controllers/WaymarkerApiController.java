package com.example.trailtales.controllers;

// No longer retrieving waymarkers belonging to a specific trail, so a new endpoint is needed

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class WaymarkerApiController {
    private final JdbcTemplate jdbc;

    public WaymarkerApiController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/api/waymarkers")
    public List<WaymarkerSummary> listWaymarkers() {
        String sql = """
                SELECT id, name, description, latitude, longitude, image_path
                FROM waymarkers
                ORDER BY name, id
                """;

        return jdbc.query(sql, (row, rowNumber) -> new WaymarkerSummary(
                row.getLong("id"),
                row.getString("name"),
                row.getString("description"),
                row.getObject("latitude", Double.class),
                row.getObject("longitude", Double.class),
                row.getString("image_path")
        ));
    }

    public record WaymarkerSummary(
            long id,
            String name,
            String description,
            Double latitude,
            Double longitude,
            String imagePath
    ) {}
}
