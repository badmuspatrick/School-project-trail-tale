package com.example.trailtales.repositories;

import com.example.trailtales.models.*;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// The original issue report code was pair programmed by Patrick and Dan. Later changes are by Rhys.
@Repository
@RequiredArgsConstructor
public class WaymarkerIssueReportRepository {

    private final JdbcTemplate jdbc;
    public Optional<Integer> findWaymarkerIdByAccessCode(String accessCode) {
        List<Integer> waymarkerIds = jdbc.queryForList(
                "SELECT id FROM waymarkers WHERE access_code = ? FOR UPDATE",
                Integer.class,
                accessCode
        );

        return waymarkerIds.stream().findFirst();
    }

    public void save(
            int waymarkerId,
            long reporterUserId,
            WaymarkerIssueType issueType
    ) {
        jdbc.update(
                """
                INSERT INTO waymarker_issue_reports
                    (waymarker_id, reported_by_user_id, issue_type, status)
                VALUES (?, ?, ?, ?)
                """,
                waymarkerId,
                reporterUserId,
                issueType.name(),
                IssueReportStatus.OPEN.name()
        );
    }

    public boolean hasActiveReport(int waymarkerId, WaymarkerIssueType issueType) {
        Integer activeReports = jdbc.queryForObject(
                """
                SELECT COUNT(*)
                FROM waymarker_issue_reports
                WHERE waymarker_id = ?
                  AND issue_type = ?
                  AND status IN (?, ?)
                """,
                Integer.class,
                waymarkerId,
                issueType.name(),
                IssueReportStatus.OPEN.name(),
                IssueReportStatus.IN_PROGRESS.name()
        );

        return activeReports != null && activeReports > 0;
    }

    public boolean hasActiveReportByUser(int waymarkerId, long reporterUserId, WaymarkerIssueType issueType) {
        Integer activeReports = jdbc.queryForObject(
                """
                SELECT COUNT(*)
                FROM waymarker_issue_reports
                WHERE waymarker_id = ?
                  AND reported_by_user_id = ?
                  AND issue_type = ?
                  AND status IN (?, ?)
                """,
                Integer.class,
                waymarkerId,
                reporterUserId,
                issueType.name(),
                IssueReportStatus.OPEN.name(),
                IssueReportStatus.IN_PROGRESS.name()
        );

        return activeReports != null && activeReports > 0;
    }

    public List<WaymarkerIssueReport> findByStatus(IssueReportStatus status) {
        return jdbc.query(
                """
                SELECT r.report_id,
                       w.access_code,
                       w.name AS waymarker_name,
                       r.reported_by_user_id,
                       u.username AS reporter_username,
                       r.issue_type,
                       r.status,
                       r.created_at
                FROM waymarker_issue_reports r
                JOIN waymarkers w ON w.id = r.waymarker_id
                JOIN users u ON u.user_id = r.reported_by_user_id
                WHERE r.status = ?
                ORDER BY r.created_at DESC, r.report_id DESC
                """,
                (rs, rowNumber) -> new WaymarkerIssueReport(
                        rs.getLong("report_id"),
                        rs.getString("access_code"),
                        rs.getString("waymarker_name"),
                        rs.getLong("reported_by_user_id"),
                        rs.getString("reporter_username"),
                        WaymarkerIssueType.valueOf(rs.getString("issue_type")),
                        IssueReportStatus.valueOf(rs.getString("status")),
                        rs.getTimestamp("created_at").toLocalDateTime()
                ),
                status.name()
        );
    }

    public List<WaymarkerIssueReportCount> findReportCountsByWaymarker() {
        return jdbc.query(
                """
                SELECT w.id AS waymarker_id,
                       w.access_code,
                       w.name AS waymarker_name,
                       SUM(CASE WHEN r.issue_type = 'DAMAGED' THEN 1 ELSE 0 END) AS damaged_report_count,
                       SUM(CASE WHEN r.issue_type = 'MISSING' THEN 1 ELSE 0 END) AS missing_report_count,
                       COUNT(*) AS total_report_count
                FROM waymarker_issue_reports r
                JOIN waymarkers w ON w.id = r.waymarker_id
                WHERE r.status IN ('OPEN', 'IN_PROGRESS')
                GROUP BY w.id, w.access_code, w.name
                ORDER BY total_report_count DESC
                """,
                (rs, rowNumber) -> new WaymarkerIssueReportCount(
                        rs.getLong("waymarker_id"),
                        rs.getString("access_code"),
                        rs.getString("waymarker_name"),
                        rs.getInt("damaged_report_count"),
                        rs.getInt("missing_report_count"),
                        rs.getInt("total_report_count")

                )
        );
    }

    public void resolveAllWaymarkerIssues(int waymarkerId) {
        jdbc.update(
                """
                UPDATE waymarker_issue_reports
                SET status = 'RESOLVED'
                WHERE waymarker_id = ?
                AND status IN ('OPEN', 'IN_PROGRESS')
                """, waymarkerId
        );
    }
}
