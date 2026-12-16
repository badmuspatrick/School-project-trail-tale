package com.example.trailtales.repositories;

import com.example.trailtales.models.Waymarker;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// I had to recreate a separate JDBC repository for now, because the current one
// is a JPA repository which is not allowed.

// We use ID to create a separate page rather than using access_code.
// This can go back into WaymarkerRepository when it gets changed to jdbc.
@Repository
@RequiredArgsConstructor
public class WaymarkerViewRepository {
    private final JdbcTemplate jdbc;

    public Optional<Waymarker> findById(Integer id) {
        String sql = """
                SELECT id, name, description, adult_description, latitude, longitude,
                image_path
                FROM waymarkers
                WHERE id = ?
                """;
        return jdbc.query(sql, (row, rowNumber) -> {
            Waymarker waymarker = new Waymarker();

            // We dont want to retrieve the access_code for this one.
            waymarker.setId(row.getInt("id"));
            waymarker.setName(row.getString("name"));
            waymarker.setDescription(row.getString("description"));
            waymarker.setAdultDescription(row.getString("adult_description"));
            waymarker.setLatitude(row.getObject("latitude", Double.class));
            waymarker.setLongitude(row.getObject("longitude", Double.class));
            waymarker.setImagePath(row.getString("image_path"));
            // trail_order now lives in trail_waymarkers and depends on which trail you are on,
            // so it is not loaded here (this page is not tied to a single trail).

            return waymarker;
        }, id).stream().findFirst();
    }
}
