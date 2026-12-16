package com.example.trailtales.controllers;


import com.example.trailtales.models.Location;
import com.example.trailtales.repositories.BrowseTrailRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import com.example.trailtales.services.LocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/locations")
public class AdminLocationController {

private final LocationService locationService;
private final BrowseTrailRepository browseTrailRepository;


    //i used chatgpt to help adapt the authentication and permission checks
    //in the same way i did with waymarkers, followed the same approach
    @GetMapping
    public String listLocations(Model model, Authentication account) {

        model.addAttribute("isSuperuser", hasRole(account, "ROLE_SUPERUSER"));

        if (hasRole(account, "ROLE_SUPERUSER")) {
            model.addAttribute("locations", locationService.findAll());
        } else {
            Integer locationId = requireAssignedLocation(account).intValue();

            Location location = locationService.getLocationById(locationId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Location not found."
                    ));

            model.addAttribute("locations", List.of(location));
        }

        return "admin/locations";
    }


    @GetMapping("/{id}")
    public String viewLocationDetails(
            @PathVariable Integer id,
            Model model,
            RedirectAttributes redirectAttributes,
            Authentication account) {

        Optional<Location> location = locationService.getLocationById(id);

        if (location.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "location not found with id: " + id
            );
            requireLocationAccess(id, account);
            return "redirect:/admin/locations";
        }

        model.addAttribute("location", location.get());
        model.addAttribute("isSuperuser", hasRole(account, "ROLE_SUPERUSER"));
        return "admin/location-details";
    }

    @GetMapping("/create")
    public String showCreateLocationForm(Model model, Authentication account) {        model.addAttribute("location", new Location());
        if (!hasRole(account, "ROLE_SUPERUSER")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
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
            Authentication account,
            RedirectAttributes redirectAttributes) {

        if (!hasRole(account, "ROLE_SUPERUSER")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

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
            Authentication account,
            RedirectAttributes redirectAttributes) {

        Optional<Location> location = locationService.getLocationById(id);

        if (location.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Location not found with ID: " + id
            );

            return "redirect:/admin/locations";
        }
        requireLocationAccess(id, account);

        model.addAttribute("location", location.get());
        model.addAttribute("editMode", true);
        model.addAttribute("locationId", id);

        model.addAttribute("isSuperuser", hasRole(account, "ROLE_SUPERUSER"));
        return "admin/location-form";
    }


    @PostMapping("/{id}/edit")
    public String updateLocation(
            @PathVariable Integer id,
            @ModelAttribute("location") Location location,
            BindingResult bindingResult,
            Model model,
            Authentication account,
            RedirectAttributes redirectAttributes) {

        if (locationService.getLocationById(id).isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Location not found with ID: " + id
            );
            return "redirect:/admin/locations";
        }

        requireLocationAccess(id, account);
        model.addAttribute("isSuperuser", hasRole(account, "ROLE_SUPERUSER"));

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

            if (!hasRole(account, "ROLE_SUPERUSER")) {
                Location existing = locationService.getLocationById(id).orElseThrow();

                location.setLocation(existing.getLocation());
                location.setLatitude(existing.getLatitude());
                location.setLongitude(existing.getLongitude());
            }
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
            RedirectAttributes redirectAttributes,
            Authentication account) {

        if (!hasRole(account, "ROLE_SUPERUSER")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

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

    private boolean hasRole(Authentication account, String role) {
        return account != null && account.isAuthenticated()
                && account.getAuthorities().stream()
                .anyMatch(authority -> role.equals(authority.getAuthority()));
    }

    private Long requireAssignedLocation(Authentication account) {

        if (!hasRole(account, "ROLE_ADMIN")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        return browseTrailRepository.findAssignedLocationId(account.getName())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.FORBIDDEN,
                                "No Location assigned."
                        )
                );
    }
    private void requireLocationAccess(Integer id, Authentication account) {

        if (!hasRole(account, "ROLE_SUPERUSER")
                && !requireAssignedLocation(account).equals(id.longValue())) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Location not found."
            );
        }
    }
}
