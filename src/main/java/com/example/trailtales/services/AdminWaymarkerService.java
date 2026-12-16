
package com.example.trailtales.services;

import com.example.trailtales.models.Waymarker;
import com.example.trailtales.repositories.LocationRepository;
import com.example.trailtales.repositories.WaymarkerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminWaymarkerService {

    private final WaymarkerRepository waymarkerRepository;
    private final LocationRepository locationRepository;


    public void createWaymarker(Waymarker waymarker, Integer locationId) {

        if (locationId == null || locationRepository.findById(locationId).isEmpty()) {
            throw new IllegalArgumentException("Please select a valid Location.");        }

        waymarkerRepository.create(waymarker, locationId);
    }

    public void updateWaymarker(Integer id, Waymarker waymarker, Integer locationId) {

        if (locationId == null || locationRepository.findById(locationId).isEmpty()) {
            throw new IllegalArgumentException("Please select a valid Location.");        }

        waymarkerRepository.update(id, waymarker, locationId);
    }
    public boolean deleteWaymarker(Integer id) {

        if (waymarkerRepository.hasRelatedRecords(id)) {
            return false;
        }

        waymarkerRepository.deleteById(id);
        return true;
    }
}
