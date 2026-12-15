package com.example.trailtales.services;

import com.example.trailtales.models.Location;
import com.example.trailtales.repositories.LocationRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/* chatgpt helped with the manual validation initially
but im aware that i should've followed the worksheet with form validation
 which makes this process easier, and i did so with waymarkers management*/
@Service
@RequiredArgsConstructor
public class LocationService {

    private final LocationRepository locationRepository;

    public List<Location> findAll() {
        return locationRepository.findAll();
    }
    public Optional<Location> getLocationById(Integer id) {
        return locationRepository.findById(id);
    }

    public Location createLocation(Location location) {
        if(location == null){
            throw new IllegalArgumentException("location can't be null");
        }
        if(location.getId() != null){
            throw new IllegalArgumentException("a new location must not already have an id");
        }

        validateLocationDetails(location);

        return locationRepository.save(location);
    }

    public Location updateLocation(Integer id, Location updatedLocation) {

        if (updatedLocation == null) {
            throw new IllegalArgumentException("updated location can't be null");
        }

        Location existingLocation = locationRepository.findById(id).orElseThrow(()
                -> new IllegalArgumentException("location not found with id: " + id));


        validateLocationDetails(updatedLocation);

        existingLocation.setName(updatedLocation.getName());
        existingLocation.setLocation(updatedLocation.getLocation());
        existingLocation.setDescription(updatedLocation.getDescription());
       // existingLocation.setImagePath(updatedLocation.getImagePath());
        existingLocation.setLatitude(updatedLocation.getLatitude());
        existingLocation.setLongitude(updatedLocation.getLongitude());

        return locationRepository.save(existingLocation);
    }

    //chatgpt helped create this method to make sure
    //a location being referenced by others cannot be deleted
    @Transactional
    public void deleteLocation(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("location id can't be null");
        }

        Location existingLocation = locationRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("location not found with id: " + id)
                );

        if (locationRepository.hasRelatedRecords(id)) {
            throw new IllegalArgumentException(
                    "Cannot delete this location because it is still in use."
            );
        }
        locationRepository.delete(existingLocation);
    }


    private void validateLocationDetails(Location location) {

        if (location.getName() == null || location.getName().isBlank()) {
            throw new IllegalArgumentException("location name is can't be null or empty");
        }

        if (location.getLocation() == null || location.getLocation().isBlank()) {
            throw new IllegalArgumentException("location location can't be null or empty");
        }

        String name = location.getName().trim();
        String locationText = location.getLocation().trim();

        if (name.length() > 150 || locationText.length() > 150) {
            throw new IllegalArgumentException(
                    "location name and location must not be longer than 150 characters"
            );
        }

        location.setName(name);
        location.setLocation(locationText);

        if (location.getDescription() != null) {
            location.setDescription(location.getDescription().trim());
        }

        if (location.getLatitude() != null) {
            double latitude = location.getLatitude();

            if (!Double.isFinite(latitude) || latitude < -90 || latitude > 90) {
                throw new IllegalArgumentException(
                        "Latitude must be between -90 and 90."
                );
            }
        }

        if (location.getLongitude() != null) {
            double longitude = location.getLongitude();

            if (!Double.isFinite(longitude) || longitude < -180 || longitude > 180) {
                throw new IllegalArgumentException(
                        "Longitude must be between -180 and 180."
                );
            }
        }
    }
}
