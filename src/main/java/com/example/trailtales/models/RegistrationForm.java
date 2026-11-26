package com.example.trailtales.models;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class RegistrationForm {
    private LocalDate dateOfBirth;
    private String username;
    private String password;
    private String confirmPassword;
}

