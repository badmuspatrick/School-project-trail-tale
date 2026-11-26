package com.example.trailtales.services;

import com.example.trailtales.models.RegistrationForm;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SignUpService {
    public List<String> validateRegistration(RegistrationForm registrationForm) {
        List<String> errors = new ArrayList<>();

        String username = registrationForm.getUsername();
        String password = registrationForm.getPassword();
        String confirmPassword = registrationForm.getConfirmPassword();

        // Validate username
        if (username == null || username.isBlank()) {
            errors.add("Username is required.");
        } else if (username.length() < 3 || username.length() > 40) {
            errors.add("Username must be between 3 and 40 characters.");
        }

        // Validate password
        if (password == null || password.isBlank()) {
            errors.add("Password is required");
        } else if (password.length() < 8) {
            errors.add("Password is too simple, use more than 8 characters.");
        }

        // Validate the confirmation password input
        if (password == null || !password.equals(confirmPassword)) {
            errors.add("Passwords do not match.");
        }

        return errors;
    }
}
