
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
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

}
