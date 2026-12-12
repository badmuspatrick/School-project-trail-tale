package com.example.trailtales.controllers;

import com.example.trailtales.repositories.BrowseTrailRepository;
import com.example.trailtales.services.WaymarkerScanService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/admin/trails")
public class AdminTrailController {
    private final BrowseTrailRepository trails;
    private final WaymarkerScanService waymarkerScanService;

    public AdminTrailController(BrowseTrailRepository trails, WaymarkerScanService waymarkerScanService) {
        this.trails = trails;
        this.waymarkerScanService = waymarkerScanService;
    }

    @GetMapping
    public String listTrails(Authentication account, Model model) {
        var visibleTrails = hasRole(account, "ROLE_SUPERUSER")
                ? trails.findAll()
                : trails.findLocationId(requireAssignedLocation(account));

        model.addAttribute("trails", visibleTrails);
        return "admin-trails";
    }
    @GetMapping("/{id}")
    public String viewTrail(@PathVariable("id") long id, Authentication account, Model model) {
        var result = hasRole(account, "ROLE_SUPERUSER")
                ? trails.findDetailsById(id)
                : trails.findDetailsByIdAndLocation(id, requireAssignedLocation(account));

        model.addAttribute("trail", result.orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Trail not found")));

        // Story #98: how many times each waymarker on this trail has been scanned.
        // This line only runs once the checks above have passed, so an admin can only
        // see scan counts for trails at their own location.
        model.addAttribute("scanCounts", waymarkerScanService.getScanCountsForTrail(id));
        return "admin-trail-details";
    }

    private Long requireAssignedLocation(Authentication account) {
        if (!hasRole(account, "ROLE_ADMIN")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        return trails.findAssignedLocationId(account.getName()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.FORBIDDEN, "No location assigned"));

    }

    private boolean hasRole(Authentication account, String role) {
        return account != null && account.isAuthenticated()
                && account.getAuthorities().stream().
                anyMatch(authority -> role.equals(authority.getAuthority()));
    }

}
