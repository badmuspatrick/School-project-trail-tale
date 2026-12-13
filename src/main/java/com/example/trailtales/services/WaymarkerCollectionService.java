package com.example.trailtales.services;

import com.example.trailtales.repositories.WaymarkerCollectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WaymarkerCollectionService {

    private final WaymarkerCollectionRepository repository;

    // Retrieve IDs of waymarkers collected by a given user
    public List<Integer> getCollectedWaymarkerIds(Long userId) {
        List<Integer> collectedIds = repository.findCollectedWaymarkerIds(userId);
        List<Integer> results = new ArrayList<>();

        for (int i = 0; i < collectedIds.size(); i++) {
            results.add(collectedIds.get(i));
        }

        return results;
    }
}
