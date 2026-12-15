package com.example.trailtales.services;

import com.example.trailtales.models.AdminRegistrationForm;
import com.example.trailtales.repositories.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Responsible for validating admin registration and saving the account, location, and role together
@Service
@RequiredArgsConstructor
public class AdminAccountService {

    private static final String LOCATION_REQUIRED = "Select an existing location.";

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    // Creates the location admin
    @Transactional
    public List<String> createLocationAdmin(AdminRegistrationForm form) {
        String username = form.getUsername();
        String password = form.getPassword();
        Long locationId = form.getLocationId();

        List<String> errors = AccountCredentialValidator.validate(
                username,
                password,
                form.getConfirmPassword(),
                accountRepository::usernameExists
        );

        if (locationId == null || locationId <= 0) {
            errors.add(LOCATION_REQUIRED);
        }

        // CHATGPT RESOURCES USED, please read in AccountCredentialValidator for full context
        if (AccountCredentialValidator.exceedsBcryptLimit(password)) {
            errors.add("The temporary password must be at most 72 UTF-8 bytes.");
        }

        if (!errors.isEmpty()) {
            return List.copyOf(errors);
        }

        String encodedPassword = passwordEncoder.encode(password);
        boolean created; // created is false when the selected location ID doesnt exist

        try {
            created = accountRepository.createAdminUser(username, encodedPassword, locationId);
        } catch (DuplicateKeyException exception) {
            // It could be possible that another request takes this username since validation
            // This is reused from TrailSessionService
            return List.of(AccountCredentialValidator.USERNAME_TAKEN);
        }

        if (!created) {
            return List.of(LOCATION_REQUIRED);
        }

        accountRepository.assignRole(username, "ADMIN");
        return List.of();
    }
}
