package com.example.trailtales.services;

import com.example.trailtales.models.IssueReportStatus;
import com.example.trailtales.models.UserProfile;
import com.example.trailtales.models.WaymarkerIssueReport;
import com.example.trailtales.models.WaymarkerIssueType;
import com.example.trailtales.repositories.WaymarkerIssueReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WaymarkerIssueReportService {

    private final WaymarkerIssueReportRepository repository;

    public void submitReport(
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

        repository.save(waymarkerId, reporter.id(), issueType);
    }

    public List<WaymarkerIssueReport> findReports(IssueReportStatus status) {
        return repository.findByStatus(status);
    }
}
