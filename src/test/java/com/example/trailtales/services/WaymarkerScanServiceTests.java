package com.example.trailtales.services;

import com.example.trailtales.models.UserProfile;
import com.example.trailtales.models.UserStats;
import com.example.trailtales.models.UserType;
import com.example.trailtales.models.WaymarkerScanCount;
import com.example.trailtales.models.WaymarkerScanTotal;
import com.example.trailtales.repositories.WaymarkerScanRepository;
import com.example.trailtales.security.TrailTalesUserDetails;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Unit tests for WaymarkerScanService. The repository is replaced with a Mockito "mock"
// so no database is needed - we only check that the service calls it correctly.
// Mockito guide: https://site.mockito.org/
class WaymarkerScanServiceTests {

    private final WaymarkerScanRepository scanRepository = mock(WaymarkerScanRepository.class);
    private final WaymarkerScanService scanService = new WaymarkerScanService(scanRepository);

    @Test
    void loggedInScanIsSavedWithTheUsersId() {
        UserProfile profile = new UserProfile(7L, "testuser", UserType.CHILD, new UserStats(0));
        TrailTalesUserDetails currentUser = new TrailTalesUserDetails(profile, "password", true, new String[]{"USER"});

        scanService.recordScan(1, currentUser);

        verify(scanRepository).recordScan(1, 7L);
    }

    // This test protects against the NullPointerException we hit when a guest scanned a QR code
    @Test
    void guestScanIsSavedWithNoUserAndDoesNotCrash() {
        scanService.recordScan(1, null);

        verify(scanRepository).recordScan(1, null);
    }

    @Test
    void trailScanCountsComeFromTheRepository() {
        List<WaymarkerScanCount> counts = List.of(new WaymarkerScanCount(1, "Old Oak Tree", 1, 4, 2));
        when(scanRepository.findScanCountsForTrail(1L)).thenReturn(counts);

        assertEquals(counts, scanService.getScanCountsForTrail(1L));
    }

    @Test
    void locationScanTotalsComeFromTheRepository() {
        List<WaymarkerScanTotal> totals = List.of(new WaymarkerScanTotal(4, "Fern Grove", 0, 2, 1));
        when(scanRepository.findScanTotalsForLocation(1L)).thenReturn(totals);

        assertEquals(totals, scanService.getScanTotalsForLocation(1L));
    }
}
