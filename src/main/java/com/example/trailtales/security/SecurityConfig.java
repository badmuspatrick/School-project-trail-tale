package com.example.trailtales.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Whitelisted pages
    private static final String[] ENDPOINTS_WHITELIST = {
            "/**" // Allow ANY page
    };


    // Disables the default Spring Security form and enforces the ENDPOINTS_WHITELIST
    // Taken and modified from 7 Security-1 Tutorial.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(request -> request
                .requestMatchers(ENDPOINTS_WHITELIST).permitAll()
                .anyRequest().authenticated())
                .formLogin(form -> form.disable())
                .httpBasic(form -> form.disable());
        return http.build();
    }
}

