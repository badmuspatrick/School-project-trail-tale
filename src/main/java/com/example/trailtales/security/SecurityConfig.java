package com.example.trailtales.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Whitelisted pages (ANYBODY including Guest)
    private static final String[] ENDPOINTS_WHITELIST = {
            "/login",
            "/waymarker/**",
            "/index",
            "/",
            "/discover",
            "/leaderboard"
    };

    private static final String[] ENDPOINTS_MEMBER = {
            "/account/**",
            "/myTrails"
    };

    // Admin only pages
    private static final String[] ENDPOINTS_ADMIN = {
            "/admin"
    };


    // Disables the default Spring Security form and enforces the ENDPOINTS_WHITELIST
    // Taken and modified from 7 Security-1 Tutorial.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(request -> request
                .requestMatchers(ENDPOINTS_WHITELIST).permitAll()
                .requestMatchers(ENDPOINTS_MEMBER).hasRole("USER")
                .requestMatchers(ENDPOINTS_ADMIN).hasRole("ADMIN")
                .anyRequest().authenticated())
                .formLogin(form -> form.loginPage("/login")
                        .defaultSuccessUrl("/index", true))
                .httpBasic(basic -> basic.disable()).build();
    }

    // Create dummy profiles for now.
    // Taken from 7 Security-1 Tutorial.
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails user =
                User.withDefaultPasswordEncoder()
                        .username("user")
                        .password("password")
                        .roles("USER")
                        .accountLocked(false)
                        .build();
        UserDetails admin =
                User.withDefaultPasswordEncoder()
                        .username("admin")
                        .password("password")
                        .roles("ADMIN")
                        .build();
        return new InMemoryUserDetailsManager(user, admin);
    }
}

