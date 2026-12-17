package com.example.trailtales.models;

import lombok.Getter;
import lombok.Setter;

// Hold location and credentials for the admin registration form
@Getter
@Setter
public class AdminRegistrationForm {
    private Long locationId;
    private String username;
    private String password;
    private String confirmPassword;
}
