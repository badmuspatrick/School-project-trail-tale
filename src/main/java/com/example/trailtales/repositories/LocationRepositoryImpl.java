
package com.example.trailtales.repositories;

import com.example.trailtales.models.Location;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;


import java.util.List;
import java.util.Optional;

@Repository
public class LocationRepositoryImpl implements LocationRepository {

    private final JdbcTemplate jdbc;
    private final RowMapper<Location> locationMapper;

    public LocationRepositoryImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;

        this.locationMapper = (rs, rowNumber) -> new Location(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("location"),
                rs.getString("description"),
                rs.getString("image_path"),
                rs.getObject("latitude", Double.class),
                rs.getObject("longitude", Double.class)
        );
    }

    @Override
    public List<Location> findAll() {
        String sql = """
                SELECT id, name, location, description,
                       image_path, latitude, longitude
                FROM locations
                ORDER BY id
                """;

        return jdbc.query(sql, locationMapper);
    }

    //chatgpt was used here to help me if the location doesnt exist
    //what am i supposed to return
    @Override
    public Optional<Location> findById(Integer id) {
        if (id == null) {
            return Optional.empty();
        }

        String sql = """
                SELECT id, name, location, description,
                       image_path, latitude, longitude
                FROM locations
                WHERE id = ?
                """;

        try {
            Location location = jdbc.queryForObject(sql, locationMapper, id);
            return Optional.ofNullable(location);

        } catch (EmptyResultDataAccessException exception) {
            return Optional.empty();
        }
    }

    @Override
    public Location save(Location location) {

        if (location.getId() == null) {
            insert(location);
        } else {
            update(location);
        }

        return location;
    }

    private void insert(Location location) {

        String sql = """
            INSERT INTO locations
                (name, location, description,
                 image_path, latitude, longitude)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        jdbc.update(
                sql,
                location.getName(),
                location.getLocation(),
                location.getDescription(),
                location.getImagePath(),
                location.getLatitude(),
                location.getLongitude()
        );
    }


    private void update(Location location) {

        String sql = """
            UPDATE locations
            SET name = ?,
                location = ?,
                description = ?,
                image_path = ?,
                latitude = ?,
                longitude = ?
            WHERE id = ?
            """;

        jdbc.update(
                sql,
                location.getName(),
                location.getLocation(),
                location.getDescription(),
                location.getImagePath(),
                location.getLatitude(),
                location.getLongitude(),
                location.getId()
        );
    }

    @Override
    public void delete(Location location) {

        String sql = "DELETE FROM locations WHERE id = ?";

        jdbc.update(sql, location.getId());
    }

    //chatgpt helped in preventing location deletion thats being used
    //this finds if location is being referenced in other tables
    @Override
    public boolean hasRelatedRecords(Integer id) {
        String sql = """
        SELECT
            EXISTS (SELECT 1 FROM users WHERE location_id = ?)
            OR EXISTS (SELECT 1 FROM trails WHERE location_id = ?)
            OR EXISTS (SELECT 1 FROM waymarkers WHERE location_id = ?)
        """;

        return jdbc.queryForObject(sql, Boolean.class, id, id, id);
    }
}
