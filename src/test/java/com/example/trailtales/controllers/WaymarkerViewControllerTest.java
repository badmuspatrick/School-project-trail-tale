package com.example.trailtales.controllers;

import com.example.trailtales.models.Waymarker;
import com.example.trailtales.repositories.WaymarkerCollectionRepository;
import com.example.trailtales.repositories.WaymarkerRepository;
import com.example.trailtales.repositories.WaymarkerViewRepository;
import com.example.trailtales.services.WaymarkerScanService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class WaymarkerViewControllerTest {
    private WaymarkerViewRepository viewRepository;
    private WaymarkerController controller;
    private Model model;

    // Before each creates a fresh controller, repositories, and model per test.
    @BeforeEach
    void setUp() {
        WaymarkerRepository repository = mock(WaymarkerRepository.class);

        viewRepository = mock(WaymarkerViewRepository.class);

        controller = new WaymarkerController(repository, viewRepository, mock(WaymarkerCollectionRepository.class),
                mock(WaymarkerScanService.class));

        model = new ExtendedModelMap();
    }

    // Verify that selecting a valid waymarker returns a correct template and passes the waymarker into it
    @Test
    void shouldDisplayWaymarkerWhenIdIsValid() {
        Waymarker waymarker = new Waymarker();
        waymarker.setId(1);
        waymarker.setName("Old Oak Tree");

        when(viewRepository.findById(1)).thenReturn(Optional.of(waymarker));

        String view = controller.viewWaymarker(1, model);
        assertEquals("waymarker", view);
        assertEquals(waymarker, model.getAttribute("waymarker"));

    }

    // Covers when a waymarker is deleted or a user enters a wrong URL
    @Test
    void shouldDisplayNotFoundPageWhenIdIsInvalid() {
        // Arrange
        when(viewRepository.findById(999)).thenReturn(Optional.empty());

        String view = controller.viewWaymarker(999, model);

        assertEquals("waymarkerNotFound", view);
    }

    // Verifies controller provides the correct flag to the template
    @Test
    void shouldNotMarkWaymarkerAsFoundWhenViewedById() {
        Waymarker waymarker = new Waymarker();
        waymarker.setId(1);

        when(viewRepository.findById(1)).thenReturn(Optional.of(waymarker));

        controller.viewWaymarker(1, model);
        assertEquals(false, model.getAttribute("wasFound"));
    }
}
