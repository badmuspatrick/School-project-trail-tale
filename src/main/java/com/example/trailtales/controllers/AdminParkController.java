package com.example.trailtales.controllers;


import com.example.trailtales.models.Park;
import org.springframework.ui.Model;
import com.example.trailtales.services.ParkService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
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

    @GetMapping("/create")
    public String showCreateParkForm(Model model) {
        model.addAttribute("park", new Park());
        return "admin/park-form";
    }


    @PostMapping
    public String createPark(
            @ModelAttribute("park") Park park,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute(
                    "errorMessage",
                    "Please check the form values and try again."
            );
            return "admin/park-form";
        }

        try {
            parkService.createPark(park);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Park created successfully."
            );

            return "redirect:/admin/parks";

        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", exception.getMessage());

            return "admin/park-form";
        }
    }


    @GetMapping("/{id}/edit")
    public String showEditParkForm(
            @PathVariable Integer id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<Park> park = parkService.getParkById(id);

        if (park.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Park not found with ID: " + id
            );

            return "redirect:/admin/parks";
        }

        model.addAttribute("park", park.get());
        model.addAttribute("editMode", true);
        model.addAttribute("parkId", id);

        return "admin/park-form";
    }


    @PostMapping("/{id}/edit")
    public String updatePark(
            @PathVariable Integer id,
            @ModelAttribute("park") Park park,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (parkService.getParkById(id).isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Park not found with ID: " + id
            );
            return "redirect:/admin/parks";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("editMode", true);
            model.addAttribute("parkId", id);
            model.addAttribute(
                    "errorMessage",
                    "Please check the form values and try again."
            );
            return "admin/park-form";
        }

        try {
            parkService.updatePark(id, park);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Park updated successfully."
            );

            return "redirect:/admin/parks";

        } catch (IllegalArgumentException exception) {
            model.addAttribute("editMode", true);
            model.addAttribute("parkId", id);
            model.addAttribute("errorMessage", exception.getMessage());

            return "admin/park-form";
        }
    }


    @PostMapping("/{id}/delete")
    public String deletePark(
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {

        try {
            parkService.deletePark(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Park deleted successfully."
            );

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/admin/parks";
    }

}
