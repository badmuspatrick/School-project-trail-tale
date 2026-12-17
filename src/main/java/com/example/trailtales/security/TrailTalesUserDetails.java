package com.example.trailtales.security;

import com.example.trailtales.models.UserProfile;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

/**
 * Spring Security's authenticated user with the application profile attached.
 */
public final class TrailTalesUserDetails implements UserDetails {

    private final UserProfile profile;
    private final UserDetails securityUser;
    private final boolean mustChangePassword;

    // Create a principal with the normal sign in rules
    public TrailTalesUserDetails(
            UserProfile profile, String password, boolean enabled, String[] roles
    ) {
        this(profile,password,enabled,roles,false);
    }

    // Create a principal with the password change flag
    public TrailTalesUserDetails(
            UserProfile profile,
            String password,
            boolean enabled,
            String[] roles,
            boolean mustChangePassword
    ) {
        this.profile = profile;
        this.mustChangePassword = mustChangePassword;
        this.securityUser = User.withUsername(profile.username())
                .password(password)
                .disabled(!enabled)
                .roles(roles)
                .build();
    }

    public boolean mustChangePassword() {
        return mustChangePassword;
    }

    public UserProfile getProfile() {
        return profile;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return securityUser.getAuthorities();
    }

    @Override
    public String getPassword() {
        return securityUser.getPassword();
    }

    @Override
    public String getUsername() {
        return securityUser.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return securityUser.isAccountNonExpired();
    }

    @Override
    public boolean isAccountNonLocked() {
        return securityUser.isAccountNonLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return securityUser.isCredentialsNonExpired();
    }

    @Override
    public boolean isEnabled() {
        return securityUser.isEnabled();
    }
}
