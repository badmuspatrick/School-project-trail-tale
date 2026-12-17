-- TrailTales sample login data.
-- Passwords are BCrypt hashes:
--   admin     -> admin
--   user      -> user
--   superuser -> user
--   roathadmin -> admin
--   bayadmin   -> admin
--
-- Sample grouping:
--   admin, superuser, roathadmin and bayadmin -> ADULT
--   user                -> CHILD

INSERT IGNORE INTO user_groups (name)
VALUES ('ADULT'),
       ('CHILD');

INSERT IGNORE INTO roles (name)
VALUES ('USER'),
       ('ADMIN'),
       ('SUPERUSER');

INSERT INTO users (username, password, enabled, group_id, must_change_password)
SELECT 'admin',
       '$2a$12$zKMHlbOC7UXOLCdq5ZibC.ANCzcxgpoGbode97Dc2Fi1zakG2fP6O',
       TRUE,
       group_id,
       TRUE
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

-- Story #109: two more location admins, so each one can be tested with their own location.
-- AI-GENERATED (Claude Code, Claude Opus 5.5): these two accounts and their roles.
-- Code review by Patrick:
-- - I checked the column names against trailtales.sql, and that both accounts are in the role queries below.
-- - I tested it by logging in as roathadmin and bayadmin.
-- - Error handling: ON DUPLICATE KEY UPDATE lets the script run again without creating them twice.
-- They use the same password hash as 'admin', so their password is also 'admin' (local testing only).
INSERT INTO users (username, password, enabled, group_id)
SELECT 'roathadmin',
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
SELECT 'bayadmin',
       '$2a$12$zKMHlbOC7UXOLCdq5ZibC.ANCzcxgpoGbode97Dc2Fi1zakG2fP6O',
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
WHERE u.username IN ('admin', 'roathadmin', 'bayadmin');

INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.user_id, r.role_id
FROM users u
         INNER JOIN roles r ON r.name = 'USER'
WHERE u.username IN ('admin', 'user', 'roathadmin', 'bayadmin');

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
UPDATE users
SET location_id = 1
WHERE username = 'admin';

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

INSERT INTO locations (name, location)
SELECT 'Test 2 - Bristol', 'Bristol'
WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE name = 'Test 2 - Bristol'
);

INSERT INTO trails (location_id, name, description)
SELECT l.id, 'Test 2 - Bristol Trail',
       'Sample trail for testing location access.'
FROM locations l
WHERE l.name = 'Test 2 - Bristol'
  AND NOT EXISTS (
    SELECT 1
    FROM trails t
    WHERE t.location_id = l.id
      AND t.name = 'Test 2 - Bristol Trail'
);

-- Story #109: three more locations, with an admin for Roath Park and Cardiff Bay.
-- AI-GENERATED (Claude Code, Claude Opus 5.5).
-- Code review by Patrick:
-- - I checked the column names against trailtales.sql, and the coordinates on OpenStreetMap.
-- - I tested that each new admin only sees the trails at their own location.
-- - Error handling: ON DUPLICATE KEY UPDATE lets the script run again without creating them twice.
-- These come after the Bristol insert, because Bristol gets its id (2) automatically.
-- Coordinates looked up on OpenStreetMap: https://www.openstreetmap.org
INSERT INTO locations
(id, name, location, description, latitude, longitude)
VALUES
    (3,
     'Roath Park',
     'Cardiff, Wales',
     'A public park in the north of Cardiff with a large lake and gardens.',
     51.5084,
     -3.1752),
    (4,
     'Cardiff Bay',
     'Cardiff, Wales',
     'A waterfront area in the south of Cardiff, around Roald Dahl Plass.',
     51.4639,
     -3.1642),
    (5,
     'Cathays Campus',
     'Cardiff, Wales',
     'The Cardiff University buildings and green spaces around the Main Building.',
     51.4877,
     -3.1794)
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    location = VALUES(location),
    description = VALUES(description),
    latitude = VALUES(latitude),
    longitude = VALUES(longitude);

-- Each admin has a different location. Bristol and Cathays Campus have no admin yet.
UPDATE users
SET location_id = 3
WHERE username = 'roathadmin';

UPDATE users
SET location_id = 4
WHERE username = 'bayadmin';

-- Story #109: one trail for each new location. Bristol already has trail 5.
-- AI-GENERATED (Claude Code, Claude Opus 5.5).
-- Code review by Patrick:
-- - I checked that the location ids (3, 4 and 5) match the locations above.
-- - I tested that all three trails show on the homepage and open their own page.
-- - Error handling: INSERT IGNORE skips trails that already exist, and a trail with no photo shows an icon in the list.
INSERT IGNORE INTO trails (id, location_id, name, description, image_path)
VALUES
    (6, 3,
     'Roath Park Lake Trail',
     'A short walk through Roath Park, from the glasshouse to the lighthouse in the lake.',
     NULL),
    (7, 4,
     'Cardiff Bay Waterfront Trail',
     'A short waterfront walk from the Water Tower on Roald Dahl Plass to the Norwegian Church.',
     NULL),
    (8, 5,
     'Cathays Campus Trail',
     'A walk across the Cardiff University campus, from the Main Building to the Julian Hodge Building.',
     NULL);

