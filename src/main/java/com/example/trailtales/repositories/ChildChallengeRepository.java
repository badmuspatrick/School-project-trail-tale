package com.example.trailtales.repositories;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

// SQL for the child_challenge_completions table (Child Mode game on the waymarker page).
// Uses JdbcTemplate like the other repositories in this project.
// JdbcTemplate guide: https://docs.spring.io/spring-framework/reference/data-access/jdbc/core.html
@Repository
@RequiredArgsConstructor
public class ChildChallengeRepository {

    private final JdbcTemplate jdbc;

    // Has this user already finished the Child Mode missions for this waymarker?
    public boolean hasCompleted(Long userId, Integer waymarkerId) {
        String sql = "SELECT COUNT(*) FROM child_challenge_completions WHERE user_id = ? AND waymarker_id = ?";
        Integer count = jdbc.queryForObject(sql, Integer.class, userId, waymarkerId);
        return count != null && count > 0;
    }

    // Saves that the user finished the missions and how many points they earned for it.
    // The table's UNIQUE key stops the same user and waymarker being saved twice.
    public void recordCompletion(Long userId, Integer waymarkerId, int pointsEarned) {
        String sql = "INSERT INTO child_challenge_completions (user_id, waymarker_id, points_earned) VALUES (?, ?, ?)";
        jdbc.update(sql, userId, waymarkerId, pointsEarned);
    }

    // All the bonus points a user has earned from Child Mode missions.
    // COALESCE turns NULL (no rows yet) into 0: https://mariadb.com/kb/en/coalesce/
    public int totalBonusPoints(Long userId) {
        String sql = "SELECT COALESCE(SUM(points_earned), 0) FROM child_challenge_completions WHERE user_id = ?";
        Integer total = jdbc.queryForObject(sql, Integer.class, userId);
        return total == null ? 0 : total;
    }
}
