package com.example.trailtales.controllers;

import com.example.trailtales.models.RegistrationForm;
import com.example.trailtales.models.TrailCollection;
import com.example.trailtales.models.Waymarker;
import com.example.trailtales.repositories.WaymarkerCollectionRepository;
import com.example.trailtales.services.PointsService;
import com.example.trailtales.services.SignUpService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.example.trailtales.models.WaymarkerIssueType;
import com.example.trailtales.security.TrailTalesUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.ServletException;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class AccountController {

    private final PasswordEncoder passwordEncoder;
    private final SignUpService signUpService;
    private final WaymarkerCollectionRepository waymarkerCollectionRepository;
    private final PointsService pointsService;

    // This route authenticates users for login.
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
    public String processSignUp(RegistrationForm registrationForm, Model model,
                                HttpServletRequest httpServletRequest) {

        System.out.println("Registration request received");

        List<String> errors = signUpService.validateRegistration(registrationForm);

        if (!errors.isEmpty()) {
            model.addAttribute("registrationErrors", errors);
            model.addAttribute("showRegisterForm", true);

            return "login";
        }

        // Create the account calling createAccount from SignUpService
        signUpService.createAccount(registrationForm, passwordEncoder);

        // RESOURCE USED:
        // https://docs.spring.io/spring-security/reference/servlet/integrations/servlet-api.html#servletapi-login
        // Partially modified implementation
        // This authenticates the user immediately after sign-up, so you dont have to log in after
        // ...creating an account successfully
        try{
            httpServletRequest.login(
                    registrationForm.getUsername(),
                    registrationForm.getPassword()
            );
        } catch (ServletException e) {
            return "redirect:/login?signupSuccess";
        }

        return "redirect:/index?signupSuccess";
    }

    @GetMapping("/account")
    public String account(
            @AuthenticationPrincipal TrailTalesUserDetails currentUser,
            Model model
    ) {
        // Gathers all the collection data linked to the user for use in showing the user's collections
        List<TrailCollection> trailCollections =
                waymarkerCollectionRepository.findCollectedTrails(currentUser.getProfile().id());

        // Builds the full list of collected waymarkers from each trail, belonging to the current user
        for (TrailCollection trailCollection : trailCollections) {
            List<Waymarker> waymarkerList = waymarkerCollectionRepository.findUserWaymarkerCollectedFromTrail(currentUser.getProfile().id(), trailCollection.getId());

            trailCollection.setCollectedWaymarkers(waymarkerList);
        }

        model.addAttribute("userProfile", currentUser.getProfile());
        model.addAttribute("issueTypes", WaymarkerIssueType.values());
        model.addAttribute("trailCollections", trailCollections);
        model.addAttribute("totalPoints", pointsService.totalPoints(currentUser.getProfile().id()));
        return "account";
    }
}

