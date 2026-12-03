-- Idempotent local schema initialization.
-- The trailtales database must already exist before Spring Boot connects.

CREATE TABLE IF NOT EXISTS user_groups
(
    group_id SMALLINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name     VARCHAR(20) NOT NULL,
    PRIMARY KEY (group_id),
    UNIQUE KEY uq_user_groups_name (name)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS roles
(
    role_id SMALLINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name    VARCHAR(45) NOT NULL,
    PRIMARY KEY (role_id),
    UNIQUE KEY uq_roles_name (name)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS users
(
    user_id  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(500) NOT NULL,
    enabled  BOOLEAN NOT NULL DEFAULT TRUE,
    group_id SMALLINT UNSIGNED NOT NULL,
    PRIMARY KEY (user_id),
    UNIQUE KEY uq_users_username (username),
    CONSTRAINT fk_users_group
        FOREIGN KEY (group_id) REFERENCES user_groups (group_id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS user_roles
(
    user_id BIGINT UNSIGNED NOT NULL,
    role_id SMALLINT UNSIGNED NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user
        FOREIGN KEY (user_id) REFERENCES users (user_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role
        FOREIGN KEY (role_id) REFERENCES roles (role_id)
        ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS trails
(
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(150) NOT NULL,
    description TEXT         NOT NULL,
    location    VARCHAR(255) NOT NULL
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS waymarkers
(
    id          INT AUTO_INCREMENT NOT NULL,
    trail_id    INT          NOT NULL,
    name        VARCHAR(150) NOT NULL,
    description TEXT,
    access_code VARCHAR(20) NOT NULL UNIQUE,
    latitude    DOUBLE,
    longitude   DOUBLE,
    image_path  VARCHAR(255),
    PRIMARY KEY (id),
    CONSTRAINT fk_waymarkers_trail
        FOREIGN KEY (trail_id) REFERENCES trails (id)
);

CREATE TABLE IF NOT EXISTS waymarker_issue_reports
(
    report_id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    waymarker_id        INT NOT NULL,
    reported_by_user_id BIGINT UNSIGNED NOT NULL,
    issue_type          VARCHAR(20) NOT NULL,
    status              VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (report_id),
    CONSTRAINT fk_issue_reports_waymarker
        FOREIGN KEY (waymarker_id) REFERENCES waymarkers (id),
    CONSTRAINT fk_issue_reports_user
        FOREIGN KEY (reported_by_user_id) REFERENCES users (user_id),
    KEY idx_issue_reports_status (status),
    KEY idx_issue_reports_created_at (created_at)
) ENGINE = InnoDB;

CREATE OR REPLACE VIEW user_authorities AS
SELECT u.username AS username,
       CONCAT('ROLE_', r.name) AS authority
FROM users u
         INNER JOIN user_roles ur ON u.user_id = ur.user_id
         INNER JOIN roles r ON ur.role_id = r.role_id
WHERE u.enabled = TRUE;
