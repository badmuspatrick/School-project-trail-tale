package com.example.trailtales.controllers;

import com.example.trailtales.repositories.BrowseTrailRepository;
import com.example.trailtales.repositories.WaymarkerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/generate-qr")
public class AdminGenerateQR {

    private final WaymarkerRepository waymarkerRepository;
    private final BrowseTrailRepository trails;

    @GetMapping
    public String listWaymarkers(Authentication account, Model model) {
        // Superusers see every waymarker, admins only see the ones at their own location
        if (AuthorityUtils.authorityListToSet(account.getAuthorities()).contains("ROLE_SUPERUSER")) {
            model.addAttribute("waymarkers", waymarkerRepository.findAllWaymarkers());
        } else {
            Long locationId = trails.findAssignedLocationId(account.getName()).orElse(null);
            model.addAttribute("waymarkers", waymarkerRepository.findByLocationId(locationId));
        }

        return "admin/generate-qr";
    }
}