INSERT INTO waymarkers
(id, location_id, name, description, adult_description, access_code,
 latitude, longitude, image_path)
VALUES
    (1, 1,
     'Old Oak Tree',
     'Look up at the Old Oak Tree. Can you follow one branch from the trunk all the way to its tip? Look at the bark. Does it remind you of a map or a puzzle? If you can see leaves, look for the rounded bumps along their edges. If the branches are bare, see what shapes they make against the sky. Tell someone what you spotted.',

     'Look at the shape of the tree\nPause where you can see both the trunk and the upper branches. Follow one of the larger branches from the trunk towards its tip and notice where it divides into smaller branches. The spread of the branches and foliage is called the crown. Look at how far it extends on each side. As you continue along the path, look back and see how a different angle changes its outline.\n\nLook for signs of wildlife\nAn oak offers several places to look for signs of animal life. A bird may perch in the crown, and small insects can shelter in cracks in the bark. Acorns, when present, provide food for animals such as squirrels and birds. Stand quietly for a moment and see what you notice. You might hear a call before you see a bird, or spot movement on a branch you had passed over. Leave fallen leaves and acorns where they are so the next visitor can make their own discoveries.\n\nCompare what you see through the seasons\nThe same oak can look quite different on a return visit. When leaves are present, notice the shade beneath the crown and how it changes as the branches move. When the branches are bare, look for forks and smaller twigs that were hard to see through the leaves. If you are visiting with a child, each choose one feature to look for again next time.',

     'ABC123',
     51.4869, -3.2720,
     '/assets/waymarkers/old-oak-tree.jpeg'),

    (2, 1,
     'Duck Pond',
     'Watch the pond for a few moments. Can you spot a duck gliding across the water? Look for the V-shaped ripples it leaves behind. Now look near the edge of the pond. Is anything moving between the plants? If the birds are hiding, count how many different sounds you can hear. Pick your favourite thing you noticed and share it with someone walking with you.',

     'Where water meets land\nTake a moment to compare the open water with the pond’s edge. The two areas offer different places for wildlife to feed and rest. Plants along the bank can give small animals cover, while insects may move across the surface or gather around stems. Look along the shoreline from the path. You may notice more movement there than in the middle of the pond, especially if you pause long enough for your eyes to adjust to the reflections.\n\nWatch how the birds feed\nIf ducks are present, see whether they skim the surface with their bills or tip forwards to reach food below. A moorhen may be easier to spot near the plants at the water’s edge. A heron, if one visits, can stand almost motionless while watching for prey. Try following one bird for a minute. Notice where it goes when it feeds and whether it uses the same part of the pond when it rests.\n\nCome back in a different season\nA pond rewards repeat visits. On a warm day you might notice insects over the water. In colder weather, bare stems and fewer leaves can make the outline of the bank easier to see. Wind and light also change what you can observe. Reflections may hide movement on a bright day, while a sheltered patch can give you a clearer view. Choose one part of the pond to compare the next time you pass this waymarker.',

     'DEF456',
     51.4875, -3.2735,
     '/assets/waymarkers/duck-pond.webp'),

    (3, 1,
     'Stone Bridge',
     'Pause by the Stone Bridge and listen. Does the stream sound like a whisper or a splash? Look at the stones from the path. Can you spot one that’s a different colour or shape from the others? Now watch the water. See if you can follow a ripple as it passes beneath the bridge.',

     'Look at how the stones fit together\nFrom the path, look at the outlines of the stones and the joints between them. Some may be more regular than others, and their surfaces can look different where they face the weather or sit in shade. Look for changes in colour or texture across the bridge. These are clues to how the stone has weathered, though appearance alone cannot tell you when the bridge was built or whether a particular stone was replaced.\n\nListen to the stream\nPause and compare the sound of the water upstream with the sound beneath the crossing. A shallow stretch over stones may sound busier than a smooth pool nearby. If you can see the surface, watch how ripples change as the current passes an obstacle or moves through a narrower space. On another visit, the same stretch may look and sound different after rain. This is a useful place to observe how the shape of a stream affects the movement of water.\n\nThink about the crossing\nThe bridge connects the paths on either side of the stream. Before moving on, look at how the trail approaches it. Does the path meet the crossing directly, or does it bend first? Notice what becomes visible once you reach the other side. A bridge is a practical part of a route, but it also gives you a chance to see the stream from a different angle and notice features you might miss when walking beside it.',

     'GHI789',
     51.4881, -3.2748,
     '/assets/waymarkers/stone-bridge.jpg'),

    (4, 1,
     'Fern Grove',
     'Look for a fern beside the path. Its leafy branches are called fronds. Can you see how the little leaflets line up on either side? Look for a young frond curled like a tiny green spiral. If you spot one, compare it with a frond that has already opened. How many different shades of green can you count without stepping off the path?',

     'Look closely at a frond\nThe leafy part of a fern is called a frond. From the path, look at how the frond is divided. Some ferns have broad, simple fronds, while others have rows of leaflets that give them a feathered outline. If you visit while new fronds are growing, you may see their tips curled inwards. The curls gradually open as the fronds extend. Compare a young frond with an older one and see how much of its final shape you can already recognise.\n\nLook for signs of reproduction\nFerns reproduce using spores. On some ferns, the structures that produce spores form visible clusters on the underside of the fronds. These clusters are called sori. Their shapes and positions vary between species, so they can help people identify a fern. If a frond naturally tilts towards you, see whether you can spot any clusters without handling it. Their visibility can change through the year, so this is a detail worth looking for on a repeat visit.\n\nCompare the shade with the path edge\nLook at where the ferns are growing. Do you see more under the trees or where light reaches the edges of the grove? Compare the nearby ground as well. Leaf litter, exposed soil and patches of moss can give you clues about how conditions change over a short distance. As you continue along the trail, watch for ferns in other settings. Notice whether they grow among different plants or have fronds with a different shape.',

     'JKL012',
     51.4890, -3.2755,
     '/assets/waymarkers/fern-grove.jpg'),

    (5, 1,
     'Gorse Mill',
     'This is a test!',
     'Adult test!',
     'CVD111',
     51.4892, -3.2752,
     NULL),

    -- Story #109: two waymarkers for each new location, and two for Bristol.
    -- AI-GENERATED (Claude Code, Claude Opus 5.5).
    -- Code review by Patrick:
    -- - I checked each location id, that no access code is used twice, and the coordinates on OpenStreetMap.
    -- - I tested that the new waymarkers open, with their adult text and their Child Mode missions.
    -- - Error handling: ON DUPLICATE KEY UPDATE lets the script run again without creating them twice.
    -- Coordinates looked up on OpenStreetMap: https://www.openstreetmap.org
    (6, 2,
     'Cabot Tower',
     'Look up at Cabot Tower. Can you see the very top? Count the windows you can see from where you are standing. Walk a little way along the path and look again. Does the tower look taller or shorter? Tell someone what you think you could see from the top.',

     'A tower on the hill\nCabot Tower stands on Brandon Hill. It was built in the 1890s to mark 400 years since John Cabot sailed from Bristol in 1497. Look at how the colours of the stone change from the base to the top.\n\nLook out over the city\nTurn around and look at the view. See how many other landmarks you can pick out from here.',

     'BRS001',
     51.4540, -2.6068,
     NULL),

    (7, 2,
     'SS Great Britain',
     'Look at the long ship. Can you find the front and the back? Count the masts. Listen for the sounds of the harbour. What can you hear? Tell someone where you would sail if this was your ship.',

     'A ship made of iron\nThe SS Great Britain was designed by Isambard Kingdom Brunel and launched in 1843. She had an iron hull and a propeller at a time when most ships were still made of wood.\n\nBack where she began\nThe ship now rests in the same dry dock in Bristol where she was built. Look at the shape of the hull and compare it with the modern boats nearby.',

     'BRS002',
     51.4491, -2.6083,
     NULL),

    (8, 3,
     'Roath Park Conservatory',
     'Look at the big glasshouse. Why do you think it is made of glass? Look for the tallest plant you can see. Count how many different leaf shapes you can spot. Tell someone which plant is your favourite.',

     'A home for warm-weather plants\nThe glass lets in sunlight and helps to keep the air inside warm. This means plants from hotter countries can grow here all year round.\n\nCompare the leaves\nLook at the size and shape of the leaves. Some are wide and flat, and others are long and thin. Think about how each shape might help the plant.',

     'RTH001',
     51.5038, -3.1749,
     NULL),

    (9, 3,
     'Scott Memorial Lighthouse',
     'Look across the lake and find the white lighthouse. What shape is the top? Look for a small ship near the top of the tower. Count the birds you can see on the water. Listen for a splash. What do you think made it?',

     'A lighthouse in a lake\nThis tower is a memorial to Captain Robert Falcon Scott. His ship, the Terra Nova, left Cardiff in 1910 on its way to Antarctica.\n\nWatch the water\nThe lake is a good place to see water birds. Stand still for a minute and notice which birds stay close to the edge and which prefer the open water.',

     'RTH002',
     51.5067, -3.1750,
     NULL),

    (10, 4,
     'Water Tower',
     'Look up at the tall, shiny tower. Can you see your reflection? Look for water running down the sides. Listen carefully. Does the water make a sound? Walk around the tower and find your favourite side.',

     'A tower of metal and water\nThe Water Tower stands on Roald Dahl Plass, named after the author who was born in Cardiff. When it is switched on, water runs down its metal surface.\n\nLook at the reflections\nMove a few steps to either side and watch how the reflections change with the light and the weather.',

     'BAY001',
     51.4645, -3.1643,
     NULL),

    (11, 4,
     'Norwegian Church',
     'Look at the white church. What is it made of? Find the pointed spire on the roof. Count the windows you can see. Listen for seagulls and boats. Tell someone what you can see on the water.',

     'A church for sailors\nThis wooden church was first built in the 1800s for Norwegian sailors whose ships came to the docks in Cardiff. The author Roald Dahl, whose parents were Norwegian, was baptised in it.\n\nLook at the building\nCompare the painted wood with the brick, stone and glass of the other buildings around the bay.',

     'BAY002',
     51.4614, -3.1619,
     NULL),

    (12, 5,
     'Main Building',
     'Look at the big pale building. Can you find the main entrance? Count the windows in one row. Look for patterns carved into the stone. Tell someone which pattern you like best.',

     'The heart of the campus\nCardiff University''s Main Building opened in the early 1900s. It is made of pale Portland stone, like many of the other buildings in Cathays Park.\n\nLook for the details\nLook closely at the stonework around the windows and doors. Notice which parts are plain and which have been carved.',

     'CTH001',
     51.4877, -3.1794,
     NULL),

    (13, 5,
     'Julian Hodge Building',
     'Look at the shape of this building. How many floors can you count? Look for something round and something square. Listen to the sounds around you. Can you hear people, birds or cars?',

     'A different style\nThe Julian Hodge Building is much more modern than the Main Building. Compare the materials and the shape of the windows with the stone building where this trail starts.\n\nA place to learn\nNotice how the space around the building is used, and where people choose to stop, sit or meet.',

     'CTH002',
     51.4918, -3.1851,
     NULL)

