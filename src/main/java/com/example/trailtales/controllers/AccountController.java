package com.example.trailtales.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccountController {
    // Stop an authenticated user accessing /login without signing out.
    @GetMapping("/login")
    public String login(Authentication authentication) {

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
}

