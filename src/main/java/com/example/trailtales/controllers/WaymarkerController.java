package com.example.trailtales.controllers;

import com.example.trailtales.models.Waymarker;
import com.example.trailtales.repositories.WaymarkerRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Optional;

@Controller
public class WaymarkerController {

    private final WaymarkerRepository waymarkerRepository;

    public WaymarkerController(WaymarkerRepository waymarkerRepository) {
        this.waymarkerRepository = waymarkerRepository;
    }

    @GetMapping("/waymarker/{accessCode}")
    public String showWaymarker(@PathVariable String accessCode, Model model) {

        Optional<Waymarker> result = waymarkerRepository.findByAccessCode(accessCode);

        if (result.isEmpty()) {
            return "waymarkerNotFound";
        }

        model.addAttribute("waymarker", result.get());
        return "waymarker";
    }
}
