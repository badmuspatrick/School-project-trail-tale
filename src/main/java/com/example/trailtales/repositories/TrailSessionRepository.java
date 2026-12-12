package com.example.trailtales.repositories;

import com.example.trailtales.models.TrailSession;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class TrailSessionRepository {
    private final JdbcTemplate jdbc;

    // A trail session is stored in the DB to keep track for the specified user
    public void createTrailSession(Long userId, Integer trailId) {
        String sql = """
                INSERT INTO user_trail_sessions
                (user_id, trail_id)
                VALUES (?, ?)
                """;

        jdbc.update(sql, userId, trailId);
    }

    // Retrieves a user's current trail session
    public Optional<TrailSession> findTrailSession(Long userId) {
        String sql = """
                SELECT user_id, trail_id, started_at, paused
                FROM user_trail_sessions
                WHERE user_id = ?
                """;
        List<TrailSession> results = jdbc.query(sql,(rs, rowNumber) -> new TrailSession(
                rs.getLong("user_id"),
                rs.getInt("trail_id"),
                rs.getObject("started_at", LocalDateTime.class),
                rs.getBoolean("paused")
                ),
                userId
        );

        // Check if one exists
        if (results.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(results.get(0));
    }

    // Update whether the user's trail session gets paused (if they leave the trail)
    public int updatePausedStatus(Long userId, boolean paused) {
        String sql = """
                UPDATE user_trail_sessions
                SET paused = ?
                WHERE user_id = ?
                """;
        return jdbc.update(sql, paused, userId);
    }

    // Remove a current trail session with no impact on a user's collection
    public int deleteTrailSession(Long userId) {
        String sql = """
                DELETE FROM user_trail_sessions
                WHERE user_id = ?
                """;
        return jdbc.update(sql, userId);
    }

    // Count every waymarker rather than retrieving every single waymarker object to check
    //... if a trail has waymarkers
    public boolean trailHasWaymarkers(Integer trailId) {
        String sql = """
                SELECT COUNT(*)
                FROM trail_waymarkers
                WHERE trail_id = ?
                """;
        Integer count = jdbc.queryForObject(
                sql, Integer.class, trailId
        );

        return count != null && count > 0;
    }
}
