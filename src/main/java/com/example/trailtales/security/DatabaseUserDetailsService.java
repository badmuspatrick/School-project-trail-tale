package com.example.trailtales.security;

import com.example.trailtales.models.UserProfile;
import com.example.trailtales.models.UserStats;
import com.example.trailtales.models.UserType;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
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


        // Retrieve the database row and create an application profile before
        // creating Spring Security's UserDetails object.
        String userSql = """
                SELECT u.user_id, u.username, u.password, u.enabled, ug.name AS user_type
                FROM users u
                JOIN user_groups ug ON ug.group_id = u.group_id
                WHERE u.username = ?
                """;

        List<Account> accounts = jdbc.query(
                userSql,
                (rs, rowNumber) -> new Account(
                        new UserProfile(
                                rs.getLong("user_id"),
                                rs.getString("username"),
                                UserType.valueOf(rs.getString("user_type")),
                                // Progress data is not persisted yet.
                                new UserStats(0)
                        ),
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
                account.profile().username()
        );

        // Handle no roles returned.
        if (roles.isEmpty()) {
            throw new UsernameNotFoundException(
                    "User has no assigned roles."
            );
        }

        // Keep the profile attached to the authenticated principal so
        // controllers can use it without querying the user again.
        return new TrailTalesUserDetails(
                account.profile(),
                account.password(),
                account.enabled(),
                roles.toArray(String[]::new)
        );
    }

    private record Account(
            UserProfile profile,
            String password,
            boolean enabled
    ) {
    }
}
