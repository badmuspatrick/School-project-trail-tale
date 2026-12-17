package com.example.trailtales.controllers;

import com.example.trailtales.models.WaymarkerScanCount;
import com.example.trailtales.repositories.BrowseTrailRepository;
import com.example.trailtales.services.WaymarkerScanService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.ui.ConcurrentModel;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

// Tests for the "Scans per waymarker" part of the admin trail details page (story #98)
class AdminTrailControllerTests {

    private final BrowseTrailRepository trails = mock(BrowseTrailRepository.class);
    private final WaymarkerScanService scanService = mock(WaymarkerScanService.class);
    private final AdminTrailController controller = new AdminTrailController(trails, scanService);

    // A logged-in admin. UsernamePasswordAuthenticationToken with authorities counts as authenticated:
    // https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html#servlet-authentication-authentication
    private final Authentication admin = new UsernamePasswordAuthenticationToken(
            "admin", "password", AuthorityUtils.createAuthorityList("ROLE_ADMIN"));

    @Test
    void trailDetailsPageShowsScanCountsForEachWaymarker() {
        BrowseTrailRepository.TrailDetails buteTrail =
                new BrowseTrailRepository.TrailDetails(1, "Bute Trail", "A walk", "Cardiff", 2, null);
        List<WaymarkerScanCount> counts = List.of(
                new WaymarkerScanCount(1, "Old Oak Tree", 1, 3, 1),
                new WaymarkerScanCount(2, "Duck Pond", 2, 0, 0));

        when(trails.findAssignedLocationId("admin")).thenReturn(Optional.of(1L));
        when(trails.findDetailsByIdAndLocation(1, 1)).thenReturn(Optional.of(buteTrail));
        when(scanService.getScanCountsForTrail(1)).thenReturn(counts);

        ConcurrentModel model = new ConcurrentModel();
        String page = controller.viewTrail(1, admin, model);

        assertEquals("admin-trail-details", page);
        assertEquals(counts, model.getAttribute("scanCounts"));
    }

    @Test
    void adminCannotSeeScanCountsForATrailAtAnotherLocation() {
        when(trails.findAssignedLocationId("admin")).thenReturn(Optional.of(1L));
        // The trail is not at the admin's location, so the repository finds nothing
        when(trails.findDetailsByIdAndLocation(5, 1)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> controller.viewTrail(5, admin, new ConcurrentModel()));
        verifyNoInteractions(scanService);
    }
    //Test that shows admin can view trails the trail adit form
    @Test
    void adminCanViewExistingTrailInEditForm() {

        BrowseTrailRepository.TrailForEdit trail =
                new BrowseTrailRepository.TrailForEdit(
                        1L,
                        "Bute Trail",
                        "A scenic walk through Bute Park",
                        "Cardiff",
                        "/images/bute-trail.png"
                );
        when(trails.findAssignedLocationId("admin"))
                .thenReturn(Optional.of(1L));

        when(trails.findTrailForEdit(1L, 1L))
                .thenReturn(Optional.of(trail));

        ConcurrentModel model = new ConcurrentModel();
        String page = controller.showEditTrailForm(1L, admin, model);

        assertEquals("admin-trail-edit", page);
        assertEquals(trail, model.getAttribute("trail"));

    }
    //Test to show that admin can view the trails in its assigned location
    @Test
    void adminCanViewTrailsWithinAssignedLocation() {

        List<BrowseTrailRepository.TrailSummary> trailList = List.of(
                new BrowseTrailRepository.TrailSummary(
                        1L, "Bute Trail", "Cardiff", 3L, "/images/bute.jpg"),
                new BrowseTrailRepository.TrailSummary(
                        2L, "CastellCoch", "Cardiff", 4L, "/images/coch.jpg"),
                new BrowseTrailRepository.TrailSummary(
                        3L, "Cardiff Castle", "Cardiff", 2L, "/images/castle.jpg")
        );
        when(trails.findAssignedLocationId("admin"))
                .thenReturn(Optional.of(1L));
        when(trails.findLocationId(1L))
                .thenReturn(trailList);

        ConcurrentModel model = new ConcurrentModel();

        String page = controller.listTrails(admin, model);

        assertEquals("admin-trails", page);
        assertEquals(trailList, model.getAttribute("trails"));

        verify(trails).findLocationId(1L);

    }
    //Test that sprove admin can delete a trail
    @Test
    void adminCanDeleteTrailSuccessfully() {
        when(trails.findAssignedLocationId("admin"))
                .thenReturn(Optional.of(1L));

        when(trails.deleteTrail(5L, 1L))
                .thenReturn(1);

        RedirectAttributesModelMap redirect =
                new RedirectAttributesModelMap();

        String result = controller.deleteTrail(5L, admin, redirect);

        verify(trails).deleteTrail(5L, 1L);

        assertEquals("redirect:/admin/trails", result);
        assertEquals("Trail deleted successfully.",
                redirect.getFlashAttributes().get("success"));
    }
}
