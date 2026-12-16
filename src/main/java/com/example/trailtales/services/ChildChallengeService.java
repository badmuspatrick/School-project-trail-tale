package com.example.trailtales.services;

import com.example.trailtales.models.ChildChallengeResult;
import com.example.trailtales.models.Waymarker;
import com.example.trailtales.repositories.ChildChallengeRepository;
import com.example.trailtales.repositories.WaymarkerCollectionRepository;
import com.example.trailtales.repositories.WaymarkerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

// Saves bonus points when a logged-in child finishes every Child Mode mission on a waymarker.
@Service
@RequiredArgsConstructor
public class ChildChallengeService {

    private final WaymarkerRepository waymarkerRepository;
    private final WaymarkerCollectionRepository waymarkerCollectionRepository;
    private final ChildChallengeRepository childChallengeRepository;
    private final PointsService pointsService;

    // AI-GENERATED (Claude Code, Claude Opus 5.5): this method, including the collected check and the double tap handling.
    // Code review by Patrick:
    // - I checked that it is called from ChildChallengeController (POST /account/child-challenges) with the
    //   logged-in user's id, and followed each repository method it calls.
    // - I tested it by finishing the missions twice, and ran ChildChallengeServiceTests (5 tests).
    // - Error handling: an unknown code gives a 404, a waymarker that isn't collected gives a 403, and
    //   DuplicateKeyException stops a double tap from earning the points twice.
    public ChildChallengeResult completeChallenge(Long userId, String accessCode) {
        Waymarker waymarker = waymarkerRepository.findWaymarkerByAccessCode(accessCode)
                .orElseThrow(() -> new IllegalArgumentException("That waymarker code was not found."));

        // Only someone who has scanned the waymarker's QR code has collected it,
        // so this stops points being earned from home through the menus.
        if (!waymarkerCollectionRepository.hasCollectedWaymarker(userId, waymarker.getId())) {
            throw new IllegalStateException("Scan this waymarker's QR code to earn its bonus points.");
        }

        if (childChallengeRepository.hasCompleted(userId, waymarker.getId())) {
            return new ChildChallengeResult(0, true, pointsService.totalPoints(userId));
        }

        // More missions means more points, e.g. 5 missions x 2 points = 10 bonus points
        int missionCount = ChildMissions.fromDescription(waymarker.getDescription()).size();
        int points = missionCount * PointsService.POINTS_PER_CHILD_MISSION;

        try {
            childChallengeRepository.recordCompletion(userId, waymarker.getId(), points);
        } catch (DuplicateKeyException exception) {
            // Two requests at the same time (e.g. a double tap): the first one already saved it
            return new ChildChallengeResult(0, true, pointsService.totalPoints(userId));
        }

        return new ChildChallengeResult(points, false, pointsService.totalPoints(userId));
    }
}
