package com.example.trailtales.controllers;

import com.example.trailtales.security.TrailTalesUserDetails;
import com.example.trailtales.services.FirstSignInPasswordService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

// Shows the first sign in password form and handles submission
@Controller
@RequiredArgsConstructor
@RequestMapping("/change-password")
public class FirstSignInPasswordController {

    private final FirstSignInPasswordService passwordService;

    // Show the form to a signed in user who must change their password
    @GetMapping
    public String showForm(@AuthenticationPrincipal TrailTalesUserDetails user) {
        if (user == null || !user.mustChangePassword()) {
            return "redirect:/index";
        }

        return "change-password";
    }

    // Save the replacement password and prompt the user to sign in again
    @PostMapping
    public String changePassword(
            @AuthenticationPrincipal TrailTalesUserDetails user,
            @RequestParam(name = "password", defaultValue = "") String password,
            @RequestParam(name = "confirmPassword", defaultValue = "") String confirmPassword,
            HttpServletRequest request, Model model)
            throws ServletException {
        if (user == null || !user.mustChangePassword()) {
            return "redirect:/index";
        }

        // Take the account Id from a signed in user so they can only change their password
        List<String> errors = passwordService.changePassword(user.getProfile().id(), password, confirmPassword);

        if (!errors.isEmpty()) {
            model.addAttribute("passwordErrors", errors);
            return "change-password";
        }

        request.logout();
        return "redirect:/login?passwordChanged";
    }
}
