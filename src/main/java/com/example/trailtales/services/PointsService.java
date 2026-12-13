package com.example.trailtales.services;

import com.example.trailtales.repositories.ChildChallengeRepository;
import com.example.trailtales.repositories.WaymarkerCollectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PointsService {

    // Temporary placeholder points per waymarker, can be changed or expanded upon later
    public static final int POINTS_PER_WAYMARKER = 10;

    // Child Mode game: bonus points for each mission finished on a waymarker page (task #102)
    public static final int POINTS_PER_CHILD_MISSION = 2;

    private final WaymarkerCollectionRepository waymarkerCollectionRepository;
    private final ChildChallengeRepository childChallengeRepository;

    // A user's points is their number of collected waymarkers multiplied by the points per waymarker,
    // plus any bonus points from finishing Child Mode missions
    public int totalPoints(Long userId) {
        int collectionPoints = waymarkerCollectionRepository.countCollectedWaymarkers(userId) * POINTS_PER_WAYMARKER;
        int bonusPoints = childChallengeRepository.totalBonusPoints(userId);
        return collectionPoints + bonusPoints;
    }
}
