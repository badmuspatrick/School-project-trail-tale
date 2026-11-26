package com.example.trailtales.controllers;

import com.example.trailtales.models.RegistrationForm;
import com.example.trailtales.services.SignUpService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class AccountController {

    private final PasswordEncoder passwordEncoder;
    private final SignUpService signUpService;

    // This route acts for login AND signup
    @GetMapping("/login")
    public String login(Authentication authentication) {

        // Stop an authenticated user accessing /login without signing out.
        // Just redirect back to /index
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/index";
        }

        return "login";
    }

    @GetMapping("/admin")
    public String admin() {
        return "admin";
    }

    // Modified from 6. Implement User Registration Feature:
    // https://www.codejava.net/frameworks/spring-boot/user-registration-and-login-tutorial
    @PostMapping("/signup")
    public String processSignUp(RegistrationForm registrationForm, Model model) {

        System.out.println("Registration request recieved");

        List<String> errors = signUpService.validateRegistration(registrationForm);

        if (!errors.isEmpty()) {
            model.addAttribute("registrationErrors", errors);
            model.addAttribute("showRegisterForm", true);

            return "login";
        }

        String encodedPassword = passwordEncoder.encode(registrationForm.getPassword());

        return "redirect:/login";
    }
}