ON DUPLICATE KEY UPDATE
    location_id = VALUES(location_id),
    name = VALUES(name),
    description = VALUES(description),
    adult_description = VALUES(adult_description),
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
    (3, 3, 2),
    -- Story #109: Bristol, Roath Park, Cardiff Bay and Cathays Campus
    -- AI-GENERATED (Claude Code, Claude Opus 5.5).
    -- Code review by Patrick:
    -- - I checked that each trail and its waymarkers are at the same location, and that the order starts at 1.
    -- - I tested that each new trail page shows its two stops in the right order.
    (5, 6, 1),
    (5, 7, 2),
    (6, 8, 1),
    (6, 9, 2),
    (7, 10, 1),
    (7, 11, 2),
    (8, 12, 1),
    (8, 13, 2)
ON DUPLICATE KEY UPDATE
    trail_order = VALUES(trail_order);

-- Story #98: sample waymarker scans so the admin scan tables have data to show.
-- AI-GENERATED (Claude Code, Claude Opus 5.5): the sample scans query.
-- Code review by Patrick:
-- - I checked the table and column names against trailtales.sql, and that waymarkers 1, 2 and 4 exist.
-- - I tested it by starting the app and comparing the Waymarker scans page with the expected results below.
-- - Error handling: WHERE NOT EXISTS stops duplicate rows if the script runs again.
-- A NULL scanned_by_user_id is a guest scan. The WHERE NOT EXISTS stops the samples being
-- added again if this script is run on a database that already has scans in it.
-- Expected results:  Old Oak Tree 5 scans / 2 unique users ('user' scans twice, guests not counted)
--                    Duck Pond    2 scans / 1 unique user
--                    Fern Grove   2 scans / 1 unique user (not on any trail)
INSERT INTO waymarker_scans (waymarker_id, scanned_by_user_id)
SELECT sample.waymarker_id, u.user_id
FROM (SELECT 1 AS waymarker_id, 'user' AS username
      UNION ALL SELECT 1, 'user'
      UNION ALL SELECT 1, 'admin'
      UNION ALL SELECT 1, NULL
      UNION ALL SELECT 1, NULL
      UNION ALL SELECT 2, 'user'
      UNION ALL SELECT 2, NULL
      UNION ALL SELECT 4, 'user'
      UNION ALL SELECT 4, NULL) AS sample
         LEFT JOIN users u ON u.username = sample.username
WHERE NOT EXISTS (SELECT 1 FROM waymarker_scans);
