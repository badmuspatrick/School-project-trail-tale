package com.example.trailtales.services;

import com.example.trailtales.models.Park;
import com.example.trailtales.repositories.ParkRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ParkService {

    private final ParkRepository parkRepository;

    public List<Park> findAll() {
        return parkRepository.findAll();
    }
    public Optional<Park> getParkById(Integer id) {
        return parkRepository.findById(id);
    }

    public Park createPark(Park park) {
        if(park == null){
            throw new IllegalArgumentException("park can't be null");
        }
        if(park.getId() != null){
            throw new IllegalArgumentException("a new park must not already have an id");
        }

        validateParkDetails(park);

        return parkRepository.save(park);
    }

    public Park updatePark(Integer id, Park updatedPark) {

        if (updatedPark == null) {
            throw new IllegalArgumentException("updated park can't be null");
        }

        Park existingPark = parkRepository.findById(id).orElseThrow(()
                -> new IllegalArgumentException("park not found with id: " + id));


        validateParkDetails(updatedPark);

        existingPark.setName(updatedPark.getName());
        existingPark.setLocation(updatedPark.getLocation());
        existingPark.setDescription(updatedPark.getDescription());
       // existingPark.setImagePath(updatedPark.getImagePath());
        existingPark.setLatitude(updatedPark.getLatitude());
        existingPark.setLongitude(updatedPark.getLongitude());

        return parkRepository.save(existingPark);
    }

    @Transactional
    public void deletePark(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("park id can't be null");
        }

        Park existingPark = parkRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("park not found with id: " + id)
                );

        parkRepository.delete(existingPark);
    }


    private void validateParkDetails(Park park) {

        if (park.getName() == null || park.getName().isBlank()) {
            throw new IllegalArgumentException("park name is can't be null or empty");
        }

        if (park.getLocation() == null || park.getLocation().isBlank()) {
            throw new IllegalArgumentException("park location can't be null or empty");
        }

        String name = park.getName().trim();
        String location = park.getLocation().trim();

        if (name.length() > 150 || location.length() > 150) {
            throw new IllegalArgumentException(
                    "park name and location must not be longer than 150 characters"
            );
        }

        park.setName(name);
        park.setLocation(location);

        if (park.getDescription() != null) {
            park.setDescription(park.getDescription().trim());
        }

        if (park.getLatitude() != null) {
            double latitude = park.getLatitude();

            if (!Double.isFinite(latitude) || latitude < -90 || latitude > 90) {
                throw new IllegalArgumentException(
                        "Latitude must be between -90 and 90."
                );
            }
        }

        if (park.getLongitude() != null) {
            double longitude = park.getLongitude();

            if (!Double.isFinite(longitude) || longitude < -180 || longitude > 180) {
                throw new IllegalArgumentException(
                        "Longitude must be between -180 and 180."
                );
            }
        }
    }
}
