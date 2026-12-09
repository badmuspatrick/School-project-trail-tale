package com.example.trailtales.controllers;

import com.example.trailtales.models.TrailCollection;
import com.example.trailtales.models.TrailWaymarkerProgress;
import com.example.trailtales.models.UserProfile;
import com.example.trailtales.models.UserStats;
import com.example.trailtales.models.UserType;
import com.example.trailtales.repositories.WaymarkerCollectionRepository;
import com.example.trailtales.security.TrailTalesUserDetails;
import com.example.trailtales.services.PointsService;
import com.example.trailtales.services.SignUpService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.ui.ConcurrentModel;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AccountControllerTests {

    // Fake (mock) versions of the classes the controller needs, so no real database is used
    private final WaymarkerCollectionRepository repository = mock(WaymarkerCollectionRepository.class);
    private final PointsService pointsService = mock(PointsService.class);

    private final AccountController controller = new AccountController(
            mock(PasswordEncoder.class), mock(SignUpService.class), repository, pointsService);

    // The logged in user, with id 7
    private final UserProfile profile = new UserProfile(7L, "testuser", UserType.CHILD, new UserStats(0));
    private final TrailTalesUserDetails currentUser =
            new TrailTalesUserDetails(profile, "password", true, new String[]{"USER"});

    @Test
    void returnsTheAccountPage() {
        when(repository.findCollectedTrails(7L)).thenReturn(List.of());

        String page = controller.account(currentUser, new ConcurrentModel());

        assertEquals("account", page);
    }

    @Test
    void addsTheUsersPointsToThePage() {
        when(repository.findCollectedTrails(7L)).thenReturn(List.of());
        when(pointsService.totalPoints(7L)).thenReturn(350);
        ConcurrentModel model = new ConcurrentModel();

        controller.account(currentUser, model);

        assertEquals(350, model.getAttribute("totalPoints"));
    }

    @Test
    void addsTheWaymarkerProgressToEachTrail() {
        // A trail with one collected waymarker
        TrailCollection trail = new TrailCollection();
        trail.setId(1);
        List<TrailWaymarkerProgress> waymarkers = List.of(
                new TrailWaymarkerProgress(1, "Old Oak Tree", null, 1, true));

        when(repository.findCollectedTrails(7L)).thenReturn(List.of(trail));
        when(repository.findTrailWaymarkersWithProgress(7L, 1)).thenReturn(waymarkers);

        controller.account(currentUser, new ConcurrentModel());

        assertEquals(waymarkers, trail.getWaymarkers());
    }
}
