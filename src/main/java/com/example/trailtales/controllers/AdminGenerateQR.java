package com.example.trailtales.controllers;

import com.example.trailtales.repositories.WaymarkerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/generate-qr")
public class AdminGenerateQR {

    private final WaymarkerRepository waymarkerRepository;

    @GetMapping
    public String listWaymarkers(Model model) {
        model.addAttribute("waymarkers", waymarkerRepository.findAllWaymarkers());
        return "admin/generate-qr";
    }
}
