package com.example.trailtales.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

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
            "/admin/waymarker-scans",
            "/admin/waymarker-scans/**",
            "/admin/generate-qr",
            "/admin/generate-qr/**",
            "/admin/trails",
            "/admin/trails/**",
            "/admin/waymarkers",
            "/admin/waymarkers/**",
            "/admin/locations",
            "/admin/locations/**",
            "/admin/waymarker-reports",
            "/admin/resolve-issues/**",
    };

    private static final String[] ENDPOINTS_SUPERUSER = {
            "/admin/accounts", "/admin/accounts/**", "/admin/**", "/account/**"
    };


    // Disables the default Spring Security form and enforces the ENDPOINTS_WHITELIST
    // Taken and modified from 7 Security-1 Tutorial.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, DatabaseUserDetailsService userDetailsService) throws Exception {
        // Use the same password change URL for the redirect
        String changePasswordPath = RequiredPasswordChangeFilter.CHANGE_PASSWORD_PATH;

        //Check incoming requests have the http method and url path specified
        var paths = PathPatternRequestMatcher.withDefaults();
        // Change password
        var changePasswordPost = paths.matcher(HttpMethod.POST, changePasswordPath);
        // Admin account creation
        var createAdminPost = paths.matcher(HttpMethod.POST, "/admin/accounts");

        return http
                .userDetailsService(userDetailsService)
                // We will require a CSRF token when submitting password changes or the admin creation form
                .csrf(csrf -> csrf.requireCsrfProtectionMatcher(request ->
                        changePasswordPost.matches(request) || createAdminPost.matches(request)))
                // Check a signed in user's password flag before authorising request
                .addFilterBefore(new RequiredPasswordChangeFilter(), AuthorizationFilter.class)
                .authorizeHttpRequests(request -> request
                        // A user has to sign in before changing the temp password
                        .requestMatchers(changePasswordPath).authenticated()
                        .requestMatchers(ENDPOINTS_WHITELIST).permitAll()
                        .requestMatchers(ENDPOINTS_MEMBER).hasAnyRole("USER", "ADMIN", "SUPERUSER")
                        .requestMatchers(ENDPOINTS_ADMIN).hasAnyRole("ADMIN", "SUPERUSER")
                        .requestMatchers(ENDPOINTS_SUPERUSER).hasRole("SUPERUSER")
                        .anyRequest().authenticated())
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

