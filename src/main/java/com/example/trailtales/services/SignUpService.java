package com.example.trailtales.services;

import com.example.trailtales.models.RegistrationForm;
import com.example.trailtales.repositories.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
public class SignUpService {

    private final AccountRepository accountRepository;

    public List<String> validateRegistration(RegistrationForm registrationForm) {

        List<String> errors = new ArrayList<>();

        LocalDate dateOfBirth = registrationForm.getDateOfBirth();

        // Using: https://stackoverflow.com/questions/14892536/to-check-if-the-date-is-after-the-specified-date
        ZoneId zone = ZoneId.of("Europe/London");
        LocalDate today = LocalDate.now(zone);
        String username = registrationForm.getUsername();
        String password = registrationForm.getPassword();
        String confirmPassword = registrationForm.getConfirmPassword();

        // Validate DOB.
        if(dateOfBirth == null) {
            errors.add("Date of birth is required.");
        } else if (dateOfBirth.isAfter(today)) {
            errors.add("Date cannot be in the future.");
        }

        // Validate username
        if (username == null || username.isBlank()) {
            errors.add("Username is required.");
        } else if (username.length() < 3 || username.length() > 40) {
            errors.add("Username must be between 3 and 40 characters.");
        } else if (accountRepository.usernameExists(username)) {
            errors.add("Username is already taken, try a different variation.");
        }

        // Validate password
        if (password == null || password.isBlank()) {
            errors.add("Password is required.");
        } else if (password.length() < 8) {
            errors.add("Password is too simple, use more than 8 characters.");
        }

        // Validate the confirmation password input
        if (password == null || !password.equals(confirmPassword)) {
            errors.add("Passwords do not match.");
        }

        return errors;
    }

    // CHATGPT method level implementation, modified.
    // Prompt: "what is the simplest way to determine if a user is 18 using a LocalDate date of birth?"
    public String adultOrChild(LocalDate dateOfBirth) {
        LocalDate today = LocalDate.now(ZoneId.of("Europe/London"));
        int age = Period.between(dateOfBirth, today).getYears();

        return age >= 18 ? "ADULT" : "CHILD";
    }

    // Account creation uses @Transactional to roll back the database if there is an error.
    @Transactional
    public void createAccount(RegistrationForm registrationForm, PasswordEncoder passwordEncoder) {

        System.out.println("Creating account for username: " + registrationForm.getUsername());
        // RegistrationForm data
        String username = registrationForm.getUsername();
        String encodedPassword = passwordEncoder.encode(registrationForm.getPassword());
        LocalDate dateOfBirth = registrationForm.getDateOfBirth();
        String groupName = adultOrChild(dateOfBirth);

        // Call accountRepository's create user and pass the registrationForm data
        // Call assignDefaultRole also, to give the default role USER
        accountRepository.createUser(username, encodedPassword, groupName);
        accountRepository.assignDefaultRole(username);
    }
}
