package com.example.trailtales.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// CHATGPT used for resources, no code generation.
/* Prompt: I added a mustChangePassword flag in my user details security config. How can I use Spring Security to
redirect a signed-in admin to /change-password whenever they try to open another page before changing their temporary
password?

It suggested the use of OncePerRequestFilter, and I learnt that it runs the check once per request dispatch. It runs
after Spring Security identifies the signed-in user, so I can read mustChangePassword and redirect to /change-password
before the controller runs.

I then asked for a real Java example, and it provided:
https://www.baeldung.com/spring-exclude-filter#using-the-shouldnotfilter-method

Further resources provided by AI:
https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/web/filter/OncePerRequestFilter.html
https://docs.spring.io/spring-security/reference/servlet/architecture.html#adding-custom-filter
 */
public class RequiredPasswordChangeFilter extends OncePerRequestFilter {

    static final String CHANGE_PASSWORD_PATH = "/change-password";

    // Let the user open the form, load its styles, or sign out
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());

        return CHANGE_PASSWORD_PATH.equals(path) || "/logout".equals(path) || path.startsWith("/styles/")
                || path.startsWith("/assets/");
    }

    // Check the signed in account before letting the request reach a controller
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null &&
                authentication.getPrincipal() instanceof TrailTalesUserDetails user
                && user.mustChangePassword()) {
            response.sendRedirect(request.getContextPath() + CHANGE_PASSWORD_PATH);
            return;
        }

        filterChain.doFilter(request, response);

    }


}
