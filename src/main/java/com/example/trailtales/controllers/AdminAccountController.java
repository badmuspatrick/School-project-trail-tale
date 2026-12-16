package com.example.trailtales.controllers;

import com.example.trailtales.models.AdminRegistrationForm;
import com.example.trailtales.services.AdminAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

// Responsible for displaying the location admins and handling superuser submissions to create admin accounts
@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/accounts")
public class AdminAccountController {

    private final AdminAccountService adminAccountService;

    // Shows the existing admins and a blank registration form
    @GetMapping
    public String showAccounts(Model model) {
        model.addAttribute("adminRegistrationForm", new AdminRegistrationForm());
        return renderAccounts(model);
    }

    // Creates a location admin or redisplays the form with errors
    @PostMapping
    public String createAccount(
            @ModelAttribute("adminRegistrationForm") AdminRegistrationForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        List<String> errors;
        if (bindingResult.hasErrors()) {
            errors = List.of("Select an existing location.");
        } else {
            errors = adminAccountService.createLocationAdmin(form);
        }

        if (!errors.isEmpty()) {
            form.setPassword(null);
            form.setConfirmPassword(null);
            model.addAttribute("registrationErrors", errors);
            return renderAccounts(model);
        }

        // https://stackoverflow.com/questions/14470111/spring-redirectattributes-addattribute-vs-addflashattribute
        // Used to clarify the difference between addFlashAttribute and addAttribute
        /* While addAttribute can take a string, it would put that in the redirect URL as a query param. Using
        addFlashAttribute makes the confirmation appear once after a redirect but keeps the URL as /admin/accounts*/
        redirectAttributes.addFlashAttribute("adminCreatedMessage", "Admin account created.");
        return "redirect:/admin/accounts";
    }

    // Loads the location options and the admin list
    private String renderAccounts(Model model)  {
        model.addAttribute("locations", adminAccountService.findRegistrationLocations());
        model.addAttribute("locationAdmins", adminAccountService.findLocationAdmins());
        return "admin/accounts";
    }
}
