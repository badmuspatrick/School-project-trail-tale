package com.example.trailtales.repositories;

import com.example.trailtales.models.*;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import com.example.trailtales.models.LocationAdminSummary;

import java.util.List;
import java.util.Optional;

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

    // Not new code. Moved from DatabaseUserDetailsService

    public List<Account> findAccountsByUsername(String username) {
        // Retrieve the database row and create an application profile before
        // creating Spring Security's UserDetails object.
        String userSql = """
                SELECT u.user_id, u.username, u.password, u.enabled, u.must_change_password, ug.name AS user_type
                FROM users u
                JOIN user_groups ug ON ug.group_id = u.group_id
                WHERE u.username = ?
                """;

        return jdbc.query(userSql, (rs, rowNumber) -> new Account(
                new UserProfile(
                        rs.getLong("user_id"),
                        rs.getString("username"),
                        UserType.valueOf(rs.getString("user_type")),
                        new UserStats(0)
                ),
                rs.getString("password"),
                rs.getBoolean("enabled"),
                rs.getBoolean("must_change_password")
        ), username);
    }

    public List<String> findRolesByUsername(String username) {
        // Query string for retrieving user's roles.
        String roleSql = """
                SELECT roles.name
                FROM roles
                JOIN user_roles ON roles.role_id = user_roles.role_id
                JOIN users ON user_roles.user_id = users.user_id
                WHERE users.username = ?""";

        return jdbc.queryForList(roleSql, String.class,username);
    }

    // Find the stored hashed password for an enabled account that requires a password change
    public Optional<String> findTemporaryPasswordHash(long userId) {
        String sql = """
                SELECT password
                FROM users
                WHERE user_id = ?
                    AND enabled = TRUE
                    AND must_change_password = TRUE""";
        return jdbc.queryForList(sql, String.class, userId).stream().findFirst();
    }

    // Replace a temporary password and set must_change_password to false
    public boolean replaceTemporaryPassword(long userId, String encodedPassword) {
        String sql = """
                UPDATE users
                SET password = ?, must_change_password = FALSE
                WHERE user_id = ?
                    AND enabled = TRUE
                    AND must_change_password = TRUE
                """;
        // Only first session can clear the flag
        return jdbc.update(sql, encodedPassword, userId) == 1;
    }

    // Lists accounts with the admin role and an assigned location
    public List<LocationAdminSummary> findLocationAdmins() {
        String sql = """
                SELECT u.username, l.name AS location_name, r.name AS role_name
                FROM users u
                JOIN locations l ON l.id = u.location_id
                JOIN user_roles ur ON ur.user_id = u.user_id
                JOIN roles r ON r.role_id = ur.role_id
                WHERE r.name = 'ADMIN'
                ORDER BY u.username
                """;

        return jdbc.query(sql, (row, rowNumber) -> new LocationAdminSummary(
                row.getString("username"),
                row.getString("location_name"),
                row.getString("role_name")
        ));
    }
}
