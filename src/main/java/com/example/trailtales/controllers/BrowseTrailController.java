package com.example.trailtales.controllers;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BrowseTrailController {
    private final JdbcTemplate jdbc;
    public BrowseTrailController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }
    @GetMapping("/api/trails")
    public List<TrailSummary> listTrails() {
        return jdbc.query(
                "SELECT id, name FROM trails ORDER BY name, id",
                (row, rowNumber) -> new TrailSummary(
                        row.getLong("id"),
                        row.getString("name")
                )
        );
    }
    public record TrailSummary(long id, String name) {}
}
