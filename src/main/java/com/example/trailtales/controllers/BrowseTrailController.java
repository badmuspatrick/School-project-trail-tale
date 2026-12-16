package com.example.trailtales.controllers;

import java.util.List;

import com.example.trailtales.repositories.BrowseTrailRepository;
import com.example.trailtales.repositories.BrowseTrailRepository.TrailDetails;
import com.example.trailtales.repositories.BrowseTrailRepository.TrailSummary;
import com.example.trailtales.repositories.BrowseTrailRepository.TrailWaymarker;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class BrowseTrailController {
    private final BrowseTrailRepository trails;

    public BrowseTrailController(BrowseTrailRepository trails) {
        this.trails = trails;
    }
    @GetMapping("/api/trails")
    public List<TrailSummary> listTrails() {
        return trails.findAll();
    }

    @GetMapping("/api/trails/{id}")
    public TrailDetails getTrailDetails(@PathVariable("id") long id) {
    return trails.findDetailsById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Trail not found"));
    }

    @GetMapping("/api/trails/{id}/waymarkers")
    public List<TrailWaymarker> listWaymarkers(@PathVariable("id") long trailId) {
        return trails.findWaymarkersByTrailId(trailId);
    }
}

