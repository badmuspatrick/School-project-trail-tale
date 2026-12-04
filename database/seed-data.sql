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

INSERT IGNORE INTO trails (id, name, description, location)
VALUES ('1',
    'Bute Trail',
    'A circular walk through a garden and open meadows',
    'Cardiff'
    ),
    ('2',
    'Costell Coch',
    'A paved, and smooth gravel loop around a historic Victorian lake. Great for strollers, '
    'wheelchairs, and casual walks, with plenty of birdlife, a boat station.',
    'Cathays'),
    (
    '3',
    'Cardiff Castle',
    'A short, level, paved route connecting the River Taff and Castle Green to historic parkland and arboretum trees. '
    'Easy city-center walking with cafes and visitor facilities nearby.', 'Roath'),
    ('4',
    'Pontcanna Fields',
    'A short, level, paved route connecting the River Taff and Castle Green to historic parkland and arboretum trees. '
    'Easy city-center walking with cafes and visitor facilities nearby.', 'Newport');

INSERT INTO waymarkers (name, description, access_code, latitude, longitude, image_path, trail_id, trail_order)
VALUES ('Old Oak Tree',
        'A huge oak tree near the start of the trail. Look out for squirrels in its branches.',
        'ABC123', 51.4869, -3.2720, NULL, 1, 1),
       ('Duck Pond',
        'A quiet pond where you can often spot ducks, moorhens and the occasional heron.',
        'DEF456', 51.4875, -3.2735, NULL, 2, 1),
       ('Stone Bridge',
        'An old stone bridge over the stream. Listen for the water running underneath.',
        'GHI789', 51.4881, -3.2748, NULL, 2, 2),
       ('Fern Grove',
        'A peaceful area filled with ferns and woodland plants.',
        'JKL012', 51.4890, -3.2755, NULL, 3, 1),
        ('The Golden Tooth',
         'A small yet formidable mountain castle in the Westerlands that guards the main pass between the Westerlands and the Riverlands.',
         'MNO142', 51.4874, -3.2794, NULL, 4, 2)

ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    description = VALUES(description),
    latitude = VALUES(latitude),
    longitude = VALUES(longitude),
    image_path = VALUES(image_path),
    trail_id = VALUES(trail_id),
    trail_order = VALUES(trail_order);
