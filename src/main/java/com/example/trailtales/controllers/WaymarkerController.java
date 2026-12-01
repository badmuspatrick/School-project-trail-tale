package com.example.trailtales.controllers;

import com.example.trailtales.models.Waymarker;
import com.example.trailtales.repositories.WaymarkerRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Optional;

@Controller
public class WaymarkerController {

    private final WaymarkerRepository waymarkerRepository;

    public WaymarkerController(WaymarkerRepository waymarkerRepository) {
        this.waymarkerRepository = waymarkerRepository;
    }

    private Waymarker findWaymarker(String accessCode) {
        Optional<Waymarker> result = waymarkerRepository.findWaymarkerByAccessCode(accessCode);

        return result.orElse(null);
    }

    @GetMapping("/waymarker/{accessCode}")
    public String showWaymarker(@PathVariable String accessCode, Model model) {

        Waymarker waymarker = findWaymarker(accessCode);

        if (waymarker == null) {
            return "waymarkerNotFound";
        }

        model.addAttribute("waymarker", waymarker);
        return "waymarker";
    }

    @GetMapping("/waymarker")
    @ResponseBody
    public String codeToWaymarker(@RequestParam String accessCodeInput) {

        Waymarker waymarker = findWaymarker(accessCodeInput);

        if (waymarker == null) {
            return "";
        }

        return waymarker.getAccessCode();
    }
}
