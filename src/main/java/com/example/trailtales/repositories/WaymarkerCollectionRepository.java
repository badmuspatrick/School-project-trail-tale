package com.example.trailtales.repositories;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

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
}
