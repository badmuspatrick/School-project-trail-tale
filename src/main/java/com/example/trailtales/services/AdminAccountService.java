package com.example.trailtales.services;

import com.example.trailtales.models.AdminRegistrationForm;
import com.example.trailtales.repositories.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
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

        // CHATGPT RESOURCES USED.
        /* PROMPT: I implemented admin account creation using BCryptPasswordEncoder. The service checks that the
        * password is present, meets minimum length, and matches the confirmation. But how would you validate
        * a maximum length? I don't really know what a maximum length for a password should be or if that's even an issue?
        *
        * I was informed that BCrypt accepts up to 72 bytes of password input and to check the UTF-8 byte count before
        * hashing so oversized passwords dont cause a validation error.
        *
        * Further resources used to confirm:
        * https://docs.oracle.com/javase/tutorial/i18n/text/string.html
        * https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html#input-limits-of-bcrypt*/
        if (password != null && password.getBytes(StandardCharsets.UTF_8).length > 72) {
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
