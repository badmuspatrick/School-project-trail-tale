package com.example.trailtales.controllers;


import org.springframework.ui.Model;
import com.example.trailtales.services.ParkService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/parks")
public class AdminParkController {

private final ParkService parkService;

@GetMapping
    public String listParks(Model model){
    model.addAttribute("parks", parkService.findAll());
    return "admin/parks";
}
}
