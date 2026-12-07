package com.example.trailtales.services;

import com.example.trailtales.repositories.WaymarkerCollectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PointsService {

    // Temporary placeholder points per waymarker, can be changed or expanded upon later
    public static final int POINTS_PER_WAYMARKER = 10;

    private final WaymarkerCollectionRepository waymarkerCollectionRepository;

    // A user's points is their number of collected waymarkers multiplied by the points per waymarker
    public int totalPoints(Long userId) {
        return waymarkerCollectionRepository.countCollectedWaymarkers(userId) * POINTS_PER_WAYMARKER;
    }
}
