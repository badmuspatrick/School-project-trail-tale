package com.example.trailtales.services;

import com.example.trailtales.repositories.ChildChallengeRepository;
import com.example.trailtales.repositories.WaymarkerCollectionRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PointsServiceTests {

    private final WaymarkerCollectionRepository repository = mock(WaymarkerCollectionRepository.class);
    private final ChildChallengeRepository childChallengeRepository = mock(ChildChallengeRepository.class);
    private final PointsService service = new PointsService(repository, childChallengeRepository);

    @Test
    void userWithNoCollectionsHasZeroPoints() {
        when(repository.countCollectedWaymarkers(7L)).thenReturn(0);

        assertEquals(0, service.totalPoints(7L));
    }

    @Test
    void totalPointsIsPointsPerWaymarkerTimesCollectedCount() {
        when(repository.countCollectedWaymarkers(7L)).thenReturn(3);

        assertEquals(3 * PointsService.POINTS_PER_WAYMARKER, service.totalPoints(7L));
    }

    // Task #102: Child Mode bonus points are added on top of the collection points
    @Test
    void childModeBonusPointsAreAddedToTheTotal() {
        when(repository.countCollectedWaymarkers(7L)).thenReturn(3);
        when(childChallengeRepository.totalBonusPoints(7L)).thenReturn(18);

        assertEquals(3 * PointsService.POINTS_PER_WAYMARKER + 18, service.totalPoints(7L));
    }
}
