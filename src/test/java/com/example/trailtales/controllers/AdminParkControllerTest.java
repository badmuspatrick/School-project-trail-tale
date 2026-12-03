
package com.example.trailtales.controllers;

import com.example.trailtales.services.ParkService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
class AdminParkControllerTest {

    @Mock
    private ParkService parkService;

    @InjectMocks
    private AdminParkController controller;

    @Test
    void deleteNonexistentParkDisplaysError() {
        Integer parkId = 999999;

        doThrow(new IllegalArgumentException(
                "park not found with id: " + parkId
        )).when(parkService).deletePark(parkId);

        RedirectAttributesModelMap redirectAttributes =
                new RedirectAttributesModelMap();

        String result = controller.deletePark(
                parkId,
                redirectAttributes
        );

        assertEquals("redirect:/admin/parks", result);

        assertEquals(
                "park not found with id: 999999",
                redirectAttributes.getFlashAttributes().get("errorMessage")
        );
    }
}
