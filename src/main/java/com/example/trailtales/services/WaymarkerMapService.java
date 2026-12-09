package com.example.trailtales.services;

import com.example.trailtales.models.WaymarkerSummary;
import com.example.trailtales.models.StartingTrail;
import com.example.trailtales.models.StartingTrailAssociation;
import com.example.trailtales.repositories.WaymarkerMapRepository;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;

// Responsible for processing waymarker data retrieved from WaymarkerMapRepository
@Service
public class WaymarkerMapService {

    private final WaymarkerMapRepository repository;

    public WaymarkerMapService(WaymarkerMapRepository repository) {
        this.repository = repository;
    }

    // Combine all waymarkers with their starting trails
    public List<WaymarkerSummary> listWaymarkers() {

        Map<Long, List<StartingTrail>> startingTrails =
                getStartingTrails();

        List<WaymarkerSummary> waymarkers =
                repository.findAllWaymarkers();

        List<WaymarkerSummary> results = new ArrayList<>();

        for (WaymarkerSummary waymarker : waymarkers) {

            results.add(new WaymarkerSummary(
                    waymarker.id(),
                    waymarker.name(),
                    waymarker.description(),
                    waymarker.latitude(),
                    waymarker.longitude(),
                    waymarker.imagePath(),
                    waymarker.location(),
                    startingTrails.getOrDefault(waymarker.id(), List.of())
            ));
        }

        return results;
    }

    // Groups starting trails by waymarker ID.
    private Map<Long, List<StartingTrail>> getStartingTrails() {

        List<StartingTrailAssociation> associations =
                repository.findAllStartingTrails();

        Map<Long, List<StartingTrail>> startingTrails =
                new HashMap<>();

        for (StartingTrailAssociation association : associations) {

            long waymarkerId = association.waymarkerId();

            if (!startingTrails.containsKey(waymarkerId)) {
                startingTrails.put(waymarkerId, new ArrayList<>());
            }

            startingTrails.get(waymarkerId).add(association.trail());
        }

        return startingTrails;
    }
}