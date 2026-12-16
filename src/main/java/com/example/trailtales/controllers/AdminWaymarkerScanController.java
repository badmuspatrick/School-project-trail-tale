package com.example.trailtales.controllers;

// Classes from other packages must be imported before they can be used, or the compiler
// says "cannot find symbol": https://docs.oracle.com/javase/tutorial/java/package/usepkgs.html
import com.example.trailtales.models.WaymarkerScanTotal;
import com.example.trailtales.repositories.BrowseTrailRepository;
import com.example.trailtales.services.WaymarkerScanService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// Story #98: the admin "Waymarker scans" page.
// Shows every waymarker at the admin's location (park) with its total scans and unique logged-in users,
// including waymarkers that are not part of any trail, so park owners can see all of their data.
// /admin/** is already limited to admins in SecurityConfig.
// AI-GENERATED (Claude Code, Claude Opus 5.5): this controller
// Code review by Patrick:
// - I checked the role and location rules against AdminTrailController, and the service methods it calls.
// - I tested the page as admin and as user, and ran AdminWaymarkerScanControllerTests (4 tests).
// - Error handling: a non-admin, or an admin with no location, gets a 403 instead of another park's data.
// - I found that SecurityConfig only lets ADMIN into /admin/**, so a superuser gets a 403 before this code runs.
// The checks follow the same rules as AdminTrailController.
@Controller
@RequestMapping("/admin/waymarker-scans")
public class AdminWaymarkerScanController {

    private final WaymarkerScanService waymarkerScanService;
    // Only used to look up which location an admin looks after
    private final BrowseTrailRepository trails;

    public AdminWaymarkerScanController(WaymarkerScanService waymarkerScanService, BrowseTrailRepository trails) {
        this.waymarkerScanService = waymarkerScanService;
        this.trails = trails;
    }

    @GetMapping
    public String showWaymarkerScans(Authentication account, Model model) {
        List<WaymarkerScanTotal> scanTotals;

        // Same rule as the admin trail pages (AdminTrailController):
        // a superuser sees every location, an admin only sees the location assigned to them
        if (hasRole(account, "ROLE_SUPERUSER")) {
            scanTotals = waymarkerScanService.getScanTotalsForAllWaymarkers();
        } else {
            scanTotals = waymarkerScanService.getScanTotalsForLocation(requireAssignedLocation(account));
        }

        model.addAttribute("scanTotals", scanTotals);
        return "admin-waymarker-scans";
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
