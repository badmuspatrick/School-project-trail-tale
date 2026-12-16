package com.example.trailtales.services;

import com.example.trailtales.models.*;
import com.example.trailtales.repositories.WaymarkerIssueReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// The original issue report code was pair programmed by Patrick and Dan. Later changes are by Rhys.
@Service
@RequiredArgsConstructor
public class WaymarkerIssueReportService {

    private final WaymarkerIssueReportRepository repository;

    @Transactional
    public WaymarkerIssueReportResult submitReport(
            String accessCode,
            WaymarkerIssueType issueType,
            UserProfile reporter
    ) {
        if (accessCode == null || accessCode.isBlank()) {
            throw new IllegalArgumentException("A waymarker access code is required.");
        }

        if (issueType == null) {
            throw new IllegalArgumentException("An issue type is required.");
        }

        if (reporter == null || reporter.id() == null) {
            throw new IllegalArgumentException("The report must have an authenticated user.");
        }

        int waymarkerId = repository.findWaymarkerIdByAccessCode(accessCode.trim())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No waymarker was found for that access code."
                ));

        if (repository.hasActiveReportByUser(waymarkerId, reporter.id(), issueType)) {
            return WaymarkerIssueReportResult.ALREADY_REPORTED;
        }

        // Edited by RC: Allow waymarkers to have multiple reports, so waymarkers with issues can be sorted
        // by priority
        boolean hasReport = repository.hasActiveReport(waymarkerId, issueType);

        if (hasReport) {
            repository.save(waymarkerId, reporter.id(), issueType);
            return WaymarkerIssueReportResult.ALREADY_REPORTED;
        } else {
            repository.save(waymarkerId, reporter.id(), issueType);
            return WaymarkerIssueReportResult.CREATED;
        }
    }

    public List<WaymarkerIssueReport> findReports(IssueReportStatus status) {
        return repository.findByStatus(status);
    }

    public List<WaymarkerIssueReportCount> findReportCounts() {return repository.findReportCountsByWaymarker();}

    public void resolveWaymarkerIssues(int waymarkerId) {repository.resolveAllWaymarkerIssues(waymarkerId);}
}
