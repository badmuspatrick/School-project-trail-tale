package com.example.trailtales.controllers;

import com.example.trailtales.models.*;
import com.example.trailtales.repositories.BrowseTrailRepository;
import com.example.trailtales.repositories.WaymarkerRepository;
import com.example.trailtales.security.TrailTalesUserDetails;
import com.example.trailtales.services.WaymarkerIssueReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

// The original issue report code was pair programmed by Patrick and Dan. Later changes are by Rhys.
@Controller
@RequiredArgsConstructor
public class WaymarkerIssueReportController {

    private final WaymarkerIssueReportService service;
    private final WaymarkerRepository waymarkerRepository;
    private final BrowseTrailRepository trails;

    @PostMapping("/account/waymarker-reports")
    public String submitReport(
            @RequestParam String accessCode,
            @RequestParam WaymarkerIssueType issueType,
            @AuthenticationPrincipal TrailTalesUserDetails currentUser,
            RedirectAttributes redirectAttributes
    ) {
        try {
            WaymarkerIssueReportResult result = service.submitReport(
                    accessCode,
                    issueType,
                    currentUser.getProfile()
            );

            String message = result == WaymarkerIssueReportResult.CREATED
                    ? "Thank you. Your report has been received and we are looking into it."
                    : "This issue has already been brought to our attention and is currently being worked on.";

            redirectAttributes.addFlashAttribute("reportSuccess", message);
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("reportError", exception.getMessage());
        }

        return "redirect:/waymarker/" + accessCode;
    }

    @PostMapping("/admin/resolve-issues/{waymarkerId}")
    public String resolveIssue(@PathVariable int waymarkerId, Authentication account,
                               RedirectAttributes redirectAttributes) {
        try {
            // Superusers can resolve issues anywhere, admins only at their own location
            boolean canResolve = AuthorityUtils.authorityListToSet(account.getAuthorities()).contains("ROLE_SUPERUSER");

            if (!canResolve) {
                Long locationId = trails.findAssignedLocationId(account.getName()).orElse(null);
                canResolve = locationId != null && waymarkerRepository.findLocationId(waymarkerId) == locationId.intValue();
            }

            if (canResolve) {
                service.resolveWaymarkerIssues(waymarkerId);
                redirectAttributes.addFlashAttribute("resolveSuccess", "Issues successfully resolved.");
            } else {
                redirectAttributes.addFlashAttribute("resolveError", "You can only resolve issues at your own location.");
            }
        } catch (DataAccessException exception) {
            redirectAttributes.addFlashAttribute("resolveError", "Something went wrong, please try again.");
        }

        return "redirect:/admin/waymarker-reports";
    }

    @GetMapping("/admin/waymarker-reports")
    public String reports(Authentication account, Model model) {
        try {
            List<WaymarkerIssueReportCount> reportCounts = service.findReportCounts();

            // Superusers see every location's reports, admins only see the ones from their own location
            if (!AuthorityUtils.authorityListToSet(account.getAuthorities()).contains("ROLE_SUPERUSER")) {
                Long locationId = trails.findAssignedLocationId(account.getName()).orElse(null);
                List<Integer> waymarkerIdList = new ArrayList<>();
                List<WaymarkerIssueReportCount> locationReportCounts = new ArrayList<>();

                for (Waymarker waymarker : waymarkerRepository.findByLocationId(locationId)) {
                    waymarkerIdList.add(waymarker.getId());
                }

                for (WaymarkerIssueReportCount reportCount : reportCounts) {
                    if (waymarkerIdList.contains(reportCount.waymarkerId().intValue())) {
                        locationReportCounts.add(reportCount);
                    }
                }

                reportCounts = locationReportCounts;
            }

            model.addAttribute("reportCounts", reportCounts);
        } catch (DataAccessException exception) {
            model.addAttribute("reportLoadError", "Failed to load the report counts. Please try again later or contact support.");
        }

        return "admin/waymarker-reports";
    }
}
