
package com.example.trailtales.controllers;

import com.example.trailtales.models.Waymarker;
import com.example.trailtales.models.WaymarkerForm;
import com.example.trailtales.repositories.LocationRepository;
import com.example.trailtales.repositories.WaymarkerRepository;
import com.example.trailtales.services.AdminWaymarkerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/waymarkers")
public class AdminWaymarkerController {

    private final WaymarkerRepository waymarkerRepository;
    private final LocationRepository locationRepository;
    private final AdminWaymarkerService adminWaymarkerService;

    @GetMapping
    public String listWaymarkers(Model model) {
        model.addAttribute("waymarkers", waymarkerRepository.findAll());
        return "admin/waymarkers";
    }

    @GetMapping("/create")
    public String showCreateWaymarkerForm(Model model) {
        model.addAttribute("waymarker", new WaymarkerForm());
        model.addAttribute("locations", locationRepository.findAll());
        return "admin/waymarker-form";
    }


    @PostMapping("/create")
    public String createWaymarker(
            @Valid @ModelAttribute("waymarker") WaymarkerForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (waymarkerRepository.findWaymarkerByAccessCode(form.getAccessCode()).isPresent()) {
            bindingResult.rejectValue(
                    "accessCode",
                    "duplicate",
                    "this access code is a duplicate, cant use it"
            );

            model.addAttribute("locations", locationRepository.findAll());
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
    public String showEditWaymarkerForm(@PathVariable Integer id, Model model) {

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
        model.addAttribute("locations", locationRepository.findAll());

        return "admin/waymarker-form";
    }


    @PostMapping("/{id}/edit")
    public String updateWaymarker(
            @PathVariable Integer id,
            @Valid @ModelAttribute("waymarker") WaymarkerForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("waymarkerId", id);
            model.addAttribute("locations", locationRepository.findAll());
            return "admin/waymarker-form";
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
                    "This Access Code is already in use."
            );

            model.addAttribute("waymarkerId", id);
            model.addAttribute("locations", locationRepository.findAll());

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
                "waymarker updated! "
        );

        return "redirect:/admin/waymarkers";
    }

    @PostMapping("/{id}/delete")
    public String deleteWaymarker(
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {

        boolean deleted = adminWaymarkerService.deleteWaymarker(id);

        if (deleted) {
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "waymarker deleted!"
            );
        } else {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "cant delete this waymarker, because it is used somehwere else"
            );
        }

        return "redirect:/admin/waymarkers";
    }
}
