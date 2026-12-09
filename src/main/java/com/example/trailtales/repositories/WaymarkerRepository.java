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
}
