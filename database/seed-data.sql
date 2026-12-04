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

INSERT INTO waymarkers (name, description, adult_description, access_code, latitude, longitude, image_path, trail_id, trail_order)
VALUES ('Old Oak Tree',
        'Look up at the Old Oak Tree. Can you follow one branch from the trunk all the way to its tip? Look at the bark. Does it remind you of a map or a puzzle? If you can see leaves, look for the rounded bumps along their edges. If the branches are bare, see what shapes they make against the sky. Tell someone what you spotted.',
        'Look at the shape of the tree
                        Pause where you can see both the trunk and the upper branches. Follow one of the larger branches from the trunk towards its tip and notice where it divides into smaller branches. The spread of the branches and foliage is called the crown. Look at how far it extends on each side. As you continue along the path, look back and see how a different angle changes its outline.

                        Look for signs of wildlife
                        An oak offers several places to look for signs of animal life. A bird may perch in the crown, and small insects can shelter in cracks in the bark. Acorns, when present, provide food for animals such as squirrels and birds. Stand quietly for a moment and see what you notice. You might hear a call before you see a bird, or spot movement on a branch you had passed over. Leave fallen leaves and acorns where they are so the next visitor can make their own discoveries.

                        Compare what you see through the seasons
                        The same oak can look quite different on a return visit. When leaves are present, notice the shade beneath the crown and how it changes as the branches move. When the branches are bare, look for forks and smaller twigs that were hard to see through the leaves. If you are visiting with a child, each choose one feature to look for again next time.',
        'ABC123', 51.4869, -3.2720, NULL, 1, 1),
       ('Duck Pond',
        'Watch the pond for a few moments. Can you spot a duck gliding across the water? Look for the V-shaped ripples it leaves behind. Now look near the edge of the pond. Is anything moving between the plants? If the birds are hiding, count how many different sounds you can hear. Pick your favourite thing you noticed and share it with someone walking with you.',
        'Where water meets land
                        Take a moment to compare the open water with the pond’s edge. The two areas offer different places for wildlife to feed and rest. Plants along the bank can give small animals cover, while insects may move across the surface or gather around stems. Look along the shoreline from the path. You may notice more movement there than in the middle of the pond, especially if you pause long enough for your eyes to adjust to the reflections.

                        Watch how the birds feed
                        If ducks are present, see whether they skim the surface with their bills or tip forwards to reach food below. A moorhen may be easier to spot near the plants at the water’s edge. A heron, if one visits, can stand almost motionless while watching for prey. Try following one bird for a minute. Notice where it goes when it feeds and whether it uses the same part of the pond when it rests.

                        Come back in a different season
                        A pond rewards repeat visits. On a warm day you might notice insects over the water. In colder weather, bare stems and fewer leaves can make the outline of the bank easier to see. Wind and light also change what you can observe. Reflections may hide movement on a bright day, while a sheltered patch can give you a clearer view. Choose one part of the pond to compare the next time you pass this waymarker.',
        'DEF456', 51.4875, -3.2735, NULL, 2, 1),
       ('Stone Bridge',
        'Pause by the Stone Bridge and listen. Does the stream sound like a whisper or a splash? Look at the stones from the path. Can you spot one that’s a different colour or shape from the others? Now watch the water. See if you can follow a ripple as it passes beneath the bridge.',
        'Look at how the stones fit together
                        From the path, look at the outlines of the stones and the joints between them. Some may be more regular than others, and their surfaces can look different where they face the weather or sit in shade. Look for changes in colour or texture across the bridge. These are clues to how the stone has weathered, though appearance alone cannot tell you when the bridge was built or whether a particular stone was replaced.

                        Listen to the stream
                        Pause and compare the sound of the water upstream with the sound beneath the crossing. A shallow stretch over stones may sound busier than a smooth pool nearby. If you can see the surface, watch how ripples change as the current passes an obstacle or moves through a narrower space. On another visit, the same stretch may look and sound different after rain. This is a useful place to observe how the shape of a stream affects the movement of water.

                        Think about the crossing
                        The bridge connects the paths on either side of the stream. Before moving on, look at how the trail approaches it. Does the path meet the crossing directly, or does it bend first? Notice what becomes visible once you reach the other side. A bridge is a practical part of a route, but it also gives you a chance to see the stream from a different angle and notice features you might miss when walking beside it.',
        'GHI789', 51.4881, -3.2748, NULL, 2, 2),
       ('Fern Grove',
        'Look for a fern beside the path. Its leafy branches are called fronds. Can you see how the little leaflets line up on either side? Look for a young frond curled like a tiny green spiral. If you spot one, compare it with a frond that has already opened. How many different shades of green can you count without stepping off the path?',
        'Look closely at a frond
                        The leafy part of a fern is called a frond. From the path, look at how the frond is divided. Some ferns have broad, simple fronds, while others have rows of leaflets that give them a feathered outline. If you visit while new fronds are growing, you may see their tips curled inwards. The curls gradually open as the fronds extend. Compare a young frond with an older one and see how much of its final shape you can already recognise.

                        Look for signs of reproduction
                        Ferns reproduce using spores. On some ferns, the structures that produce spores form visible clusters on the underside of the fronds. These clusters are called sori. Their shapes and positions vary between species, so they can help people identify a fern. If a frond naturally tilts towards you, see whether you can spot any clusters without handling it. Their visibility can change through the year, so this is a detail worth looking for on a repeat visit.

                        Compare the shade with the path edge
                        Look at where the ferns are growing. Do you see more under the trees or where light reaches the edges of the grove? Compare the nearby ground as well. Leaf litter, exposed soil and patches of moss can give you clues about how conditions change over a short distance. As you continue along the trail, watch for ferns in other settings. Notice whether they grow among different plants or have fronds with a different shape.',
        'JKL012', 51.4890, -3.2755, NULL, 3, 1),
        ('The Golden Tooth',
         'Imagine a castle high above a narrow path between two mountains. This is the Golden Tooth, a castle in the fictional world of Westeros. From its walls, the people inside can watch travellers coming along the road. If you were building a castle here, where would you put the gate? Point out a spot where you could see someone coming from a long way away.',
         'A castle above a mountain pass
                        In the fictional world of Westeros, the Golden Tooth overlooks a mountain pass between the Westerlands and the Riverlands. Its position explains why a relatively small castle can matter to people far beyond its walls. Where steep ground limits the routes travellers can take, a single road can carry much of the traffic between two regions. A castle overlooking that road gives its occupants a place to watch who comes through and decide who may continue.

                        A road people depend on
                        Think about who might use the pass on an ordinary day. A merchant might be carrying goods to market, a messenger might be taking news to the next town, and a family might be travelling to visit relatives. Each depends on the road for a different reason. If the crossing closes, some travellers may wait while others turn back or look for a longer route. The story uses the Golden Tooth to show how decisions made at one crossing can affect daily life on both sides of the mountains.

                        Read the landscape around you
                        Use this stop to think about how terrain shapes the routes we take. Look along the trail and notice where the path bends or changes height. Imagine planning a route through unfamiliar ground. Which features would help you choose a direction, and which would make you change course? The Golden Tooth offers an example of how the shape of the land can influence where people travel and where they choose to build.',
         'MNO142', 51.4874, -3.2794, NULL, 4, 2)

ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    description = VALUES(description),
    latitude = VALUES(latitude),
    longitude = VALUES(longitude),
    image_path = VALUES(image_path),
    trail_id = VALUES(trail_id),
    trail_order = VALUES(trail_order);
