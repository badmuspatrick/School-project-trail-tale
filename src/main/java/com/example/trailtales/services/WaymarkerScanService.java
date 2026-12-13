package com.example.trailtales.services;

import com.example.trailtales.models.WaymarkerScanCount;
import com.example.trailtales.models.WaymarkerScanTotal;
import com.example.trailtales.repositories.WaymarkerScanRepository;
import com.example.trailtales.security.TrailTalesUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

// Business logic for story #98 "Record scans per waymarker".
// The controller calls this service, and this service calls the repository (which runs the SQL).
@Service
@RequiredArgsConstructor
public class WaymarkerScanService {

    private final WaymarkerScanRepository scanRepository;

    // Records one scan of a waymarker by the current user.
    // currentUser is null when a guest (someone who is not logged in) scans the QR code,
    // because Spring's @AuthenticationPrincipal gives null when nobody is logged in:
    // https://docs.spring.io/spring-security/reference/servlet/integrations/mvc.html#mvc-authentication-principal
    public void recordScan(Integer waymarkerId, TrailTalesUserDetails currentUser) {
        // Start by assuming it is a guest, which is saved as NULL in scanned_by_user_id
        Long userId = null;

        // Only ask for the profile if somebody is logged in, otherwise we get a NullPointerException
        if (currentUser != null) {
            // UserProfile is a record, so its fields are private and are read with accessor
            // methods that have brackets: id() not id
            // https://docs.oracle.com/en/java/javase/21/language/records.html
            userId = currentUser.getProfile().id();
        }

        scanRepository.recordScan(waymarkerId, userId);
    }

    // Every waymarker on a trail with its number of scans, for the admin trail details page
    public List<WaymarkerScanCount> getScanCountsForTrail(long trailId) {
        return scanRepository.findScanCountsForTrail(trailId);
    }

    // Every waymarker at one location with its scan totals, including waymarkers that are not on a trail
    public List<WaymarkerScanTotal> getScanTotalsForLocation(long locationId) {
        return scanRepository.findScanTotalsForLocation(locationId);
    }

    // Every waymarker at every location with its scan totals (for superusers)
    public List<WaymarkerScanTotal> getScanTotalsForAllWaymarkers() {
        return scanRepository.findScanTotalsForAllWaymarkers();
    }
}
