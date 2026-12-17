package com.example.trailtales.controllers;

import com.example.trailtales.models.IssueReportStatus;
import com.example.trailtales.models.WaymarkerIssueReport;
import com.example.trailtales.models.WaymarkerIssueReportCount;
import com.example.trailtales.models.WaymarkerIssueType;
import com.example.trailtales.models.WaymarkerScanTotal;
import com.example.trailtales.repositories.BrowseTrailRepository;
import com.example.trailtales.services.WaymarkerIssueReportService;
import com.example.trailtales.services.WaymarkerScanService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.ui.ConcurrentModel;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// As the structure is fairly similar, most of this is borrowed/adapted from PB's AdminWaymarkerScanControllerTests

public class AdminOverviewControllerTests {

    private final WaymarkerScanService waymarkerScanService = mock(WaymarkerScanService.class);
    private final WaymarkerIssueReportService waymarkerIssueReportService = mock(WaymarkerIssueReportService.class);
    private final BrowseTrailRepository trails = mock(BrowseTrailRepository.class);
    private final AdminOverviewController adminOverviewController = new AdminOverviewController(waymarkerScanService, waymarkerIssueReportService, trails);

    private Authentication account(String username, String... roles) {
        return new UsernamePasswordAuthenticationToken(username, "password", AuthorityUtils.createAuthorityList(roles));
    }

    @Test
    void locationWithFewerThanThreeWaymarkersShowsAllOfThemAsTopScanned() {
        List<WaymarkerScanTotal> scanTotals = List.of(
                new WaymarkerScanTotal(1, "Old Oak Tree", 2, 5, 2),
                new WaymarkerScanTotal(4, "Fern Grove", 0, 2, 1));

        when(trails.findAssignedLocationId("admin")).thenReturn(Optional.of(1L));
        when(waymarkerScanService.getScanTotalsForLocation(1L)).thenReturn(scanTotals);

        ConcurrentModel model = new ConcurrentModel();
        String page = adminOverviewController.showAdminOverview(account("admin", "ROLE_ADMIN"), model);

        assertEquals("admin", page);
        assertEquals(scanTotals, model.getAttribute("topScannedWaymarkers"));
        assertEquals(7, model.getAttribute("totalScans"));
    }

    @Test
    void reportsFromAnotherLocationAreLeftOut() {
        List<WaymarkerScanTotal> scanTotals = List.of(
                new WaymarkerScanTotal(1, "Old Oak Tree", 2, 5, 2),
                new WaymarkerScanTotal(4, "Fern Grove", 0, 2, 1));

        WaymarkerIssueReport oakTreeReport = new WaymarkerIssueReport(1L, "ABC123", "Old Oak Tree", 7L, "testuser",
                WaymarkerIssueType.DAMAGED, IssueReportStatus.OPEN, LocalDateTime.now());
        WaymarkerIssueReport otherLocationReport = new WaymarkerIssueReport(2L, "ZZZ999", "Bristol Bench", 7L, "testuser",
                WaymarkerIssueType.MISSING, IssueReportStatus.OPEN, LocalDateTime.now());

        when(trails.findAssignedLocationId("admin")).thenReturn(Optional.of(1L));
        when(waymarkerScanService.getScanTotalsForLocation(1L)).thenReturn(scanTotals);
        when(waymarkerIssueReportService.findReportCounts()).thenReturn(List.of(
                new WaymarkerIssueReportCount(1L, "ABC123", "Old Oak Tree", 2, 1, 3),
                new WaymarkerIssueReportCount(9L, "ZZZ999", "Bristol Bench", 4, 0, 4)));
        when(waymarkerIssueReportService.findReports(IssueReportStatus.OPEN)).thenReturn(List.of(oakTreeReport, otherLocationReport));

        ConcurrentModel model = new ConcurrentModel();
        adminOverviewController.showAdminOverview(account("admin", "ROLE_ADMIN"), model);

        assertEquals(List.of(oakTreeReport), model.getAttribute("recentReports"));
        assertEquals(3, model.getAttribute("totalIssueReports"));
    }
}
