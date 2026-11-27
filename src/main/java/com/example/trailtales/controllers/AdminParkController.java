package com.example.trailtales.controllers;


import com.example.trailtales.models.Park;
import org.springframework.ui.Model;
import com.example.trailtales.services.ParkService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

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


    @GetMapping("/{id}")
    public String viewParkDetails(
            @PathVariable Integer id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<Park> park = parkService.getParkById(id);

        if (park.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "park not found with id: " + id
            );

            return "redirect:/admin/parks";
        }

        model.addAttribute("park", park.get());

        return "admin/park-details";
    }

}
