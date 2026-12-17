package com.example.trailtales.services;

import com.example.trailtales.models.ChildChallengeResult;
import com.example.trailtales.models.Waymarker;
import com.example.trailtales.repositories.ChildChallengeRepository;
import com.example.trailtales.repositories.WaymarkerCollectionRepository;
import com.example.trailtales.repositories.WaymarkerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Mockito tests for ChildChallengeService: the repositories are fakes, so no database is needed.
// Mockito guide: https://site.mockito.org/
// AI-GENERATED (Claude Code, Claude Opus 5.5): the Mockito set-up and the tests in this class.
// Code review by Patrick:
// - I checked that the mocked methods are the ones completeChallenge really calls, and worked out the points by hand.
// - I ran all 5 tests and they pass.
// - Error handling: an unknown code, a waymarker that isn't collected and a double tap are all tested.
class ChildChallengeServiceTests {

    private final WaymarkerRepository waymarkerRepository = mock(WaymarkerRepository.class);
    private final WaymarkerCollectionRepository collectionRepository = mock(WaymarkerCollectionRepository.class);
    private final ChildChallengeRepository childChallengeRepository = mock(ChildChallengeRepository.class);
    private final PointsService pointsService = mock(PointsService.class);
    private final ChildChallengeService service = new ChildChallengeService(
            waymarkerRepository, collectionRepository, childChallengeRepository, pointsService);

    private static final Long USER_ID = 2L;

    // A waymarker whose child text makes 3 missions (the question joins the first one)
    @BeforeEach
    void setUp() {
        Waymarker duckPond = new Waymarker();
        duckPond.setId(2);
        duckPond.setAccessCode("DEF456");
        duckPond.setDescription("Watch the pond. Can you spot a duck? Look near the edge. Tell someone what you saw.");

        when(waymarkerRepository.findWaymarkerByAccessCode("DEF456")).thenReturn(Optional.of(duckPond));
        when(pointsService.totalPoints(USER_ID)).thenReturn(26);
    }

    @Test
    void finishingForTheFirstTimeSavesPointsForEveryMission() {
        when(collectionRepository.hasCollectedWaymarker(USER_ID, 2)).thenReturn(true);
        when(childChallengeRepository.hasCompleted(USER_ID, 2)).thenReturn(false);

        ChildChallengeResult result = service.completeChallenge(USER_ID, "DEF456");

        int expectedPoints = 3 * PointsService.POINTS_PER_CHILD_MISSION;
        verify(childChallengeRepository).recordCompletion(USER_ID, 2, expectedPoints);
        assertEquals(expectedPoints, result.pointsEarned());
        assertFalse(result.alreadyCompleted());
        assertEquals(26, result.totalPoints());
    }

    @Test
    void finishingAgainDoesNotSaveMorePoints() {
        when(collectionRepository.hasCollectedWaymarker(USER_ID, 2)).thenReturn(true);
        when(childChallengeRepository.hasCompleted(USER_ID, 2)).thenReturn(true);

        ChildChallengeResult result = service.completeChallenge(USER_ID, "DEF456");

        verify(childChallengeRepository, never()).recordCompletion(anyLong(), anyInt(), anyInt());
        assertEquals(0, result.pointsEarned());
        assertTrue(result.alreadyCompleted());
    }

    @Test
    void userWhoHasNotScannedTheWaymarkerCannotEarnPoints() {
        when(collectionRepository.hasCollectedWaymarker(USER_ID, 2)).thenReturn(false);

        assertThrows(IllegalStateException.class, () -> service.completeChallenge(USER_ID, "DEF456"));
        verify(childChallengeRepository, never()).recordCompletion(anyLong(), anyInt(), anyInt());
    }

    @Test
    void unknownAccessCodeIsRejected() {
        when(waymarkerRepository.findWaymarkerByAccessCode("NOPE")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.completeChallenge(USER_ID, "NOPE"));
    }

    @Test
    void doubleTapIsTreatedAsAlreadyCompleted() {
        when(collectionRepository.hasCollectedWaymarker(USER_ID, 2)).thenReturn(true);
        when(childChallengeRepository.hasCompleted(USER_ID, 2)).thenReturn(false);
        doThrow(new DuplicateKeyException("duplicate"))
                .when(childChallengeRepository).recordCompletion(anyLong(), anyInt(), anyInt());

        ChildChallengeResult result = service.completeChallenge(USER_ID, "DEF456");

        assertEquals(0, result.pointsEarned());
        assertTrue(result.alreadyCompleted());
    }
}
