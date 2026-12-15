
package com.example.trailtales.controllers;

import com.example.trailtales.services.LocationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doThrow;

//chatgpt helped with this test
@ExtendWith(MockitoExtension.class)
class AdminLocationControllerTest {

    @Mock
    private LocationService locationService;

    @InjectMocks
    private AdminLocationController controller;

    @Test
    void deleteNonexistentLocationDisplaysError() {
        Integer locationId = 999999;

        doThrow(new IllegalArgumentException(
                "park not found with id: " + locationId
        )).when(locationService).deleteLocation(locationId);

        RedirectAttributesModelMap redirectAttributes =
                new RedirectAttributesModelMap();

        String result = controller.deleteLocation(
                locationId,
                redirectAttributes
        );

        assertEquals("redirect:/admin/locations", result);

        assertEquals(
                "park not found with id: 999999",
                redirectAttributes.getFlashAttributes().get("errorMessage")
        );
    }
}
