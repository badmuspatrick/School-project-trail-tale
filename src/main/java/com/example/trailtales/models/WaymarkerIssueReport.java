package com.example.trailtales.models;

import java.time.LocalDateTime;

/**
 * Information shown to administrators about a reported QR waymarker issue.
 */
public record WaymarkerIssueReport(
        Long id,
        String accessCode,
        String waymarkerName,
        Long reporterUserId,
        String reporterUsername,
        WaymarkerIssueType issueType,
        IssueReportStatus status,
        LocalDateTime createdAt
) {
}
