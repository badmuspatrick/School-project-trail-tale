package com.example.trailtales.controllers;

import com.example.trailtales.models.WaymarkerSummary;
import com.example.trailtales.services.WaymarkerMapService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Required by homepage map and browser
// Retrieves waymarker data
@RestController
public class WaymarkerApiController {

    private final WaymarkerMapService waymarkerMapService;

    public WaymarkerApiController(WaymarkerMapService waymarkerMapService) {
        this.waymarkerMapService = waymarkerMapService;
    }

    // Lists waymarker pertinent data, and attaches starting trails to each waymarker
    @GetMapping("/api/waymarkers")
    public List<WaymarkerSummary> listWaymarkers() {
        return waymarkerMapService.listWaymarkers();
    }
}