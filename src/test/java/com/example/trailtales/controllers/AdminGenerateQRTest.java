package com.example.trailtales.controllers;

import com.example.trailtales.repositories.WaymarkerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ConcurrentModel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

// TEMPORARY TEST FILE UNTIL IT GETS INTEGRATED INTO THE ADMIN PAGE. CAN BE DELETED ONCE DONE.

public class AdminGenerateQRTest {

    private final AdminGenerateQR adminGeneratedQR;
    private final WaymarkerRepository waymarkerRepository = mock(WaymarkerRepository.class);

    public AdminGenerateQRTest() {
        adminGeneratedQR = new AdminGenerateQR(waymarkerRepository);
    }

    @Test
    void listWaymarkersReturnsCorrectRoute() {
        ConcurrentModel model = new ConcurrentModel();
        String routeOut = adminGeneratedQR.listWaymarkers(model);

        assertEquals("admin/generate-qr", routeOut);
    }
}
