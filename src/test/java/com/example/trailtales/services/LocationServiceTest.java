
package com.example.trailtales.services;

import com.example.trailtales.models.Location;
import com.example.trailtales.repositories.LocationRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// chatgpt helped with the making of the tests

@ExtendWith(MockitoExtension.class)
class LocationServiceTest {

    @Mock
    private LocationRepository locationRepository;

    @InjectMocks
    private LocationService locationService;

    @Test
    void createPark_shouldSaveValidPark() {

        Location location = new Location();
        location.setName("  Richmond Location  ");
        location.setLocation("  London  ");
        location.setDescription("  A large public location  ");

        when(locationRepository.save(location)).thenReturn(location);

        Location savedLocation = locationService.createLocation(location);

        assertEquals("Richmond Location", savedLocation.getName());
        assertEquals("London", savedLocation.getLocation());
        assertEquals("A large public location", savedLocation.getDescription());

        verify(locationRepository).save(location);
    }



    @Test
    void createPark_shouldRejectBlankName() {

        Location location = new Location();
        location.setName("   ");
        location.setLocation("London");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> locationService.createLocation(location)
        );

        assertEquals(
                "location name is can't be null or empty",
                exception.getMessage()
        );

        verifyNoInteractions(locationRepository);
    }


    @Test
    void createPark_shouldRejectBlankLocation() {

        Location location = new Location();
        location.setName("Richmond Location");
        location.setLocation("   ");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> locationService.createLocation(location)
        );

        assertEquals(
                "location location can't be null or empty",
                exception.getMessage()
        );

        verifyNoInteractions(locationRepository);
    }


    @Test
    void updatePark_shouldRejectNonexistentPark() {

        Integer parkId = 999;

        Location updatedLocation = new Location();
        updatedLocation.setName("Richmond Location");
        updatedLocation.setLocation("London");

        when(locationRepository.findById(parkId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> locationService.updateLocation(parkId, updatedLocation)
        );

        assertEquals(
                "location not found with id: 999",
                exception.getMessage()
        );

        verify(locationRepository).findById(parkId);
        verify(locationRepository, never()).save(any(Location.class));
    }


    @Test
    void updatePark_shouldUpdateExistingPark() {

        Integer parkId = 7;

        // Existing park stored in the database
        Location existingLocation = new Location();
        ReflectionTestUtils.setField(existingLocation, "id", parkId);
        existingLocation.setName("Old Location");
        existingLocation.setLocation("Old Location");
        existingLocation.setDescription("Old description");

        // New information submitted by the administrator
        Location updatedLocation = new Location();
        updatedLocation.setName("  Richmond Location  ");
        updatedLocation.setLocation("  London  ");
        updatedLocation.setDescription("  Updated description  ");

        // Simulate finding and saving the existing park
        when(locationRepository.findById(parkId))
                .thenReturn(Optional.of(existingLocation));

        when(locationRepository.save(existingLocation))
                .thenReturn(existingLocation);

        // Execute the service method
        Location result = locationService.updateLocation(parkId, updatedLocation);

        // Verify updated values
        assertEquals("Richmond Location", result.getName());
        assertEquals("London", result.getLocation());
        assertEquals("Updated description", result.getDescription());

        // Verify the original ID remains unchanged
        assertEquals(parkId, result.getId());
        assertSame(existingLocation, result);

        // Verify repository operations
        verify(locationRepository).findById(parkId);
        verify(locationRepository).save(existingLocation);
    }

    @Test
    void deletePark_shouldDeleteExistingPark() {

        Integer parkId = 7;

        Location existingLocation = new Location();
        ReflectionTestUtils.setField(existingLocation, "id", parkId);
        existingLocation.setName("Richmond Location");
        existingLocation.setLocation("London");

        when(locationRepository.findById(parkId))
                .thenReturn(Optional.of(existingLocation));

        assertDoesNotThrow(() -> locationService.deleteLocation(parkId));

        verify(locationRepository).findById(parkId);
        verify(locationRepository).delete(existingLocation);
    }


    @Test
    void deletePark_shouldRejectNonexistentPark() {

        Integer parkId = 999;

        when(locationRepository.findById(parkId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> locationService.deleteLocation(parkId)
        );

        assertEquals(
                "location not found with id: 999",
                exception.getMessage()
        );

        verify(locationRepository).findById(parkId);
        verify(locationRepository, never()).delete(any(Location.class));
    }


    @Test
    void createParkRejectsInvalidLatitude() {
        Location location = new Location();
        location.setName("Test Location");
        location.setLocation("Cardiff");
        location.setLatitude(91.0);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> locationService.createLocation(location)
        );

        assertEquals(
                "Latitude must be between -90 and 90.",
                exception.getMessage()
        );

        verify(locationRepository, never()).save(any(Location.class));
    }


    @Test
    void createParkRejectsInvalidLongitude() {
        Location location = new Location();
        location.setName("Test Location");
        location.setLocation("Cardiff");
        location.setLongitude(181.0);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> locationService.createLocation(location)
        );

        assertEquals(
                "Longitude must be between -180 and 180.",
                exception.getMessage()
        );

        verify(locationRepository, never()).save(any(Location.class));
    }


    @Test
    void createParkAcceptsCoordinateBoundaryValues() {
        Location minimumLocation = new Location();
        minimumLocation.setName("Minimum Coordinates Location");
        minimumLocation.setLocation("Test Location");
        minimumLocation.setLatitude(-90.0);
        minimumLocation.setLongitude(-180.0);

        Location maximumLocation = new Location();
        maximumLocation.setName("Maximum Coordinates Location");
        maximumLocation.setLocation("Test Location");
        maximumLocation.setLatitude(90.0);
        maximumLocation.setLongitude(180.0);

        assertDoesNotThrow(() -> locationService.createLocation(minimumLocation));
        assertDoesNotThrow(() -> locationService.createLocation(maximumLocation));

        verify(locationRepository).save(minimumLocation);
        verify(locationRepository).save(maximumLocation);
    }
    
    @Test
    void createParkAcceptsMissingCoordinates() {
        Location location = new Location();
        location.setName("Location Without Coordinates");
        location.setLocation("Cardiff");

        // Latitude and Longitude are intentionally left null.

        assertDoesNotThrow(() -> locationService.createLocation(location));

        verify(locationRepository).save(location);
    }

}
