package com.example.trailtales.security;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DatabaseUserDetailsService implements UserDetailsService {

    private final JdbcTemplate jdbc;

    // Retrieves a user from the database by their username.
    // Retrieves the stored password hash.
    // Retrieves roles and account status.
    @Override
    public UserDetails loadUserByUsername(String username) {


        // Query string for retrieving the user's details.
        String userSql = """
                SELECT username, password, enabled
                FROM users
                WHERE username = ?
                """;

        // Run that user query string through jdbc.
        List<Account> accounts = jdbc.query(
                userSql,
                (rs, rownumber) -> new Account(
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getBoolean("enabled")
                ),
                username
        );

        // Handle no account returned.
        if (accounts.isEmpty()) {
            throw new UsernameNotFoundException("User not found.");
        }

        Account account = accounts.getFirst();


        // Query string for retrieving user's roles.
        String rolesSql = """
                SELECT roles.name
                FROM roles
                JOIN user_roles ON roles.role_id = user_roles.role_id
                JOIN users ON user_roles.user_id = users.user_id
                WHERE users.username = ?""";

        // Run the query through jdbc.
        List<String> roles = jdbc.queryForList(
                rolesSql,
                String.class,
                account.username()
        );

        // Handle no roles returned.
        if (roles.isEmpty()) {
            throw new UsernameNotFoundException(
                    "User has no assigned roles."
            );
        }

        // Convert the retrieved account into a UserDetails object.
        return User.withUsername(account.username())
                .password(account.password())
                .disabled(!account.enabled())
                .roles(roles.toArray(String[]::new))
                .build();
    }

    private record Account(
            String username,
            String password,
            boolean enabled
    ) {
    }
}
