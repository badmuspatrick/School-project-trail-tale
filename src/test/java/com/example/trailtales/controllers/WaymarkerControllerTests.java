package com.example.trailtales.controllers;

import com.example.trailtales.models.UserProfile;
import com.example.trailtales.models.UserStats;
import com.example.trailtales.models.UserType;
import com.example.trailtales.models.Waymarker;
import com.example.trailtales.repositories.WaymarkerCollectionRepository;
import com.example.trailtales.repositories.WaymarkerRepository;
import com.example.trailtales.repositories.WaymarkerViewRepository;
import com.example.trailtales.security.TrailTalesUserDetails;
import com.example.trailtales.services.PointsService;
import com.example.trailtales.services.WaymarkerScanService;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ConcurrentModel;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class WaymarkerControllerTests {

    private final WaymarkerRepository waymarkerRepository = mock(WaymarkerRepository.class);
    private final WaymarkerController waymarkerController;
    private final WaymarkerViewRepository waymarkerViewRepository = mock(WaymarkerViewRepository.class);
    private final WaymarkerCollectionRepository waymarkerCollectionRepository = mock(WaymarkerCollectionRepository.class);
    private final WaymarkerScanService waymarkerScanService = mock(WaymarkerScanService.class);

    public WaymarkerControllerTests() {
        waymarkerController = new WaymarkerController(waymarkerRepository, waymarkerViewRepository,
                waymarkerCollectionRepository, waymarkerScanService);
    }

    @Test
    void correctCodeFindsWaymarker() {
        Waymarker oakTree = new Waymarker();
        oakTree.setAccessCode("ABC123");
        oakTree.setName("Oak Tree");
        oakTree.setLatitude(51.4869);
        oakTree.setLongitude(-3.2720);

        when(waymarkerRepository.findWaymarkerByAccessCode("ABC123")).thenReturn(Optional.of(oakTree));

        String page = waymarkerController.showWaymarker("ABC123", 51.4869, -3.2720, new ConcurrentModel(), null, new RedirectAttributesModelMap());

        assertEquals("waymarker", page);
    }

    @Test
    void unknownCodeRedirectsToErrorPage() {

        when(waymarkerRepository.findWaymarkerByAccessCode("NOPE")).thenReturn(Optional.empty());

        String page = waymarkerController.showWaymarker("NOPE", null, null, new ConcurrentModel(), null, new RedirectAttributesModelMap());

        assertEquals("waymarkerNotFound", page);
    }

    @Test
    void enteredCodeReturnsStoredCode() {
        Waymarker oakTree = new Waymarker();
        oakTree.setAccessCode("ABC123");
        oakTree.setName("Oak Tree");

        when(waymarkerRepository.findWaymarkerByAccessCode("abc123")).thenReturn(Optional.of(oakTree));

        String codeResponse = waymarkerController.codeToWaymarker("abc123");

        assertEquals("ABC123", codeResponse);
    }

    @Test
    void unknownEnteredCodeReturnsEmpty() {

        when(waymarkerRepository.findWaymarkerByAccessCode("NOPE")).thenReturn(Optional.empty());

        String codeResponse = waymarkerController.codeToWaymarker("NOPE");

        assertEquals("", codeResponse);
    }

    @Test
    void loggedInUserCollectsNewWaymarker() {
        Waymarker oakTree = new Waymarker();
        oakTree.setId(1);
        oakTree.setAccessCode("ABC123");
        oakTree.setName("Oak Tree");
        oakTree.setLatitude(51.4869);
        oakTree.setLongitude(-3.2720);

        UserProfile profile = new UserProfile(7L, "testuser", UserType.CHILD, new UserStats(0));
        TrailTalesUserDetails currentUser = new TrailTalesUserDetails(profile, "password", true, new String[]{"USER"});

        when(waymarkerRepository.findWaymarkerByAccessCode("ABC123")).thenReturn(Optional.of(oakTree));
        when(waymarkerCollectionRepository.hasCollectedWaymarker(7L, 1)).thenReturn(false);

        waymarkerController.showWaymarker("ABC123", 51.4869, -3.2720, new ConcurrentModel(), currentUser, new RedirectAttributesModelMap());

        verify(waymarkerCollectionRepository).createCollectionRecord(7L, 1);
    }

    @Test
    void loggedInUserDoesNotCollectSameWaymarkerTwice() {
        Waymarker oakTree = new Waymarker();
        oakTree.setId(1);
        oakTree.setAccessCode("ABC123");
        oakTree.setName("Oak Tree");
        oakTree.setLatitude(51.4869);
        oakTree.setLongitude(-3.2720);

        UserProfile profile = new UserProfile(7L, "testuser", UserType.CHILD, new UserStats(0));
        TrailTalesUserDetails currentUser = new TrailTalesUserDetails(profile, "password", true, new String[]{"USER"});

        when(waymarkerRepository.findWaymarkerByAccessCode("ABC123")).thenReturn(Optional.of(oakTree));
        when(waymarkerCollectionRepository.hasCollectedWaymarker(7L, 1)).thenReturn(true);

        waymarkerController.showWaymarker("ABC123", 51.4869, -3.2720, new ConcurrentModel(), currentUser, new RedirectAttributesModelMap());

        verify(waymarkerCollectionRepository, never()).createCollectionRecord(7L, 1);
    }

    @Test
    void newCollectionTellsPageHowManyPointsWereEarned() {
        Waymarker oakTree = new Waymarker();
        oakTree.setId(1);
        oakTree.setAccessCode("ABC123");
        oakTree.setName("Oak Tree");
        oakTree.setLatitude(51.4869);
        oakTree.setLongitude(-3.2720);

        UserProfile profile = new UserProfile(7L, "testuser", UserType.CHILD, new UserStats(0));
        TrailTalesUserDetails currentUser = new TrailTalesUserDetails(profile, "password", true, new String[]{"USER"});

        when(waymarkerRepository.findWaymarkerByAccessCode("ABC123")).thenReturn(Optional.of(oakTree));
        when(waymarkerCollectionRepository.hasCollectedWaymarker(7L, 1)).thenReturn(false);

        ConcurrentModel model = new ConcurrentModel();
        waymarkerController.showWaymarker("ABC123", 51.4869, -3.2720, model, currentUser, new RedirectAttributesModelMap());

        assertEquals(PointsService.POINTS_PER_WAYMARKER, model.getAttribute("pointsEarned"));
    }

    @Test
    void alreadyCollectedWaymarkerEarnsNoPoints() {
        Waymarker oakTree = new Waymarker();
        oakTree.setId(1);
        oakTree.setAccessCode("ABC123");
        oakTree.setName("Oak Tree");
        oakTree.setLatitude(51.4869);
        oakTree.setLongitude(-3.2720);

        UserProfile profile = new UserProfile(7L, "testuser", UserType.CHILD, new UserStats(0));
        TrailTalesUserDetails currentUser = new TrailTalesUserDetails(profile, "password", true, new String[]{"USER"});

        when(waymarkerRepository.findWaymarkerByAccessCode("ABC123")).thenReturn(Optional.of(oakTree));
        when(waymarkerCollectionRepository.hasCollectedWaymarker(7L, 1)).thenReturn(true);

        ConcurrentModel model = new ConcurrentModel();
        waymarkerController.showWaymarker("ABC123", 51.4869, -3.2720, model, currentUser, new RedirectAttributesModelMap());

        assertNull(model.getAttribute("pointsEarned"));
    }

    @Test
    void unknownCodeEarnsNoPointsAndCollectsNothing() {
        UserProfile profile = new UserProfile(7L, "testuser", UserType.CHILD, new UserStats(0));
        TrailTalesUserDetails currentUser = new TrailTalesUserDetails(profile, "password", true, new String[]{"USER"});

        when(waymarkerRepository.findWaymarkerByAccessCode("NOPE")).thenReturn(Optional.empty());

        ConcurrentModel model = new ConcurrentModel();
        waymarkerController.showWaymarker("NOPE", null, null, model, currentUser, new RedirectAttributesModelMap());

        assertNull(model.getAttribute("pointsEarned"));
        verifyNoInteractions(waymarkerCollectionRepository);
    }

    @Test
    void userTooFarAwayIsRedirectedAndDoesNotCollect() {
        Waymarker oakTree = new Waymarker();
        oakTree.setId(1);
        oakTree.setAccessCode("ABC123");
        oakTree.setName("Oak Tree");
        oakTree.setLatitude(51.4869);
        oakTree.setLongitude(-3.2720);

        UserProfile profile = new UserProfile(7L, "testuser", UserType.CHILD, new UserStats(0));
        TrailTalesUserDetails currentUser = new TrailTalesUserDetails(profile, "password", true, new String[]{"USER"});

        when(waymarkerRepository.findWaymarkerByAccessCode("ABC123")).thenReturn(Optional.of(oakTree));

        // About 1km north of the Oak Tree
        String page = waymarkerController.showWaymarker("ABC123", 51.4959, -3.2720, new ConcurrentModel(), currentUser, new RedirectAttributesModelMap());

        assertEquals("redirect:/waymarkers/1", page);
        verify(waymarkerCollectionRepository, never()).createCollectionRecord(7L, 1);
    }

    @Test
    void userWithNoLocationIsRedirectedAndDoesNotCollect() {
        Waymarker oakTree = new Waymarker();
        oakTree.setId(1);
        oakTree.setAccessCode("ABC123");
        oakTree.setName("Oak Tree");
        oakTree.setLatitude(51.4869);
        oakTree.setLongitude(-3.2720);

        UserProfile profile = new UserProfile(7L, "testuser", UserType.CHILD, new UserStats(0));
        TrailTalesUserDetails currentUser = new TrailTalesUserDetails(profile, "password", true, new String[]{"USER"});

        when(waymarkerRepository.findWaymarkerByAccessCode("ABC123")).thenReturn(Optional.of(oakTree));

        String page = waymarkerController.showWaymarker("ABC123", null, null, new ConcurrentModel(), currentUser, new RedirectAttributesModelMap());

        assertEquals("redirect:/waymarkers/1", page);
        verify(waymarkerCollectionRepository, never()).createCollectionRecord(7L, 1);
    }

    @Test
    void scannedLinkReturnsStoredCode() {
        Waymarker oakTree = new Waymarker();
        oakTree.setAccessCode("ABC123");
        oakTree.setName("Oak Tree");

        when(waymarkerRepository.findWaymarkerByAccessCode("ABC123")).thenReturn(Optional.of(oakTree));

        String codeResponse = waymarkerController.codeToWaymarker("http://localhost:8080/waymarker/ABC123");

        assertEquals("ABC123", codeResponse);
    }

    // ---------- Story #98: Record scans per waymarker ----------

    @Test
    void guestScanOfQrCodeIsRecorded() {
        Waymarker oakTree = new Waymarker();
        oakTree.setId(1);
        oakTree.setAccessCode("ABC123");

        when(waymarkerRepository.findWaymarkerByAccessCode("ABC123")).thenReturn(Optional.of(oakTree));

        // null means nobody is logged in
        waymarkerController.showWaymarker("ABC123", null, null, new ConcurrentModel(), null, new RedirectAttributesModelMap());

        verify(waymarkerScanService).recordScan(1, null);
    }

    @Test
    void loggedInScanOfQrCodeIsRecordedWithTheUser() {
        Waymarker oakTree = new Waymarker();
        oakTree.setId(1);
        oakTree.setAccessCode("ABC123");

        UserProfile profile = new UserProfile(7L, "testuser", UserType.CHILD, new UserStats(0));
        TrailTalesUserDetails currentUser = new TrailTalesUserDetails(profile, "password", true, new String[]{"USER"});

        when(waymarkerRepository.findWaymarkerByAccessCode("ABC123")).thenReturn(Optional.of(oakTree));
        when(waymarkerCollectionRepository.hasCollectedWaymarker(7L, 1)).thenReturn(true);

        waymarkerController.showWaymarker("ABC123", null, null, new ConcurrentModel(), currentUser, new RedirectAttributesModelMap());

        verify(waymarkerScanService).recordScan(1, currentUser);
    }

    @Test
    void unknownCodeIsNotRecordedAsAScan() {
        when(waymarkerRepository.findWaymarkerByAccessCode("NOPE")).thenReturn(Optional.empty());

        waymarkerController.showWaymarker("NOPE", null, null, new ConcurrentModel(), null, new RedirectAttributesModelMap());

        verifyNoInteractions(waymarkerScanService);
    }

    @Test
    void openingWaymarkerFromTheMenusIsNotAScan() {
        Waymarker oakTree = new Waymarker();
        oakTree.setId(1);

        when(waymarkerViewRepository.findById(1)).thenReturn(Optional.of(oakTree));

        waymarkerController.viewWaymarker(1, new ConcurrentModel());

        verifyNoInteractions(waymarkerScanService);
    }

    // Task #102: the child description is sent to the page as missions for the Child Mode game
    @Test
    void childDescriptionIsSentToThePageAsMissions() {
        Waymarker duckPond = new Waymarker();
        duckPond.setId(2);
        duckPond.setDescription("Watch the pond. Can you spot a duck? Tell someone what you saw.");

        when(waymarkerViewRepository.findById(2)).thenReturn(Optional.of(duckPond));

        ConcurrentModel model = new ConcurrentModel();
        waymarkerController.viewWaymarker(2, model);

        List<?> missions = (List<?>) model.getAttribute("childMissions");
        assertEquals(2, missions.size());
        assertEquals(PointsService.POINTS_PER_CHILD_MISSION, model.getAttribute("pointsPerMission"));
    }
}
