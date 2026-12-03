package com.example.trailtales.controllers;

import com.example.trailtales.models.Waymarker;
import com.example.trailtales.repositories.WaymarkerCollectionRepository;
import com.example.trailtales.repositories.WaymarkerRepository;
import com.example.trailtales.repositories.WaymarkerViewRepository;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ConcurrentModel;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class WaymarkerControllerTests {

    private final WaymarkerRepository waymarkerRepository = mock(WaymarkerRepository.class);
    private final WaymarkerController waymarkerController;
    private final WaymarkerViewRepository waymarkerViewRepository = mock(WaymarkerViewRepository.class);
    private final WaymarkerCollectionRepository waymarkerCollectionRepository = mock(WaymarkerCollectionRepository.class);

    public WaymarkerControllerTests() {
        waymarkerController = new WaymarkerController(waymarkerRepository, waymarkerViewRepository, waymarkerCollectionRepository);
    }

    @Test
    void correctCodeFindsWaymarker() {
        Waymarker oakTree = new Waymarker();
        oakTree.setAccessCode("ABC123");
        oakTree.setName("Oak Tree");

        when(waymarkerRepository.findWaymarkerByAccessCode("ABC123")).thenReturn(Optional.of(oakTree));

        String page = waymarkerController.showWaymarker("ABC123", new ConcurrentModel(), null);

        assertEquals("waymarker", page);
    }

    @Test
    void unknownCodeRedirectsToErrorPage() {

        when(waymarkerRepository.findWaymarkerByAccessCode("NOPE")).thenReturn(Optional.empty());

        String page = waymarkerController.showWaymarker("NOPE", new ConcurrentModel(), null);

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
}
