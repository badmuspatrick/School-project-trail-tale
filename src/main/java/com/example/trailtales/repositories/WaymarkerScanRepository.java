package com.example.trailtales.repositories;

import com.example.trailtales.models.WaymarkerScanCount;
import com.example.trailtales.models.WaymarkerScanTotal;
import org.springframework.jdbc.core.RowMapper;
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
    // AI-GENERATED (Claude Code, Claude Opus 5.5): the LEFT JOIN query with the total and unique user counts.
    // Code review by Patrick:
    // - I checked the table and column names against trailtales.sql, and that the method is called from
    //   WaymarkerScanService for the admin trail details page.
    // - I ran WaymarkerScanRepositoryTests, which covers the trail order, zero scans and guest scans.
    // - Error handling: trailId is passed with ?, which prevents SQL injection. No matches gives an empty list.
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

    // ---------- Scan totals for every waymarker (not only the ones on a trail) ----------

    // AI-GENERATED (Claude Code, Claude Opus 5.5): the shared SQL, the subquery and the RowMapper in this section.
    // Code review by Patrick:
    // - I checked that the column names in the RowMapper match the names in the SELECT, and that both methods
    //   are called from WaymarkerScanService for the Waymarker scans page.
    // - I ran WaymarkerScanRepositoryTests, which covers one location, all locations and waymarkers not on a trail.
    // - Error handling: locationId is passed with ?, and a location with no waymarkers gives an empty list.
    // The start of the SQL is the same for both methods below, so it is written once here.
    // It starts FROM waymarkers (not trail_waymarkers), so waymarkers that are not on any trail are included.
    // The subquery counts how many trails each waymarker is on.
    private static final String SCAN_TOTALS_SQL = """
            SELECT w.id, w.name,
                   (SELECT COUNT(*) FROM trail_waymarkers tw WHERE tw.waymarker_id = w.id) AS trail_count,
                   COUNT(s.scan_id) AS scan_count,
                   COUNT(DISTINCT s.scanned_by_user_id) AS unique_users
            FROM waymarkers w
            LEFT JOIN waymarker_scans s ON s.waymarker_id = w.id
            """;

    // Most scanned waymarkers first, then by name so the order is always the same
    private static final String SCAN_TOTALS_GROUP_AND_ORDER = """
            GROUP BY w.id, w.name
            ORDER BY scan_count DESC, w.name, w.id
            """;

    // Turns one row of the result into a WaymarkerScanTotal object.
    // A RowMapper is the "(rs, rowNumber) -> ..." part, stored so both methods can share it:
    // https://docs.spring.io/spring-framework/reference/data-access/jdbc/core.html#jdbc-JdbcTemplate-examples-query
    private static final RowMapper<WaymarkerScanTotal> SCAN_TOTAL_MAPPER = (rs, rowNumber) -> new WaymarkerScanTotal(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getInt("trail_count"),
            rs.getInt("scan_count"),
            rs.getInt("unique_users")
    );

    // Every waymarker at one location (park) with its scan totals. Used for admins, who look after one location.
    public List<WaymarkerScanTotal> findScanTotalsForLocation(long locationId) {
        String sql = SCAN_TOTALS_SQL + "WHERE w.location_id = ?\n" + SCAN_TOTALS_GROUP_AND_ORDER;

        return jdbc.query(sql, SCAN_TOTAL_MAPPER, locationId);
    }

    // Every waymarker at every location with its scan totals. Used for superusers, who can see all locations.
    public List<WaymarkerScanTotal> findScanTotalsForAllWaymarkers() {
        String sql = SCAN_TOTALS_SQL + SCAN_TOTALS_GROUP_AND_ORDER;

        return jdbc.query(sql, SCAN_TOTAL_MAPPER);
    }
}
