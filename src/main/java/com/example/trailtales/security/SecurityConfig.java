package com.example.trailtales.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Whitelisted pages (ANYBODY including Guest)
    private static final String[] ENDPOINTS_WHITELIST = {
            "/login",
            "/waymarker/**",
            "/index",
            "/signup",
            "/",
            "/discover",
            "/leaderboard",
            "/styles/**",
            "/scripts/**",
            "/browsetrails/**",
            "/api/trails/**",
            "/trail-details/**",
            "/trail-map/**",
            "/waymarkers/**",
            "/assets/**",
            "/api/waymarkers",
            "/myTrails"
    };

    private static final String[] ENDPOINTS_MEMBER = {
            "/account/**",
            "/api/me/trail-session",
            "/api/me/trail-session/**"
    };

    // Admin only pages
    private static final String[] ENDPOINTS_ADMIN = {
            "/admin",
            "/admin/**"
    };


    // Disables the default Spring Security form and enforces the ENDPOINTS_WHITELIST
    // Taken and modified from 7 Security-1 Tutorial.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, DatabaseUserDetailsService userDetailsService) throws Exception {
        return http
                .userDetailsService(userDetailsService)
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(request -> request
                .requestMatchers(ENDPOINTS_WHITELIST).permitAll()
                .requestMatchers(ENDPOINTS_MEMBER).hasRole("USER")
                        .requestMatchers(ENDPOINTS_ADMIN).hasAnyRole("ADMIN", "SUPERUSER")                .anyRequest().authenticated())
                .formLogin(form -> form.loginPage("/login")
                    .defaultSuccessUrl("/index?loginSuccess", true)
                    .failureUrl("/login?error"))
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/index?logout")
                        .permitAll())
                .httpBasic(basic -> basic.disable()).build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

