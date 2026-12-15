package com.example.trailtales.services;

import com.example.trailtales.repositories.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

// Validate and save a replacement password required on first sign in
@Service
@RequiredArgsConstructor
public class FirstSignInPasswordService {

    // Used when the account no longer requires a first sign in password change.
    private static final String CHANGE_UNAVAILABLE =
            "This password change is no longer available. Sign out and sign in again.";

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    public List<String> changePassword(
            long userId, String password, String confirmPassword) {
        List<String> errors =
                AccountCredentialValidator.validatePassword(password, confirmPassword);

        // See related documentation in AccountCredentialValidator
        if (AccountCredentialValidator.exceedsBcryptLimit(password)) {
            errors.add("The new password must be at most 72 UTF-8 bytes.");
        }

        if (!errors.isEmpty()) {
            return List.copyOf(errors);
        }

        var tempHash = accountRepository.findTemporaryPasswordHash(userId);
        if(tempHash.isEmpty()) {
            return List.of(CHANGE_UNAVAILABLE);
        }

        if (passwordEncoder.matches(password, tempHash.get())) {
            return List.of("Choose a password different from your temporary password.");
        }

        boolean changed = accountRepository.replaceTemporaryPassword(
                userId, passwordEncoder.encode(password)
        );
        return changed ? List.of() : List.of(CHANGE_UNAVAILABLE);
    }
}
