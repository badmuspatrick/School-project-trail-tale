package com.example.trailtales.security;

import com.example.trailtales.models.Account;
import com.example.trailtales.repositories.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DatabaseUserDetailsService implements UserDetailsService {

    private final AccountRepository accountRepository;

    // Loads the account and its roles for signing in
    @Override
    public UserDetails loadUserByUsername(String username) {
            List<Account> accounts = accountRepository.findAccountsByUsername(username);
            if (accounts.isEmpty()) {
                throw new UsernameNotFoundException("User not found.");
            }

            Account account = accounts.getFirst();
            List<String> roles = accountRepository.findRolesByUsername(account.profile().username());
            // Handle no roles returned.
            if (roles.isEmpty()) {
                throw new UsernameNotFoundException("user has no assigned roles");
            }

            // Keep the profile attached to the authenticated principal so
            // controllers can use it without querying the user again.
            return new TrailTalesUserDetails(
                    account.profile(),
                    account.password(),
                    account.enabled(),
                    roles.toArray(String[]::new),
                    account.mustChangePassword()
            );
        }

}
