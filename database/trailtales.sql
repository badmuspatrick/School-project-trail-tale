-- TrailTales database setup
-- Run this script as a MariaDB user with permission to create databases.
-- The original set-up (users, groups, roles and the user_authorities view) was written by Patrick,
-- based on the class lecture. The team added the other tables later. Of those, waymarker_scans and
-- child_challenge_completions are AI-GENERATED (Claude Code, Claude Opus 5.5).

CREATE DATABASE IF NOT EXISTS trailtales
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE trailtales;

DROP VIEW IF EXISTS user_authorities;
DROP TABLE IF EXISTS child_challenge_completions;
DROP TABLE IF EXISTS waymarker_scans;
DROP TABLE IF EXISTS user_trail_sessions;
DROP TABLE IF EXISTS user_waymarker_collections;
DROP TABLE IF EXISTS waymarker_issue_reports;
DROP TABLE IF EXISTS user_roles;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS roles;
DROP TABLE IF EXISTS user_groups;
DROP TABLE IF EXISTS trail_waymarkers;
DROP TABLE IF EXISTS waymarkers;
DROP TABLE IF EXISTS trails;
DROP TABLE IF EXISTS locations;
DROP TABLE IF EXISTS parks;

CREATE TABLE user_groups
(
    group_id SMALLINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name     VARCHAR(20) NOT NULL,
    PRIMARY KEY (group_id),
    UNIQUE KEY uq_user_groups_name (name)
) ENGINE = InnoDB;

CREATE TABLE roles
(
    role_id SMALLINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name    VARCHAR(45) NOT NULL,
    PRIMARY KEY (role_id),
    UNIQUE KEY uq_roles_name (name)
) ENGINE = InnoDB;

CREATE TABLE users
(
    user_id  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(500) NOT NULL,
    enabled  BOOLEAN NOT NULL DEFAULT TRUE,
    group_id SMALLINT UNSIGNED NOT NULL,
    location_id INT NULL,
    must_change_password BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (user_id),
    UNIQUE KEY uq_users_username (username),
    CONSTRAINT fk_users_group
        FOREIGN KEY (group_id) REFERENCES user_groups (group_id)
) ENGINE = InnoDB;

CREATE TABLE user_roles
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

CREATE TABLE locations (
    id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    location VARCHAR(150) NOT NULL,
    description TEXT,
    image_path VARCHAR(255),
    latitude DOUBLE,
    longitude DOUBLE,
    PRIMARY KEY (id)
) ENGINE = InnoDB;

ALTER TABLE users
    ADD CONSTRAINT fk_users_location
        FOREIGN KEY (location_id) REFERENCES locations(id)
            ON DELETE RESTRICT;

