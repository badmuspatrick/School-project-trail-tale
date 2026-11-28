package com.example.trailtales.services;

import com.example.trailtales.models.RegistrationForm;
import com.example.trailtales.repositories.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

// CHATGPT: No direct code implementation, but used as a resource for MOCKITO:
// PROMPT1: Is there an extension that allows me to simulate database responses
// ...without connecting to the database
// PROMPT2: How can I make a method return true for a specific input without checking DB?
@ExtendWith(MockitoExtension.class)
public class SignUpTest {
    @Mock
    private AccountRepository accountRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private SignUpService signUpService;

    // InteliJ autofill used for all tests here, with minor modifications.
    @Test
    void testPasswordsDoNotMatch() {
        RegistrationForm form = new RegistrationForm();
        form.setUsername("test");
        form.setPassword("test12345");
        form.setConfirmPassword("password456");
        form.setDateOfBirth(LocalDate.of(2005, 6, 15));
        List<String> errors = signUpService.validateRegistration(form);
        assertTrue(errors.contains("Passwords do not match."));
    }

    @Test
    void testPasswordTooShort() {
        RegistrationForm form = new RegistrationForm();
        form.setUsername("test");
        form.setPassword("test12"); // It must be 8 characters minimum
        form.setConfirmPassword("test12");
        form.setDateOfBirth(LocalDate.of(2005, 6, 15));
        List<String> errors = signUpService.validateRegistration(form);
        assertTrue(errors.contains("Password is too simple, use more than 8 characters."));
    }

    @Test
    void testUsernameTooShort() {
        RegistrationForm form = new RegistrationForm();
        form.setUsername("ab");
        form.setPassword("test12345");
        form.setConfirmPassword("test12345");
        form.setDateOfBirth(LocalDate.of(2005, 6, 15));
        List<String> errors = signUpService.validateRegistration(form);
        assertTrue(errors.contains("Username must be between 3 and 40 characters."));
    }

    @Test
    void testUsernameTooLong() {
        RegistrationForm form = new RegistrationForm();
        form.setUsername("Daaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaniel");
        form.setPassword("test12345");
        form.setConfirmPassword("test12345");
        form.setDateOfBirth(LocalDate.of(2005, 6, 15));
        List<String> errors = signUpService.validateRegistration(form);
        assertTrue(errors.contains("Username must be between 3 and 40 characters."));
    }

    @Test
    void testUsernameAlreadyExists() {
        RegistrationForm form = new RegistrationForm();
        form.setUsername("user");
        form.setPassword("test12345");
        form.setConfirmPassword("test12345");
        form.setDateOfBirth(LocalDate.of(2005, 6, 15));

        when(accountRepository.usernameExists("user")).thenReturn(true);

        List<String> errors = signUpService.validateRegistration(form);
        assertTrue(errors.contains("Username is already taken, try a different variation."));
    }

    @Test
    void testPasswordIsNull() {
        RegistrationForm form = new RegistrationForm();
        form.setUsername("test");
        form.setPassword(null);
        form.setConfirmPassword(null);
        form.setDateOfBirth(LocalDate.of(2005, 6, 15));
        List<String> errors = signUpService.validateRegistration(form);
        assertTrue(errors.contains("Password is required."));
    }

    @Test
    void testUserIsNull() {
        RegistrationForm form = new RegistrationForm();
        form.setUsername(null);
        form.setPassword("test12345");
        form.setConfirmPassword("test12345");
        form.setDateOfBirth(LocalDate.of(2005, 6, 15));
        List<String> errors = signUpService.validateRegistration(form);
        assertTrue(errors.contains("Username is required."));
    }

    @Test
    void testAdult() {
        RegistrationForm form = new RegistrationForm();
        form.setUsername("test");
        form.setPassword("test12345");
        form.setConfirmPassword("test12345");
        form.setDateOfBirth(LocalDate.of(2005, 6, 15));
        assertEquals("ADULT", signUpService.adultOrChild(form.getDateOfBirth()));
    }

    @Test
    void testChild() {
        RegistrationForm form = new RegistrationForm();
        form.setUsername("test");
        form.setPassword("test12345");
        form.setConfirmPassword("test12345");
        form.setDateOfBirth(LocalDate.of(2014, 2, 22));
        assertEquals("CHILD", signUpService.adultOrChild(form.getDateOfBirth()));
    }
}
