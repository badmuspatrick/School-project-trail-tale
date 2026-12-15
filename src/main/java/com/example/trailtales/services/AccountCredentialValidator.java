package com.example.trailtales.services;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

// Shares username and password validation between public signup and admin registration
public class AccountCredentialValidator {

    static final String USERNAME_TAKEN = "Username is already taken, try a different variation.";

    // Returns errors using the username lookup
    static List<String> validate(
            String username,
            String password,
            String confirmPassword,
            Predicate<String> usernameExists
    ) {
        List<String> errors = new ArrayList<>();

        errors.addAll(validateUsername(username, usernameExists));
        errors.addAll(validatePassword(password, confirmPassword));

        return errors;
    }

    // Migrate username validation (previously in validate()) to dedicated method
    static List<String> validateUsername(String username, Predicate<String> usernameExists) {
        List<String> errors = new ArrayList<>();

        // Check username and password format before querying
        if (username == null || username.isBlank()) {
            errors.add("Username is required.");
        } else if (username.length() < 3 || username.length() > 40) {
            errors.add("Username must be between 3 and 40 characters.");
        } else if (usernameExists.test(username)) {
            errors.add(USERNAME_TAKEN);
        }

        return errors;
    }

    // Migrate password validation (previously in validate()) to a dedicated method
    static List<String> validatePassword(String password, String confirmPassword) {
        List<String> errors = new ArrayList<>();

        if (password == null || password.isBlank()) {
            errors.add("Password is required.");
        } else if (password.length() < 8) {
            errors.add("Password is too simple, use more than 8 characters.");
        }

        if (password == null || !password.equals(confirmPassword)) {
            errors.add("Passwords do not match.");
        }

        return errors;
    }

    // CHATGPT RESOURCES USED.
    /* PROMPT: I implemented admin account creation using BCryptPasswordEncoder. The service checks that the
     * password is present, meets minimum length, and matches the confirmation. But how would you validate
     * a maximum length? I don't really know what a maximum length for a password should be or if that's even an issue?
     *
     * I was informed that BCrypt accepts up to 72 bytes of password input and to check the UTF-8 byte count before
     * hashing so oversized passwords dont cause a validation error.
     *
     * This was originally in AdminAccountService, but then I moved this check into the AccountCredentialValidator class
     * and called it in AdminAccountService.
     *
     * Further resources used to confirm:
     * https://docs.oracle.com/javase/tutorial/i18n/text/string.html
     * https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html#input-limits-of-bcrypt*/
    static boolean exceedsBcryptLimit(String password) {
        return password != null && password.getBytes(StandardCharsets.UTF_8).length > 72;
    }
}