CREATE TABLE trails (
    id INT NOT NULL AUTO_INCREMENT,
    location_id INT NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    image_path VARCHAR(255),
    PRIMARY KEY (id),
    FOREIGN KEY (location_id) REFERENCES locations(id)
        ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE waymarkers (
    id INT NOT NULL AUTO_INCREMENT,
    location_id INT NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    adult_description TEXT NOT NULL,
    access_code VARCHAR(20) NOT NULL UNIQUE,
    latitude DOUBLE,
    longitude DOUBLE,
    image_path VARCHAR(255),
    PRIMARY KEY (id),
    FOREIGN KEY (location_id) REFERENCES locations(id)
        ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE trail_waymarkers (
     trail_id INT NOT NULL,
     waymarker_id INT NOT NULL,
     trail_order INT NOT NULL,
     PRIMARY KEY (trail_id, waymarker_id),
     UNIQUE (trail_id, trail_order),
     FOREIGN KEY (trail_id) REFERENCES trails(id)
        ON DELETE RESTRICT,
     FOREIGN KEY (waymarker_id) REFERENCES waymarkers(id)
        ON DELETE RESTRICT,
     CHECK (trail_order >= 1)
) ENGINE = InnoDB;

CREATE TABLE waymarker_issue_reports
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

CREATE TABLE user_waymarker_collections
(
    collection_id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    waymarker_id            INT NOT NULL,
    collected_by_user_id    BIGINT UNSIGNED NOT NULL,
    collected_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (collection_id),
    UNIQUE KEY uq_collection_user_waymarker_pair (waymarker_id, collected_by_user_id),
    CONSTRAINT fk_collection_waymarker
        FOREIGN KEY (waymarker_id) REFERENCES waymarkers (id),
    CONSTRAINT fk_collection_user
        FOREIGN KEY (collected_by_user_id) REFERENCES users (user_id)
) ENGINE = InnoDB;

-- Story #98: Record scans per waymarker
-- One row is saved every time a waymarker's QR code (or access code) is opened.
-- Unlike user_waymarker_collections, there is NO unique key here, because the same
-- person can scan the same waymarker many times and we want to count every scan.
-- scanned_by_user_id is NULL when a guest (not logged in) scans the waymarker.
-- Foreign keys reference: https://mariadb.com/kb/en/foreign-keys/
CREATE TABLE waymarker_scans
(
    scan_id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    -- Must be exactly the same type as waymarkers.id (INT), otherwise MariaDB refuses to
    -- create the foreign key: errno 150 "Foreign key constraint is incorrectly formed"
    waymarker_id       INT NOT NULL,
    -- Must match users.user_id (BIGINT UNSIGNED) for the same reason
    scanned_by_user_id BIGINT UNSIGNED NULL,
    scanned_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (scan_id),
    CONSTRAINT fk_scans_waymarker
        FOREIGN KEY (waymarker_id) REFERENCES waymarkers (id),
    -- If a user account is deleted we keep the scan (it still counts) but forget who made it
    CONSTRAINT fk_scans_user
        FOREIGN KEY (scanned_by_user_id) REFERENCES users (user_id)
            ON DELETE SET NULL,
    -- An index makes "count the scans for this waymarker" fast as the table grows
    KEY idx_scans_waymarker (waymarker_id)
) ENGINE = InnoDB;

-- Child Mode game (task #102): one row when a logged-in child finishes every mission
-- on a waymarker page. The UNIQUE key means the bonus points can only be earned once
-- per waymarker, just like collecting the waymarker itself.
-- points_earned is saved (not worked out later) so changing a waymarker's child text
-- never changes points somebody has already earned.
CREATE TABLE child_challenge_completions
(
    completion_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    -- Same types as users.user_id and waymarkers.id, or the foreign keys fail (errno 150)
    user_id       BIGINT UNSIGNED NOT NULL,
    waymarker_id  INT NOT NULL,
    points_earned INT NOT NULL,
    completed_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (completion_id),
    UNIQUE KEY uq_child_challenge_user_waymarker (user_id, waymarker_id),
    CONSTRAINT fk_child_challenge_user
        FOREIGN KEY (user_id) REFERENCES users (user_id)
            ON DELETE CASCADE,
    CONSTRAINT fk_child_challenge_waymarker
        FOREIGN KEY (waymarker_id) REFERENCES waymarkers (id)
) ENGINE = InnoDB;

INSERT INTO user_groups (name)
VALUES ('ADULT'),
       ('CHILD');

INSERT INTO roles (name)
VALUES ('USER'),
       ('ADMIN'),
       ('SUPERUSER');

CREATE SQL SECURITY INVOKER VIEW user_authorities AS
SELECT u.username AS username,
       CONCAT('ROLE_', r.name) AS authority
FROM users u
         INNER JOIN user_roles ur ON u.user_id = ur.user_id
         INNER JOIN roles r ON ur.role_id = r.role_id
WHERE u.enabled = TRUE;

CREATE TABLE parks
(
    id INT AUTO_INCREMENT NOT NULL,
    name VARCHAR(150) NOT NULL,
    location VARCHAR(150) NOT NULL,
    description TEXT,
    image_path VARCHAR(255),
    latitude DOUBLE,
    longitude DOUBLE,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS user_trail_sessions (
    user_id BIGINT UNSIGNED NOT NULL,
    trail_id INT NOT NULL,
    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (user_id),

    FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE,

    FOREIGN KEY (trail_id)
        REFERENCES trails(id)
        ON DELETE RESTRICT
);