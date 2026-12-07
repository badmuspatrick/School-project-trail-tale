
package com.example.trailtales.controllers;

import com.example.trailtales.repositories.WaymarkerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/waymarkers")
public class AdminWaymarkerController {

    private final WaymarkerRepository waymarkerRepository;

    @GetMapping
    public String listWaymarkers(Model model) {
        model.addAttribute("waymarkers", waymarkerRepository.findAll());
        return "admin/waymarkers";
    }
}
