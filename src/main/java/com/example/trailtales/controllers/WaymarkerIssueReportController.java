package com.example.trailtales.controllers;

import com.example.trailtales.models.IssueReportStatus;
import com.example.trailtales.models.WaymarkerIssueReport;
import com.example.trailtales.models.WaymarkerIssueType;
import com.example.trailtales.security.TrailTalesUserDetails;
import com.example.trailtales.services.WaymarkerIssueReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class WaymarkerIssueReportController {

    private final WaymarkerIssueReportService service;

    @PostMapping("/account/waymarker-reports")
    public String submitReport(
            @RequestParam String accessCode,
            @RequestParam WaymarkerIssueType issueType,
            @AuthenticationPrincipal TrailTalesUserDetails currentUser,
            RedirectAttributes redirectAttributes
    ) {
        try {
            service.submitReport(accessCode, issueType, currentUser.getProfile());
            redirectAttributes.addFlashAttribute(
                    "reportSuccess",
                    "Thank you. We are looking into this issue."
            );
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("reportError", exception.getMessage());
        }

        return "redirect:/waymarker/" + accessCode;
    }

    @GetMapping("/admin/waymarker-reports")
    @ResponseBody
    public List<WaymarkerIssueReport> reports(
            @RequestParam(defaultValue = "OPEN") IssueReportStatus status
    ) {
        return service.findReports(status);
    }
}
