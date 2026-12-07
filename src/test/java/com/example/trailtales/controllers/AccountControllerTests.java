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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Tests the /account page controller with the repository and points service mocked
class AccountControllerTests {

    private final WaymarkerCollectionRepository waymarkerCollectionRepository = mock(WaymarkerCollectionRepository.class);
    private final PointsService pointsService = mock(PointsService.class);
    private final AccountController accountController = new AccountController(
            mock(PasswordEncoder.class), mock(SignUpService.class), waymarkerCollectionRepository, pointsService);

    private final UserProfile profile = new UserProfile(7L, "testuser", UserType.CHILD, new UserStats(0));
    private final TrailTalesUserDetails currentUser =
            new TrailTalesUserDetails(profile, "password", true, new String[]{"USER"});

    private TrailCollection trail(int id, String name) {
        TrailCollection trail = new TrailCollection();
        trail.setId(id);
        trail.setName(name);
        return trail;
    }

    @Test
    void returnsTheAccountPage() {
        when(waymarkerCollectionRepository.findCollectedTrails(7L)).thenReturn(List.of());

        String page = accountController.account(currentUser, new ConcurrentModel());

        assertEquals("account", page);
    }

    @Test
    void addsTheUsersProfileAndPointsToThePage() {
        when(waymarkerCollectionRepository.findCollectedTrails(7L)).thenReturn(List.of());
        when(pointsService.totalPoints(7L)).thenReturn(350);
        ConcurrentModel model = new ConcurrentModel();

        accountController.account(currentUser, model);

        assertSame(profile, model.getAttribute("userProfile"));
        assertEquals(350, model.getAttribute("totalPoints"));
    }

    @Test
    void addsEveryWaymarkerWithProgressToEachTrail() {
        TrailCollection bute = trail(1, "Bute Trail");
        TrailCollection castellCoch = trail(2, "Castell Coch");
        List<TrailWaymarkerProgress> buteWaymarkers = List.of(
                new TrailWaymarkerProgress(1, "Old Oak Tree", null, 1, true),
                new TrailWaymarkerProgress(3, "Stone Bridge", null, 2, false)
        );
        List<TrailWaymarkerProgress> castellCochWaymarkers = List.of(
                new TrailWaymarkerProgress(1, "Old Oak Tree", null, 1, true)
        );

        when(waymarkerCollectionRepository.findCollectedTrails(7L)).thenReturn(List.of(bute, castellCoch));
        when(waymarkerCollectionRepository.findTrailWaymarkersWithProgress(7L, 1)).thenReturn(buteWaymarkers);
        when(waymarkerCollectionRepository.findTrailWaymarkersWithProgress(7L, 2)).thenReturn(castellCochWaymarkers);
        ConcurrentModel model = new ConcurrentModel();

        accountController.account(currentUser, model);

        @SuppressWarnings("unchecked")
        List<TrailCollection> trails = (List<TrailCollection>) model.getAttribute("trailCollections");
        assertEquals(2, trails.size());
        assertSame(buteWaymarkers, trails.get(0).getWaymarkers());
        assertSame(castellCochWaymarkers, trails.get(1).getWaymarkers());
    }

    @Test
    void looksUpProgressForTheLoggedInUserOnly() {
        when(waymarkerCollectionRepository.findCollectedTrails(7L)).thenReturn(List.of(trail(1, "Bute Trail")));

        accountController.account(currentUser, new ConcurrentModel());

        verify(waymarkerCollectionRepository).findTrailWaymarkersWithProgress(7L, 1);
        verify(waymarkerCollectionRepository, never()).findTrailWaymarkersWithProgress(8L, 1);
    }

    @Test
    void noTrailsMeansNoWaymarkerLookups() {
        when(waymarkerCollectionRepository.findCollectedTrails(7L)).thenReturn(List.of());
        ConcurrentModel model = new ConcurrentModel();

        accountController.account(currentUser, model);

        assertTrue(((List<?>) model.getAttribute("trailCollections")).isEmpty());
        verify(waymarkerCollectionRepository, never()).findTrailWaymarkersWithProgress(anyLong(), anyInt());
    }
}
