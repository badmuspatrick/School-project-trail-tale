package com.example.trailtales.controllers;

import com.example.trailtales.models.*;
import com.example.trailtales.repositories.BrowseTrailRepository;
import com.example.trailtales.services.WaymarkerIssueReportService;
import com.example.trailtales.services.WaymarkerScanService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;


// Big collection of functionality from across multiple features from multiple team members. Initial set up work
// mostly reused from PB's "AdminWaymarkerScanController.java" class.
@Controller
public class AdminOverviewController {

    private final WaymarkerScanService waymarkerScanService;
    private final WaymarkerIssueReportService waymarkerIssueReportService;
    private final BrowseTrailRepository trails;

    public AdminOverviewController(WaymarkerScanService waymarkerScanService,
                                   WaymarkerIssueReportService waymarkerIssueReportService, BrowseTrailRepository trails) {
        this.waymarkerScanService = waymarkerScanService;
        this.waymarkerIssueReportService = waymarkerIssueReportService;
        this.trails = trails;
    }

    @GetMapping("/admin")
    public String showAdminOverview(Authentication account, Model model) {
        List<WaymarkerScanTotal> waymarkerScanTotalList;
        List<Integer> waymarkerIdList = new ArrayList<>();
        List<WaymarkerIssueReportCount> waymarkerIssueReportCountList = waymarkerIssueReportService.findReportCounts();
        List<WaymarkerIssueReport> waymarkerIssueReportList = waymarkerIssueReportService.findReports(IssueReportStatus.OPEN);
        List<String> waymarkerIssueReportAccessCodeList = new ArrayList<>();
        List<WaymarkerIssueReport> recentReports = new ArrayList<>();

        int overviewTotalScans = 0;
        int overviewFirstTimeScans = 0;
        int totalIssueReports = 0;

        if (hasRole(account, "ROLE_SUPERUSER")) {
            waymarkerScanTotalList = waymarkerScanService.getScanTotalsForAllWaymarkers();
        } else {
            waymarkerScanTotalList = waymarkerScanService.getScanTotalsForLocation(requireAssignedLocation(account));
        }

        for (WaymarkerScanTotal waymarkerScanTotal : waymarkerScanTotalList) {
            overviewTotalScans += waymarkerScanTotal.scanCount();
            overviewFirstTimeScans += waymarkerScanTotal.uniqueUserCount();
            waymarkerIdList.add(waymarkerScanTotal.waymarkerId());
        }

        for (WaymarkerIssueReportCount waymarkerIssueReportCount : waymarkerIssueReportCountList) {
            if (waymarkerIdList.contains(waymarkerIssueReportCount.waymarkerId().intValue())) {
                totalIssueReports += waymarkerIssueReportCount.totalReportCount();
                waymarkerIssueReportAccessCodeList.add(waymarkerIssueReportCount.accessCode());
            }
        }

        for (WaymarkerIssueReport waymarkerIssueReport : waymarkerIssueReportList) {
            if (recentReports.size() == 3) {
                break;
            }

            if (waymarkerIssueReportAccessCodeList.contains(waymarkerIssueReport.accessCode())) {
                recentReports.add(waymarkerIssueReport);
            }
        }

        // getScanTotalsFor... in the WaymarkerScanService already returns a list ordered by the most scanned,
        // so waymarkerScanTotalList is already ordered from highest scanned to least, making the sublist easy:
        List<WaymarkerScanTotal> topScannedWaymarkerList = waymarkerScanTotalList.subList(0, Math.min(3, waymarkerScanTotalList.size()));

        model.addAttribute("totalScans", overviewTotalScans);
        model.addAttribute("firstTimeScans", overviewFirstTimeScans);
        model.addAttribute("totalWaymarkers", waymarkerScanTotalList.size());
        model.addAttribute("totalIssueReports", totalIssueReports);
        model.addAttribute("topScannedWaymarkers", topScannedWaymarkerList);
        model.addAttribute("recentReports", recentReports);
        return "admin";
    }

    // Returns the admin's location, or refuses the request (403 Forbidden) if they don't have one.
    // ResponseStatusException guide: https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html
    private Long requireAssignedLocation(Authentication account) {
        if (!hasRole(account, "ROLE_ADMIN")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        return trails.findAssignedLocationId(account.getName()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.FORBIDDEN, "No location assigned"));
    }

    // True if the logged-in account has the given role, e.g. "ROLE_ADMIN"
    private boolean hasRole(Authentication account, String role) {
        if (account == null || !account.isAuthenticated()) {
            return false;
        }

        return account.getAuthorities().stream()
                .anyMatch(authority -> role.equals(authority.getAuthority()));
    }
}
