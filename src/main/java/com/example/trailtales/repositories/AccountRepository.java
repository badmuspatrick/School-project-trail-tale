package com.example.trailtales.repositories;

import com.example.trailtales.models.RegistrationForm;
import com.example.trailtales.security.DatabaseUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;

@Repository
@RequiredArgsConstructor
public class AccountRepository {
    private final JdbcTemplate jdbc;

    // Run a query for the chosen username to see if it exists in the DB
    public boolean usernameExists(String username) {
        System.out.println("I'm running!");
        String sql = "SELECT COUNT(*) FROM users WHERE username=?"; // InteliJ autofill
        Integer count = jdbc.queryForObject(sql, Integer.class, username);
        return count != null && count > 0;
    }

    // Creation of an admin user
    public boolean createAdminUser(String username, String encodedPassword, long locationId) {
        String sql = """
                INSERT INTO users (
                username, password, enabled, group_id, location_id, must_change_password
                )
                SELECT ?, ?, TRUE,
                    (SELECT group_id FROM user_groups WHERE name = 'ADULT'),
                    id, TRUE
                FROM locations
                WHERE id = ?
                """;

        return jdbc.update(sql, username, encodedPassword, locationId) == 1;
    }

    // Called by SignUpService to pass the form data as SQL to create a user.
    public void createUser(String username, String encodedPassword, String groupName) {
        System.out.println("createUser: I'm running!");
        String createUserSQL = """
                INSERT INTO users (username, password, enabled, group_id)
                VALUES (?, ?, TRUE, (SELECT group_id FROM user_groups WHERE name = ?))
                """;

        jdbc.update(createUserSQL, username, encodedPassword, groupName);
    }

    // Assigns default role of USER because of the separate user_roles table.
    public void assignDefaultRole(String username) {
        assignRole(username, "USER"); // Can simplify the role insertion because of new assignRole
    }

    // Assigns role to a user
    public void assignRole(String username, String roleName) {
        String sql = """
                INSERT INTO user_roles (user_id, role_id)
                VALUES (
                    (SELECT user_id FROM users WHERE username = ?),
                    (SELECT role_id FROM roles WHERE name = ?)
                )
                """;

        jdbc.update(sql, username, roleName);
    }

}
