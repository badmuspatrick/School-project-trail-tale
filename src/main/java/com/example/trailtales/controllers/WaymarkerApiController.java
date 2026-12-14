package com.example.trailtales.controllers;

import com.example.trailtales.models.WaymarkerSummary;
import com.example.trailtales.services.WaymarkerMapService;
import com.example.trailtales.services.WaymarkerCollectionService;
import com.example.trailtales.security.TrailTalesUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Required by homepage map and browser
// Retrieves waymarker data
@RestController
public class WaymarkerApiController {

    private final WaymarkerMapService waymarkerMapService;
    private final WaymarkerCollectionService waymarkerCollectionService;

    public WaymarkerApiController(WaymarkerMapService waymarkerMapService,
                                  WaymarkerCollectionService waymarkerCollectionService) {
        this.waymarkerMapService = waymarkerMapService;
        this.waymarkerCollectionService = waymarkerCollectionService;
    }

    // Lists waymarker pertinent data, and attaches starting trails to each waymarker
    @GetMapping("/api/waymarkers")
    public List<WaymarkerSummary> listWaymarkers() {
        return waymarkerMapService.listWaymarkers();
    }

    @GetMapping("/api/me/collected-waymarkers")
    public List<Integer> getCollectedWaymarkers(
            //https://docs.spring.io/spring-security/reference/servlet/integrations/mvc.html#authentication-principal
            // Used AuthenticationPrinciple so we dont accept user ID as a request parameter, allowing someone to access
            // ... another user's collection
            @AuthenticationPrincipal TrailTalesUserDetails user) {
        Long userId = user.getProfile().id();

        return waymarkerCollectionService.getCollectedWaymarkerIds(userId);
    }
}