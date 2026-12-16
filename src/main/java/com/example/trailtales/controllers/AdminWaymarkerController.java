
package com.example.trailtales.controllers;

import com.example.trailtales.models.Waymarker;
import com.example.trailtales.models.WaymarkerForm;
import com.example.trailtales.repositories.BrowseTrailRepository;
import com.example.trailtales.repositories.LocationRepository;
import com.example.trailtales.repositories.WaymarkerRepository;
import com.example.trailtales.services.AdminWaymarkerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/waymarkers")
public class AdminWaymarkerController {

    private final WaymarkerRepository waymarkerRepository;
    private final LocationRepository locationRepository;
    private final AdminWaymarkerService adminWaymarkerService;
    private final BrowseTrailRepository browseTrailRepository;

    //i used chatgpt to help adapt the authentication and permission checks

    @GetMapping
    public String listWaymarkers(Authentication account, Model model) {

        if (hasRole(account, "ROLE_SUPERUSER")) {
            model.addAttribute("waymarkers", waymarkerRepository.findAll());
        } else {
            Long locationId = requireAssignedLocation(account);
            model.addAttribute("waymarkers", waymarkerRepository.findByLocationId(locationId));
        }

        return "admin/waymarkers";
    }

    @GetMapping("/create")
    public String showCreateWaymarkerForm(Authentication account, Model model) {
        model.addAttribute("waymarker", new WaymarkerForm());
        addAllowedLocations(account, model);
        return "admin/waymarker-form";
    }


    @PostMapping("/create")
    public String createWaymarker(
            Authentication account,
            @Valid @ModelAttribute("waymarker") WaymarkerForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            addAllowedLocations(account, model);
            return "admin/waymarker-form";
        }

        if (!hasRole(account, "ROLE_SUPERUSER")
                && form.getLocationId().longValue() != requireAssignedLocation(account)) {

            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        if (waymarkerRepository.findWaymarkerByAccessCode(form.getAccessCode()).isPresent()) {
            bindingResult.rejectValue(
                    "accessCode",
                    "duplicate",
                    "This access code is already in use."
            );

            addAllowedLocations(account, model);
            return "admin/waymarker-form";
        }

        Waymarker waymarker = new Waymarker();
        waymarker.setName(form.getName());
        waymarker.setDescription(form.getDescription());
        waymarker.setAdultDescription(form.getAdultDescription());
        waymarker.setAccessCode(form.getAccessCode());
        waymarker.setLatitude(form.getLatitude());
        waymarker.setLongitude(form.getLongitude());
        waymarker.setImagePath(form.getImagePath());

        adminWaymarkerService.createWaymarker(waymarker, form.getLocationId());

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Waymarker created successfully."
        );

        return "redirect:/admin/waymarkers";
    }

    @GetMapping("/{id}/edit")
    public String showEditWaymarkerForm(
            @PathVariable Integer id,
            Authentication account,
            Model model) {

        requireWaymarkerAccess(id, account);

        Waymarker waymarker = waymarkerRepository.findById(id);

        WaymarkerForm form = new WaymarkerForm();
        form.setName(waymarker.getName());
        form.setDescription(waymarker.getDescription());
        form.setAdultDescription(waymarker.getAdultDescription());
        form.setAccessCode(waymarker.getAccessCode());
        form.setLatitude(waymarker.getLatitude());
        form.setLongitude(waymarker.getLongitude());
        form.setImagePath(waymarker.getImagePath());
        form.setLocationId(waymarkerRepository.findLocationId(id));

        model.addAttribute("waymarker", form);
        model.addAttribute("waymarkerId", id);

        addAllowedLocations(account, model);

        return "admin/waymarker-form";
    }


    @PostMapping("/{id}/edit")
    public String updateWaymarker(
            @PathVariable Integer id,
            Authentication account,
            @Valid @ModelAttribute("waymarker") WaymarkerForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        requireWaymarkerAccess(id, account);

        if (bindingResult.hasErrors()) {
            model.addAttribute("waymarkerId", id);
            addAllowedLocations(account, model);
            return "admin/waymarker-form";
        }

        if (!hasRole(account, "ROLE_SUPERUSER")
                && form.getLocationId().longValue() != requireAssignedLocation(account)) {

            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        //chatgpt helped making sure that editing prevents a waymarker to use
        // access code belonging to another waymarker
        Waymarker existing = waymarkerRepository
                .findWaymarkerByAccessCode(form.getAccessCode())
                .orElse(null);

        if (existing != null && !id.equals(existing.getId())) {
            bindingResult.rejectValue(
                    "accessCode",
                    "duplicate",
                    "This access code is already in use."
            );

            model.addAttribute("waymarkerId", id);
            addAllowedLocations(account, model);

            return "admin/waymarker-form";
        }

        Waymarker waymarker = new Waymarker();
        waymarker.setName(form.getName());
        waymarker.setDescription(form.getDescription());
        waymarker.setAdultDescription(form.getAdultDescription());
        waymarker.setAccessCode(form.getAccessCode());
        waymarker.setLatitude(form.getLatitude());
        waymarker.setLongitude(form.getLongitude());
        waymarker.setImagePath(form.getImagePath());

        adminWaymarkerService.updateWaymarker(id, waymarker, form.getLocationId());

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Waymarker updated successfully."
        );

        return "redirect:/admin/waymarkers";
    }

    @PostMapping("/{id}/delete")
    public String deleteWaymarker(
            @PathVariable Integer id,
            Authentication account,
            RedirectAttributes redirectAttributes) {

        requireWaymarkerAccess(id, account);
        boolean deleted = adminWaymarkerService.deleteWaymarker(id);

        if (deleted) {
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Waymarker deleted successfully."
            );
        } else {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Cannot delete this Waymarker because it is referenced by other records."
            );
        }

        return "redirect:/admin/waymarkers";
    }

    /*following the approach in AdminTrailsController
    * i used chatgpt to help adapt the authentication and permission checks
    *it helped me implement the hasRole(), requireAssignedLocation(),
     * requireWaymarkerAccess() and addAllowedLocations() helper methods
     * to make sure regular admins are restricted to their assigned Location while allowing
     * superusers to manage all locations
    *
    *     */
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
                                "No location assigned."
                        )
                );
    }

    private void requireWaymarkerAccess(Integer id, Authentication account) {
        if (!waymarkerRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Waymarker not found."
            );
        }
        if (!hasRole(account, "ROLE_SUPERUSER")
                && waymarkerRepository.findLocationId(id).longValue()
                != requireAssignedLocation(account)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Waymarker not found."
            );
        }
    }

    private void addAllowedLocations(Authentication account, Model model) {

        if (hasRole(account, "ROLE_SUPERUSER")) {
            model.addAttribute("locations", locationRepository.findAll());
        } else {
            Integer locationId = requireAssignedLocation(account).intValue();

            model.addAttribute(
                    "locations",
                    List.of(locationRepository.findById(locationId).orElseThrow())
            );
        }
    }
}
