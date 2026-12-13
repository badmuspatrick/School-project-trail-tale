package com.example.trailtales.repositories;

import com.example.trailtales.models.WaymarkerScanCount;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

// All the SQL for the waymarker_scans table lives here.
// Uses JdbcTemplate in the same way as WaymarkerCollectionRepository.
// JdbcTemplate guide: https://docs.spring.io/spring-framework/reference/data-access/jdbc/core.html
@Repository
@RequiredArgsConstructor
public class WaymarkerScanRepository {

    private final JdbcTemplate jdbc;

    // Saves one scan. userId can be null, which means a guest (not logged in) scanned the waymarker.
    // scanned_at is filled in automatically by the database (DEFAULT CURRENT_TIMESTAMP).
    public void recordScan(Integer waymarkerId, Long userId) {
        String sql = "INSERT INTO waymarker_scans (waymarker_id, scanned_by_user_id) VALUES (?, ?)";

        jdbc.update(sql, waymarkerId, userId);
    }

    // Returns how many times a single waymarker has been scanned in total
    public int countScansForWaymarker(Integer waymarkerId) {
        String sql = "SELECT COUNT(*) FROM waymarker_scans WHERE waymarker_id = ?";
        Integer count = jdbc.queryForObject(sql, Integer.class, waymarkerId);

        // queryForObject can give back null, so treat that as "no scans"
        return count == null ? 0 : count;
    }

    // Returns every waymarker on a trail (in trail order) with its total number of scans
    // and the number of different logged-in users who scanned it.
    // A LEFT JOIN is used so waymarkers that have never been scanned are still listed, with a count of 0.
    // Help from: https://www.w3schools.com/sql/sql_join_left.asp
    // and https://www.w3schools.com/sql/sql_groupby.asp
    public List<WaymarkerScanCount> findScanCountsForTrail(long trailId) {
        // COUNT(DISTINCT ...) counts each user only once, and it skips NULL values,
        // so guest scans (scanned_by_user_id is NULL) are automatically left out of the unique count.
        // https://mariadb.com/kb/en/count-distinct/
        String sql = """
                SELECT w.id, w.name, tw.trail_order,
                       COUNT(s.scan_id) AS scan_count,
                       COUNT(DISTINCT s.scanned_by_user_id) AS unique_users
                FROM trail_waymarkers tw
                JOIN waymarkers w ON w.id = tw.waymarker_id
                LEFT JOIN waymarker_scans s ON s.waymarker_id = w.id
                WHERE tw.trail_id = ?
                GROUP BY w.id, w.name, tw.trail_order
                ORDER BY tw.trail_order
                """;

        // Turn each row of the result into a WaymarkerScanCount object
        return jdbc.query(sql,
                (rs, rowNumber) -> new WaymarkerScanCount(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("trail_order"),
                        rs.getInt("scan_count"),
                        rs.getInt("unique_users")
                ),
                trailId
        );
    }
}
