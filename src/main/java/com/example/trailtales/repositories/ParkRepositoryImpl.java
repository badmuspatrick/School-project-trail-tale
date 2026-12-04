
package com.example.trailtales.repositories;

import com.example.trailtales.models.Park;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import java.sql.PreparedStatement;
import java.sql.Statement;

import java.util.List;
import java.util.Optional;

@Repository
public class ParkRepositoryImpl implements ParkRepository {

    private final JdbcTemplate jdbc;
    private final RowMapper<Park> parkMapper;

    public ParkRepositoryImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;

        this.parkMapper = (rs, rowNumber) -> new Park(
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
    public List<Park> findAll() {
        String sql = """
                SELECT id, name, location, description,
                       image_path, latitude, longitude
                FROM parks
                ORDER BY id
                """;

        return jdbc.query(sql, parkMapper);
    }

    @Override
    public Optional<Park> findById(Integer id) {
        if (id == null) {
            return Optional.empty();
        }

        String sql = """
                SELECT id, name, location, description,
                       image_path, latitude, longitude
                FROM parks
                WHERE id = ?
                """;

        try {
            Park park = jdbc.queryForObject(sql, parkMapper, id);
            return Optional.ofNullable(park);

        } catch (EmptyResultDataAccessException exception) {
            return Optional.empty();
        }
    }

    @Override
    public Park save(Park park) {

        if (park.getId() == null) {
            insert(park);
        } else {
            update(park);
        }

        return park;
    }

    private void insert(Park park) {

        String sql = """
            INSERT INTO parks
                (name, location, description,
                 image_path, latitude, longitude)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        jdbc.update(
                sql,
                park.getName(),
                park.getLocation(),
                park.getDescription(),
                park.getImagePath(),
                park.getLatitude(),
                park.getLongitude()
        );
    }


    private void update(Park park) {

        String sql = """
            UPDATE parks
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
                park.getName(),
                park.getLocation(),
                park.getDescription(),
                park.getImagePath(),
                park.getLatitude(),
                park.getLongitude(),
                park.getId()
        );
    }

    @Override
    public void delete(Park park) {

        String sql = "DELETE FROM parks WHERE id = ?";

        jdbc.update(sql, park.getId());
    }
}
