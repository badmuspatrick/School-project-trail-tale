package com.example.trailtales.controllers;

import com.example.trailtales.models.WaymarkerScanTotal;
import com.example.trailtales.repositories.BrowseTrailRepository;
import com.example.trailtales.services.WaymarkerScanService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.ui.ConcurrentModel;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

// AI-GENERATED (Claude Code, Claude Opus 5.5): the Mockito set-up and the tests in this class.
// Code review by Patrick:
// - I checked that each test calls showWaymarkerScans and checks the right result for that role.
// - I ran all 4 tests and they pass.
// - Error handling: an ordinary user and an admin with no location are both tested and refused.
// - Not covered: the page itself isn't rendered, so I checked the template in the browser.
// Tests for the admin "Waymarker scans" page (story #98)
class AdminWaymarkerScanControllerTests {

    private final WaymarkerScanService scanService = mock(WaymarkerScanService.class);
    private final BrowseTrailRepository trails = mock(BrowseTrailRepository.class);
    private final AdminWaymarkerScanController controller = new AdminWaymarkerScanController(scanService, trails);

    // Builds a logged-in account with the given roles
    private Authentication account(String username, String... roles) {
        return new UsernamePasswordAuthenticationToken(username, "password", AuthorityUtils.createAuthorityList(roles));
    }

    @Test
    void adminSeesEveryWaymarkerAtTheirLocation() {
        List<WaymarkerScanTotal> totals = List.of(
                new WaymarkerScanTotal(1, "Old Oak Tree", 2, 5, 2),
                new WaymarkerScanTotal(4, "Fern Grove", 0, 2, 1));
        when(trails.findAssignedLocationId("admin")).thenReturn(Optional.of(1L));
        when(scanService.getScanTotalsForLocation(1L)).thenReturn(totals);

        ConcurrentModel model = new ConcurrentModel();
        String page = controller.showWaymarkerScans(account("admin", "ROLE_ADMIN"), model);

        assertEquals("admin-waymarker-scans", page);
        assertEquals(totals, model.getAttribute("scanTotals"));
        verify(scanService, never()).getScanTotalsForAllWaymarkers();
    }

    @Test
    void superuserSeesWaymarkersAtEveryLocation() {
        List<WaymarkerScanTotal> totals = List.of(new WaymarkerScanTotal(5, "Bristol Bench", 0, 1, 1));
        when(scanService.getScanTotalsForAllWaymarkers()).thenReturn(totals);

        ConcurrentModel model = new ConcurrentModel();
        controller.showWaymarkerScans(account("superuser", "ROLE_SUPERUSER"), model);

        assertEquals(totals, model.getAttribute("scanTotals"));
    }

    @Test
    void adminWithNoLocationIsRefused() {
        when(trails.findAssignedLocationId("newadmin")).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> controller.showWaymarkerScans(account("newadmin", "ROLE_ADMIN"), new ConcurrentModel()));
        verifyNoInteractions(scanService);
    }

    @Test
    void ordinaryUserIsRefused() {
        assertThrows(ResponseStatusException.class,
                () -> controller.showWaymarkerScans(account("user", "ROLE_USER"), new ConcurrentModel()));
        verifyNoInteractions(scanService);
    }
}
