package com.example.trailtales.controllers;


import com.example.trailtales.models.Location;
import org.springframework.ui.Model;
import com.example.trailtales.services.LocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/locations")
public class AdminLocationController {

private final LocationService locationService;

@GetMapping
    public String listLocations(Model model){
    model.addAttribute("locations", locationService.findAll());
    return "admin/locations";
}


    @GetMapping("/{id}")
    public String viewLocationDetails(
            @PathVariable Integer id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<Location> location = locationService.getLocationById(id);

        if (location.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "location not found with id: " + id
            );

            return "redirect:/admin/locations";
        }

        model.addAttribute("location", location.get());

        return "admin/location-details";
    }

    @GetMapping("/create")
    public String showCreateLocationForm(Model model) {
        model.addAttribute("location", new Location());
        return "admin/location-form";
    }

    /*chatgpt helped me handle the errors throughout,
     because of the manual validation i used in the LocationService
     */
    @PostMapping
    public String createLocation(
            @ModelAttribute("location") Location location,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute(
                    "errorMessage",
                    "Please check the form values and try again."
            );
            return "admin/location-form";
        }

        try {
            locationService.createLocation(location);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Location created successfully."
            );

            return "redirect:/admin/locations";

        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", exception.getMessage());

            return "admin/location-form";
        }
    }


    @GetMapping("/{id}/edit")
    public String showEditLocationForm(
            @PathVariable Integer id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<Location> location = locationService.getLocationById(id);

        if (location.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Location not found with ID: " + id
            );

            return "redirect:/admin/locations";
        }

        model.addAttribute("location", location.get());
        model.addAttribute("editMode", true);
        model.addAttribute("locationId", id);

        return "admin/location-form";
    }


    @PostMapping("/{id}/edit")
    public String updateLocation(
            @PathVariable Integer id,
            @ModelAttribute("location") Location location,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (locationService.getLocationById(id).isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Location not found with ID: " + id
            );
            return "redirect:/admin/locations";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("editMode", true);
            model.addAttribute("locationId", id);
            model.addAttribute(
                    "errorMessage",
                    "Please check the form values and try again."
            );
            return "admin/location-form";
        }

        try {
            locationService.updateLocation(id, location);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Location updated successfully."
            );

            return "redirect:/admin/locations";

        } catch (IllegalArgumentException exception) {
            model.addAttribute("editMode", true);
            model.addAttribute("locationId", id);
            model.addAttribute("errorMessage", exception.getMessage());

            return "admin/location-form";
        }
    }


    @PostMapping("/{id}/delete")
    public String deleteLocation(
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {

        try {
            locationService.deleteLocation(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Location deleted successfully."
            );

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/admin/locations";
    }

}
