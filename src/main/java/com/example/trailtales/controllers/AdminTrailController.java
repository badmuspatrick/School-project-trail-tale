package com.example.trailtales.controllers;

import com.example.trailtales.repositories.BrowseTrailRepository;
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
    public AdminTrailController(BrowseTrailRepository trails) {
        this.trails = trails;
    }

    @GetMapping
    public String listTrails(Authentication account, Model model) {
        var visibleTrails = hasRole(account, "ROLE_SUPERUSER")
                ? trails.findAll()
                : trails.findLocationId(requireAssignedLocation(account));

        model.addAttribute("trails", visibleTrails);
        return "admin-trails";
    }
    @GetMapping("/new")
    public String showCreateTrailForm(Authentication account, Model model) {
        if (hasRole(account, "ROLE_SUPERUSER")) {
            model.addAttribute("locations", trails.findLocations());
        } else {
            long assignedLocationId = requireAssignedLocation(account);
            var assignedLocations = trails.findLocations().stream()
                    .filter(location -> location.id() == assignedLocationId). toList();

            model.addAttribute("locations", assignedLocations);
        }
        return "admin-trail-form";
    }
    @GetMapping("/{id}")
    public String viewTrail(@PathVariable("id") long id, Authentication account, Model model) {
        var result = hasRole(account, "ROLE_SUPERUSER")
                ? trails.findDetailsById(id)
                : trails.findDetailsByIdAndLocation(id, requireAssignedLocation(account));

        model.addAttribute("trail", result.orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Trail not found")));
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
