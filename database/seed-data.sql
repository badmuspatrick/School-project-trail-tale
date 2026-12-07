-- TrailTales sample login data.
-- Passwords are BCrypt hashes:
--   admin     -> admin
--   user      -> user
--   superuser -> user
--
-- Sample grouping:
--   admin and superuser -> ADULT
--   user                -> CHILD

INSERT IGNORE INTO user_groups (name)
VALUES ('ADULT'),
       ('CHILD');

INSERT IGNORE INTO roles (name)
VALUES ('USER'),
       ('ADMIN'),
       ('SUPERUSER');

INSERT INTO users (username, password, enabled, group_id)
SELECT 'admin',
       '$2a$12$zKMHlbOC7UXOLCdq5ZibC.ANCzcxgpoGbode97Dc2Fi1zakG2fP6O',
       TRUE,
       group_id
FROM user_groups
WHERE name = 'ADULT'
ON DUPLICATE KEY UPDATE
    password = VALUES(password),
    enabled = VALUES(enabled),
    group_id = VALUES(group_id);

INSERT INTO users (username, password, enabled, group_id)
SELECT 'user',
       '$2a$12$J1s9zHrJiu9VKV8J7FFXJ.U0ArVGE.9h3R94.a0OGx7a7ast0bcYi',
       TRUE,
       group_id
FROM user_groups
WHERE name = 'CHILD'
ON DUPLICATE KEY UPDATE
    password = VALUES(password),
    enabled = VALUES(enabled),
    group_id = VALUES(group_id);

INSERT INTO users (username, password, enabled, group_id)
SELECT 'superuser',
       '$2a$12$J1s9zHrJiu9VKV8J7FFXJ.U0ArVGE.9h3R94.a0OGx7a7ast0bcYi',
       TRUE,
       group_id
FROM user_groups
WHERE name = 'ADULT'
ON DUPLICATE KEY UPDATE
    password = VALUES(password),
    enabled = VALUES(enabled),
    group_id = VALUES(group_id);

INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.user_id, r.role_id
FROM users u
         INNER JOIN roles r ON r.name = 'ADMIN'
WHERE u.username = 'admin';

INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.user_id, r.role_id
FROM users u
         INNER JOIN roles r ON r.name = 'USER'
WHERE u.username IN ('admin', 'user');

INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.user_id, r.role_id
FROM users u
         INNER JOIN roles r ON r.name = 'SUPERUSER'
WHERE u.username = 'superuser';

INSERT INTO locations
(id, name, location, description, latitude, longitude)
VALUES
    (1,
     'St Fagans',
     'Cardiff, Wales',
     'A description of St Fagans',
     51.4875,
     -3.2735)
    ON DUPLICATE KEY UPDATE
        name = VALUES(name),
        location = VALUES(location),
        description = VALUES(description),
        latitude = VALUES(latitude),
        longitude = VALUES(longitude);

INSERT IGNORE INTO trails (id, location_id, name, description, image_path)
VALUES
    (1, 1,
    'Bute Trail',
    'A circular walk through a garden and open meadows',
    '/assets/waymarkers/butepark.jpg'
    ),
    (2, 1,
    'Castell Coch',
    'A paved, and smooth gravel loop around a historic Victorian lake. Great for strollers, '
    'wheelchairs, and casual walks, with plenty of birdlife, a boat station.',
    '/assets/waymarkers/castellcoch.jpg'),
    (
    3, 1,
    'Cardiff Castle',
    'A short, level, paved route connecting the River Taff and Castle Green to historic parkland and arboretum trees. '
    'Easy city-center walking with cafes and visitor facilities nearby.', '/assets/waymarkers/cardiff-castle.webp'),
    (4, 1,
    'Pontcanna Fields',
    'A short, level, paved route connecting the River Taff and Castle Green to historic parkland and arboretum trees. '
    'Easy city-center walking with cafes and visitor facilities nearby.', '/assets/waymarkers/pontcanna.jpg');

INSERT INTO waymarkers
(id, location_id, name, description, access_code,
 latitude, longitude, image_path)
VALUES
    (1, 1,
     'Old Oak Tree',
     'A huge oak tree. Look out for squirrels in its branches.',
     'ABC123',
     51.4869, -3.2720,
     '/assets/waymarkers/old-oak-tree.jpeg'),

    (2, 1,
     'Duck Pond',
     'A quiet pond where you can often spot ducks, moorhens and the occasional heron.',
     'DEF456',
     51.4875, -3.2735,
     '/assets/waymarkers/duck-pond.webp'),

    (3, 1,
     'Stone Bridge',
     'An old stone bridge over the stream. Listen for the water running underneath.',
     'GHI789',
     51.4881, -3.2748,
     '/assets/waymarkers/stone-bridge.jpg'),

    (4, 1,
     'Fern Grove',
     'A peaceful area filled with ferns and woodland plants.',
     'JKL012',
     51.4890, -3.2755,
     '/assets/waymarkers/fern-grove.jpg'),

    (5, 1,
    'Gorse Mill',
    'This is a test!',
    'CVD111',
    51.4892, -3.2752,
    NULL)

    ON DUPLICATE KEY UPDATE
        location_id = VALUES(location_id),
        name = VALUES(name),
        description = VALUES(description),
        latitude = VALUES(latitude),
        longitude = VALUES(longitude),
        image_path = VALUES(image_path);

INSERT INTO trail_waymarkers
(trail_id, waymarker_id, trail_order)
VALUES
    (1, 1, 1),
    (1, 2, 2),
    (1, 3, 3),
    (2, 1, 1),
    (3, 2, 1),
    (3, 3, 2)
ON DUPLICATE KEY UPDATE
    trail_order = VALUES(trail_order);
