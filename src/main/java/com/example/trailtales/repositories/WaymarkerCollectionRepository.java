package com.example.trailtales.repositories;

import com.example.trailtales.models.TrailCollection;
import com.example.trailtales.models.TrailWaymarkerProgress;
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

    // SQL operation which takes a user ID and returns the count of waymarkers the user has collected
    public int countCollectedWaymarkers(Long user_id) {
        String sql = "SELECT COUNT(*) FROM user_waymarker_collections WHERE collected_by_user_id = ?";
        Integer count = jdbc.queryForObject(sql, Integer.class, user_id);
        return count == null ? 0 : count;
    }

    // SQL operation to create a new collection record in the user_waymarker_collections table, using
    // an input user ID and waymarker ID
    public void createCollectionRecord(Long user_id, Integer waymarker_id) {
        String sql = "INSERT INTO user_waymarker_collections (collected_by_user_id, waymarker_id) " +
                "VALUES (?, ?)";

        jdbc.update(sql, user_id, waymarker_id);
    }

    // Help from: https://www.w3schools.com/sql/sql_join.asp
    // Takes a user ID and a trail ID and returns a list of waymarkers which a user has collected which belong to
    // the input queried trail
    public List<Waymarker> findUserWaymarkerCollectedFromTrail(Long user_id, Integer trail_id) {
        // Waymarkers are linked to trails through the trail_waymarkers join table,
        // which also holds each waymarker's position (trail_order) on that trail.
        String sql = """
                SELECT w.*, tw.trail_order FROM waymarkers w
                JOIN trail_waymarkers tw ON tw.waymarker_id = w.id
                JOIN user_waymarker_collections c ON c.waymarker_id = w.id
                WHERE c.collected_by_user_id = ? AND tw.trail_id = ?
                ORDER BY tw.trail_order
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
                    waymarker.setTrailOrder(rs.getInt("trail_order"));

                    return waymarker;
                },
                user_id,
                trail_id
        );
    }

    // Takes a user ID and a trail ID and returns every waymarker on that trail, in trail order,
    // with whether the user has collected it (for the account page's waymarker grid)
    // AI-GENERATED (Claude Code, Claude Opus 5.5): this method, including the EXISTS subquery.
    // Code review by Patrick:
    // - I checked the table and column names against trailtales.sql, and that it is called from AccountController
    //   and TrailSessionService with the user id first and the trail id second, the same order as the two ?s.
    // - I ran WaymarkerCollectionProgressRepositoryTests (3 tests).
    // - Error handling: a trail with no waymarkers gives an empty list, and one user never sees another's progress.
    public List<TrailWaymarkerProgress> findTrailWaymarkersWithProgress(Long user_id, Integer trail_id) {
        String sql = """
                SELECT w.id, w.name, w.image_path, tw.trail_order,
                EXISTS (SELECT 1
                FROM user_waymarker_collections c
                WHERE c.waymarker_id = w.id AND c.collected_by_user_id = ?) AS collected
                FROM trail_waymarkers tw
                JOIN waymarkers w ON w.id = tw.waymarker_id
                WHERE tw.trail_id = ?
                ORDER BY tw.trail_order
                """;

        return jdbc.query(sql,
                (rs, rowNumber) -> new TrailWaymarkerProgress(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("image_path"),
                        rs.getInt("trail_order"),
                        rs.getBoolean("collected")
                ),
                user_id,
                trail_id
        );
    }

    // Takes a user ID and finds all the trails the user has collected
    public List<TrailCollection> findCollectedTrails(Long user_id) {
        String sql = """
                SELECT t.id, t.name, t.description, t.image_path,
                (SELECT COUNT(*)
                FROM trail_waymarkers tw
                WHERE tw.trail_id = t.id) AS total_count,
                (SELECT COUNT(*)
                FROM user_waymarker_collections c
                JOIN trail_waymarkers tw ON tw.waymarker_id = c.waymarker_id
                WHERE c.collected_by_user_id = ? AND tw.trail_id = t.id) AS collected_count
                FROM trails t
                ORDER BY t.id
                """;

        return jdbc.query(sql,
                (rs, rowNumber) -> {
                    TrailCollection trailCollection = new TrailCollection();

                    trailCollection.setId(rs.getInt("id"));
                    trailCollection.setName(rs.getString("name"));
                    trailCollection.setDescription(rs.getString("description"));
                    trailCollection.setImagePath(rs.getString("image_path"));
                    trailCollection.setTotalCount(rs.getInt("total_count"));
                    trailCollection.setCollectedCount(rs.getInt("collected_count"));

                    return trailCollection;
                },
                user_id
        );
    }

    // Retrieve IDs of all waymarkers collected by a user
    public List<Integer> findCollectedWaymarkerIds(Long user_id) {
        String sql = """
                SELECT waymarker_id
                FROM user_waymarker_collections
                WHERE collected_by_user_id = ?
                """;

        return jdbc.queryForList(sql, Integer.class, user_id);
    }
}
