package com.example.trailtales.controllers;

import com.example.trailtales.models.WaymarkerIssueType;
import com.example.trailtales.security.TrailTalesUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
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

    @GetMapping("/account")
    public String account(
            @AuthenticationPrincipal TrailTalesUserDetails currentUser,
            Model model
    ) {
        model.addAttribute("userProfile", currentUser.getProfile());
        model.addAttribute("issueTypes", WaymarkerIssueType.values());
        return "account";
    }
}

