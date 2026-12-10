package com.example.trailtales.services;

import com.example.trailtales.models.UserProfile;
import com.example.trailtales.models.UserStats;
import com.example.trailtales.models.UserType;
import com.example.trailtales.models.WaymarkerIssueReportResult;
import com.example.trailtales.models.WaymarkerIssueType;
import com.example.trailtales.repositories.WaymarkerIssueReportRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WaymarkerIssueReportServiceTests {

    private final WaymarkerIssueReportRepository repository = mock(WaymarkerIssueReportRepository.class);
    private final WaymarkerIssueReportService service = new WaymarkerIssueReportService(repository);
    private final UserProfile reporter = new UserProfile(
            7L,
            "alex",
            UserType.CHILD,
            new UserStats(0)
    );

    @Test
    void savesReportForAuthenticatedUserAndWaymarker() {
        when(repository.findWaymarkerIdByAccessCode("ABC123"))
                .thenReturn(Optional.of(3));

        WaymarkerIssueReportResult result = service.submitReport(
                " ABC123 ",
                WaymarkerIssueType.DAMAGED,
                reporter
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                WaymarkerIssueReportResult.CREATED,
                result
        );
        verify(repository).save(3, 7L, WaymarkerIssueType.DAMAGED);
    }

    @Test
    void createsDuplicateActiveReport() {
        when(repository.findWaymarkerIdByAccessCode("ABC123"))
                .thenReturn(Optional.of(3));
        when(repository.hasActiveReport(3, WaymarkerIssueType.DAMAGED))
                .thenReturn(true);

        WaymarkerIssueReportResult result = service.submitReport(
                "ABC123",
                WaymarkerIssueType.DAMAGED,
                reporter
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                WaymarkerIssueReportResult.ALREADY_REPORTED,
                result
        );
        verify(repository).save(3, 7L, WaymarkerIssueType.DAMAGED);
    }

    @Test
    void rejectsUnknownWaymarkerAccessCode() {
        when(repository.findWaymarkerIdByAccessCode("NOPE"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.submitReport("NOPE", WaymarkerIssueType.MISSING, reporter)
        );
    }

    @Test
    void rejectsReportWithoutAuthenticatedUser() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.submitReport("ABC123", WaymarkerIssueType.MISSING, null)
        );
    }
}
