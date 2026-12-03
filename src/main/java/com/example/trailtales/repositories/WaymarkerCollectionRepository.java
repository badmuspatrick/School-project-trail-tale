package com.example.trailtales.repositories;

import com.example.trailtales.models.TrailCollection;
import com.example.trailtales.models.Waymarker;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class WaymarkerCollectionRepository {

    private final JdbcTemplate jdbc;

    // Query to see whether a user has collected a given waymarker already
    public boolean hasCollectedWaymarker(Long user_id, Integer waymarker_id) {
        String sql = "SELECT COUNT(*) FROM user_waymarker_collections WHERE " +
                "collected_by_user_id = ? AND waymarker_id = ?";
        Integer count = jdbc.queryForObject(sql, Integer.class, user_id, waymarker_id);
        return count != null && count > 0;
    }

    public void createCollectionRecord(Long user_id, Integer waymarker_id) {
        String sql = "INSERT INTO user_waymarker_collections (collected_by_user_id, waymarker_id) " +
                "VALUES (?, ?)";

        jdbc.update(sql, user_id, waymarker_id);
    }

    // Help from: https://www.w3schools.com/sql/sql_join.asp
    public List<Waymarker> findUserWaymarkerCollectedFromTrail(Long user_id, Integer trail_id) {
        String sql = """
                SELECT w.* FROM waymarkers w
                JOIN user_waymarker_collections c ON c.waymarker_id = w.id
                WHERE c.collected_by_user_id = ? AND w.trail_id = ?
                ORDER BY w.trail_order
                """;

        return jdbc.query(sql,
                (rs, rowNumber) -> {
                    Waymarker waymarker = new Waymarker();

                    waymarker.setId(rs.getInt("id"));
                    waymarker.setName(rs.getString("name"));
                    waymarker.setAccessCode(rs.getString("access_code"));
                    waymarker.setDescription(rs.getString("description"));
                    waymarker.setImagePath(rs.getString("image_path"));
                    waymarker.setLatitude(rs.getDouble("latitude"));
                    waymarker.setLongitude(rs.getDouble("longitude"));

                    return waymarker;
                },
                user_id,
                trail_id
        );
    }

    public List<TrailCollection> findCollectedTrails(Long user_id) {
        String sql = """
                SELECT t.id, t.name,
                (SELECT COUNT(*)
                FROM waymarkers w
                WHERE w.trail_id = t.id) AS total_count,
                (SELECT COUNT(*)
                FROM user_waymarker_collections c
                JOIN waymarkers w ON c.waymarker_id = w.id
                WHERE c.collected_by_user_id = ? AND w.trail_id = t.id) AS collected_count
                FROM trails t
                """;

        return jdbc.query(sql,
                (rs, rowNumber) -> {
                    TrailCollection trailCollection = new TrailCollection();

                    trailCollection.setId(rs.getInt("id"));
                    trailCollection.setName(rs.getString("name"));
                    trailCollection.setTotalCount(rs.getInt("total_count"));
                    trailCollection.setCollectedCount(rs.getInt("collected_count"));

                    return trailCollection;
                },
                user_id
        );
    }
}
