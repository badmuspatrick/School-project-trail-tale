package com.example.trailtales.repositories;

import com.example.trailtales.models.Waymarker;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class WaymarkerRepository {

    private final JdbcTemplate jdbc;

    public Optional<Waymarker> findWaymarkerByAccessCode(String accessCode) {
        List<Waymarker> waymarkerList = jdbc.query(
                "SELECT * FROM waymarkers WHERE access_code = ?",
                (rs, rowNumber) -> {
                    Waymarker waymarker = new Waymarker();

                    waymarker.setId(rs.getInt("id"));
                    waymarker.setName(rs.getString("name"));
                    waymarker.setAccessCode(rs.getString("access_code"));
                    waymarker.setDescription(rs.getString("description"));
                    waymarker.setAdultDescription(rs.getString("adult_description"));
                    waymarker.setImagePath(rs.getString("image_path"));
                    waymarker.setLatitude(rs.getDouble("latitude"));
                    waymarker.setLongitude(rs.getDouble("longitude"));

                    return waymarker;
                },
                accessCode
        );

        return waymarkerList.stream().findFirst();
    }

    //reads & finds all available waymarkers
    public List<Waymarker> findAll() {
        String sql = """
            SELECT id, name, description, access_code,
                   latitude, longitude, image_path
            FROM waymarkers
            ORDER BY id
            """;

        return jdbc.query(sql, (rs, rowNum) -> {
            Waymarker waymarker = new Waymarker();

            waymarker.setId(rs.getInt("id"));
            waymarker.setName(rs.getString("name"));
            waymarker.setDescription(rs.getString("description"));
            waymarker.setAccessCode(rs.getString("access_code"));
            waymarker.setLatitude(rs.getObject("latitude", Double.class));
            waymarker.setLongitude(rs.getObject("longitude", Double.class));
            waymarker.setImagePath(rs.getString("image_path"));

            return waymarker;
        });
    }

    public List<Waymarker> findByLocationId(Long locationId) {
        String sql = """
        SELECT id, name, description, access_code,
               latitude, longitude, image_path
        FROM waymarkers
        WHERE location_id = ?
        ORDER BY id
        """;

        return jdbc.query(sql, (rs, rowNum) -> {
            Waymarker waymarker = new Waymarker();

            waymarker.setId(rs.getInt("id"));
            waymarker.setName(rs.getString("name"));
            waymarker.setDescription(rs.getString("description"));
            waymarker.setAccessCode(rs.getString("access_code"));
            waymarker.setLatitude(rs.getObject("latitude", Double.class));
            waymarker.setLongitude(rs.getObject("longitude", Double.class));
            waymarker.setImagePath(rs.getString("image_path"));

            return waymarker;
        }, locationId);
    }

    public List<Waymarker> findAllWaymarkers() {
        List<Waymarker> waymarkerList = jdbc.query(
                "SELECT * FROM waymarkers ORDER BY id",
                (rs, rowNumber) -> {
                    Waymarker waymarker = new Waymarker();

                    waymarker.setId(rs.getInt("id"));
                    waymarker.setName(rs.getString("name"));
                    waymarker.setAccessCode(rs.getString("access_code"));
                    waymarker.setDescription(rs.getString("description"));
                    waymarker.setAdultDescription(rs.getString("adult_description"));
                    waymarker.setImagePath(rs.getString("image_path"));
                    waymarker.setLatitude(rs.getDouble("latitude"));
                    waymarker.setLongitude(rs.getDouble("longitude"));

                    return waymarker;
                }
        );

        return waymarkerList;
    }


    public void create(Waymarker waymarker, Integer locationId) {

        String sql = """
            INSERT INTO waymarkers
                (location_id, name, description, adult_description,
                 access_code, latitude, longitude, image_path)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        jdbc.update(
                sql,
                locationId,
                waymarker.getName(),
                waymarker.getDescription(),
                waymarker.getAdultDescription(),
                waymarker.getAccessCode(),
                waymarker.getLatitude(),
                waymarker.getLongitude(),
                waymarker.getImagePath()
        );
    }

    public Waymarker findById(Integer id) {
        String sql = """
        SELECT * FROM waymarkers WHERE id = ?
        """;

        return jdbc.queryForObject(sql, (rs, rowNum) -> {
            Waymarker waymarker = new Waymarker();

            waymarker.setId(rs.getInt("id"));
            waymarker.setName(rs.getString("name"));
            waymarker.setDescription(rs.getString("description"));
            waymarker.setAdultDescription(rs.getString("adult_description"));
            waymarker.setAccessCode(rs.getString("access_code"));
            waymarker.setLatitude(rs.getObject("latitude", Double.class));
            waymarker.setLongitude(rs.getObject("longitude", Double.class));
            waymarker.setImagePath(rs.getString("image_path"));

            return waymarker;
        }, id);
    }

    public Integer findLocationId(Integer waymarkerId) {
        String sql = "SELECT location_id FROM waymarkers WHERE id = ?";

        return jdbc.queryForObject(sql, Integer.class, waymarkerId);
    }

    public void update(Integer id, Waymarker waymarker, Integer locationId) {
        String sql = """
        UPDATE waymarkers
        SET location_id = ?,
            name = ?,
            description = ?,
            adult_description = ?,
            access_code = ?,
            latitude = ?,
            longitude = ?,
            image_path = ?
        WHERE id = ?
        """;

        jdbc.update(sql,
                locationId,
                waymarker.getName(),
                waymarker.getDescription(),
                waymarker.getAdultDescription(),
                waymarker.getAccessCode(),
                waymarker.getLatitude(),
                waymarker.getLongitude(),
                waymarker.getImagePath(),
                id);
    }

    //chatgpt helped me make sure i delete a waymarker
    //when its not referenced by other tables
    public boolean hasRelatedRecords(Integer id) {
        String sql = """
        SELECT
            EXISTS (SELECT 1 FROM trail_waymarkers WHERE waymarker_id = ?)
            OR EXISTS (SELECT 1 FROM waymarker_issue_reports WHERE waymarker_id = ?)
            OR EXISTS (SELECT 1 FROM user_waymarker_collections WHERE waymarker_id = ?)
            OR EXISTS (SELECT 1 FROM waymarker_scans WHERE waymarker_id = ?)
            OR EXISTS (SELECT 1 FROM child_challenge_completions WHERE waymarker_id = ?)
        """;

        return jdbc.queryForObject(sql, Boolean.class, id, id, id, id, id);

    }
    public void deleteById(Integer id) {
        String sql = "DELETE FROM waymarkers WHERE id = ?";

        jdbc.update(sql, id);
    }

    public boolean existsById(Integer id) {
        String sql = "SELECT COUNT(*) FROM waymarkers WHERE id = ?";

        return jdbc.queryForObject(sql, Integer.class, id) > 0;
    }
}
