
package com.example.trailtales.services;

import com.example.trailtales.models.Park;
import com.example.trailtales.repositories.ParkRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParkServiceTest {

    @Mock
    private ParkRepository parkRepository;

    @InjectMocks
    private ParkService parkService;

    @Test
    void createPark_shouldSaveValidPark() {

        Park park = new Park();
        park.setName("  Richmond Park  ");
        park.setLocation("  London  ");
        park.setDescription("  A large public park  ");

        when(parkRepository.save(park)).thenReturn(park);

        Park savedPark = parkService.createPark(park);

        assertEquals("Richmond Park", savedPark.getName());
        assertEquals("London", savedPark.getLocation());
        assertEquals("A large public park", savedPark.getDescription());

        verify(parkRepository).save(park);
    }



    @Test
    void createPark_shouldRejectBlankName() {

        Park park = new Park();
        park.setName("   ");
        park.setLocation("London");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> parkService.createPark(park)
        );

        assertEquals(
                "park name is can't be null or empty",
                exception.getMessage()
        );

        verifyNoInteractions(parkRepository);
    }


    @Test
    void createPark_shouldRejectBlankLocation() {

        Park park = new Park();
        park.setName("Richmond Park");
        park.setLocation("   ");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> parkService.createPark(park)
        );

        assertEquals(
                "park location can't be null or empty",
                exception.getMessage()
        );

        verifyNoInteractions(parkRepository);
    }


    @Test
    void updatePark_shouldRejectNonexistentPark() {

        Integer parkId = 999;

        Park updatedPark = new Park();
        updatedPark.setName("Richmond Park");
        updatedPark.setLocation("London");

        when(parkRepository.findById(parkId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> parkService.updatePark(parkId, updatedPark)
        );

        assertEquals(
                "park not found with id: 999",
                exception.getMessage()
        );

        verify(parkRepository).findById(parkId);
        verify(parkRepository, never()).save(any(Park.class));
    }


    @Test
    void updatePark_shouldUpdateExistingPark() {

        Integer parkId = 7;

        // Existing park stored in the database
        Park existingPark = new Park();
        ReflectionTestUtils.setField(existingPark, "id", parkId);
        existingPark.setName("Old Park");
        existingPark.setLocation("Old Location");
        existingPark.setDescription("Old description");

        // New information submitted by the administrator
        Park updatedPark = new Park();
        updatedPark.setName("  Richmond Park  ");
        updatedPark.setLocation("  London  ");
        updatedPark.setDescription("  Updated description  ");

        // Simulate finding and saving the existing park
        when(parkRepository.findById(parkId))
                .thenReturn(Optional.of(existingPark));

        when(parkRepository.save(existingPark))
                .thenReturn(existingPark);

        // Execute the service method
        Park result = parkService.updatePark(parkId, updatedPark);

        // Verify updated values
        assertEquals("Richmond Park", result.getName());
        assertEquals("London", result.getLocation());
        assertEquals("Updated description", result.getDescription());

        // Verify the original ID remains unchanged
        assertEquals(parkId, result.getId());
        assertSame(existingPark, result);

        // Verify repository operations
        verify(parkRepository).findById(parkId);
        verify(parkRepository).save(existingPark);
    }

    @Test
    void deletePark_shouldDeleteExistingPark() {

        Integer parkId = 7;

        Park existingPark = new Park();
        ReflectionTestUtils.setField(existingPark, "id", parkId);
        existingPark.setName("Richmond Park");
        existingPark.setLocation("London");

        when(parkRepository.findById(parkId))
                .thenReturn(Optional.of(existingPark));

        assertDoesNotThrow(() -> parkService.deletePark(parkId));

        verify(parkRepository).findById(parkId);
        verify(parkRepository).delete(existingPark);
    }


    @Test
    void deletePark_shouldRejectNonexistentPark() {

        Integer parkId = 999;

        when(parkRepository.findById(parkId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> parkService.deletePark(parkId)
        );

        assertEquals(
                "park not found with id: 999",
                exception.getMessage()
        );

        verify(parkRepository).findById(parkId);
        verify(parkRepository, never()).delete(any(Park.class));
    }


    @Test
    void createParkRejectsInvalidLatitude() {
        Park park = new Park();
        park.setName("Test Park");
        park.setLocation("Cardiff");
        park.setLatitude(91.0);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> parkService.createPark(park)
        );

        assertEquals(
                "Latitude must be between -90 and 90.",
                exception.getMessage()
        );

        verify(parkRepository, never()).save(any(Park.class));
    }


    @Test
    void createParkRejectsInvalidLongitude() {
        Park park = new Park();
        park.setName("Test Park");
        park.setLocation("Cardiff");
        park.setLongitude(181.0);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> parkService.createPark(park)
        );

        assertEquals(
                "Longitude must be between -180 and 180.",
                exception.getMessage()
        );

        verify(parkRepository, never()).save(any(Park.class));
    }


    @Test
    void createParkAcceptsCoordinateBoundaryValues() {
        Park minimumPark = new Park();
        minimumPark.setName("Minimum Coordinates Park");
        minimumPark.setLocation("Test Location");
        minimumPark.setLatitude(-90.0);
        minimumPark.setLongitude(-180.0);

        Park maximumPark = new Park();
        maximumPark.setName("Maximum Coordinates Park");
        maximumPark.setLocation("Test Location");
        maximumPark.setLatitude(90.0);
        maximumPark.setLongitude(180.0);

        assertDoesNotThrow(() -> parkService.createPark(minimumPark));
        assertDoesNotThrow(() -> parkService.createPark(maximumPark));

        verify(parkRepository).save(minimumPark);
        verify(parkRepository).save(maximumPark);
    }
    
    @Test
    void createParkAcceptsMissingCoordinates() {
        Park park = new Park();
        park.setName("Park Without Coordinates");
        park.setLocation("Cardiff");

        // Latitude and Longitude are intentionally left null.

        assertDoesNotThrow(() -> parkService.createPark(park));

        verify(parkRepository).save(park);
    }

}
