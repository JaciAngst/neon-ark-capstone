-- V11__seed_users_observations_feedings.sql
-- Seeds the new tables added in V8-V10. Uses subqueries to resolve foreign keys
-- by natural name/email rather than hardcoded IDs, so the seed survives
-- re-numbering if migrations are ever re-run.

-- Roles: ADMIN can see /api/admin/users, STAFF is everyone else.
INSERT INTO roles (name) VALUES
                             ('ADMIN'),
                             ('STAFF')
ON CONFLICT (name) DO NOTHING;

-- Users: mix of admins, staff, and hybrids. Email is the natural key for lookups below.
INSERT INTO users (full_name, email, phone, username) VALUES
                                                          ('Tessa Vance',     'tessa.vance@neonark.test',     '512-555-0101', 'tvance'),
                                                          ('Marcus Idowu',    'marcus.idowu@neonark.test',    '512-555-0102', 'midowu'),
                                                          ('Priya Nair',      'priya.nair@neonark.test',      '512-555-0103', 'pnair'),
                                                          ('Jin Park',        'jin.park@neonark.test',        '512-555-0104', 'jpark'),
                                                          ('Rosa Calderon',   'rosa.calderon@neonark.test',   '512-555-0105', 'rcalderon')
ON CONFLICT (email) DO NOTHING;

-- Role assignments. Tessa is pure admin. Marcus and Priya are pure staff.
-- Jin and Rosa carry both roles (senior wardens with admin access).
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE (u.email = 'tessa.vance@neonark.test'   AND r.name = 'ADMIN')
   OR (u.email = 'marcus.idowu@neonark.test'  AND r.name = 'STAFF')
   OR (u.email = 'priya.nair@neonark.test'    AND r.name = 'STAFF')
   OR (u.email = 'jin.park@neonark.test'      AND r.name = 'ADMIN')
   OR (u.email = 'jin.park@neonark.test'      AND r.name = 'STAFF')
   OR (u.email = 'rosa.calderon@neonark.test' AND r.name = 'ADMIN')
   OR (u.email = 'rosa.calderon@neonark.test' AND r.name = 'STAFF')
ON CONFLICT (user_id, role_id) DO NOTHING;

-- Observations: spread across creatures, authors, and timestamps.
-- Newest-first ordering will surface the variety once the route is wired up.
INSERT INTO observations (creature_id, author_id, note, observed_at)
SELECT c.id, u.id, obs.note, obs.observed_at::TIMESTAMP
FROM (VALUES
          ('Mossclaw',     'marcus.idowu@neonark.test',  'Defended water source against a passing Thornback. No injuries.',     '2026-04-12 09:15:00'),
          ('Mossclaw',     'priya.nair@neonark.test',    'Foraging pattern is widening. Consider expanding the territory map.', '2026-04-28 14:40:00'),
          ('Fernwhisper',  'rosa.calderon@neonark.test', 'Bioluminescence dim today. May be season-related, monitoring.',       '2026-04-15 21:10:00'),
          ('Gloomfang',    'jin.park@neonark.test',      'Venom yield from monthly extraction within normal range.',            '2026-04-20 11:00:00'),
          ('Gloomfang',    'marcus.idowu@neonark.test',  'Aggressive at keepers approach. Recommend two-person handling.',      '2026-05-02 08:25:00'),
          ('Dustviper',    'jin.park@neonark.test',      'Heat lamp output increased to 38C. Strike behavior reduced.',         '2026-04-30 16:50:00'),
          ('Scorchtalon',  'priya.nair@neonark.test',    'Wing feathers shedding. Vet flagged for follow-up.',                  '2026-05-04 10:05:00'),
          ('Emberfox',     'rosa.calderon@neonark.test', 'Curious about new enrichment toys. Engagement high.',                 '2026-05-05 19:30:00'),
          ('Abyssjaw',     'marcus.idowu@neonark.test',  'Lure pulses synchronized with feeding times. Behavior trained in.',    '2026-04-22 02:15:00'),
          ('Depthwarden',  'jin.park@neonark.test',      'Escape attempt foiled. Latch upgraded to mechanical with key access.', '2026-05-07 23:45:00'),
          ('Shimmereel',   'priya.nair@neonark.test',    'Light pulse frequency irregular. Possible stress response.',          '2026-05-09 07:20:00'),
          ('Pyrecrab',     'rosa.calderon@neonark.test', 'Shell temperature normal. No incidents.',                             '2026-05-10 13:00:00')
     ) AS obs(creature_name, author_email, note, observed_at)
         JOIN creatures c ON c.name = obs.creature_name
         JOIN users u     ON u.email = obs.author_email;

-- Feeding schedules: most active creatures get 1-3 feedings spread through the day.
-- Times deliberately overlap so the route filter has real results to return.
-- Removed/quarantined creatures still get schedules (those are care decisions, not feeding decisions).
INSERT INTO feeding_schedules (creature_id, feed_time)
SELECT c.id, sched.feed_time::TIME
FROM (VALUES
          ('Mossclaw',     '08:00'),
          ('Mossclaw',     '16:00'),
          ('Fernwhisper',  '21:00'),
          ('Thornback',    '08:00'),
          ('Thornback',    '17:00'),
          ('Gloomfang',    '11:00'),
          ('Rootstalker',  '08:00'),
          ('Rootstalker',  '20:00'),
          ('Barkshade',    '09:00'),
          ('Dustviper',    '12:00'),
          ('Sandskimmer',  '08:00'),
          ('Scorchtalon',  '10:00'),
          ('Scorchtalon',  '18:00'),
          ('Heatmite',     '08:00'),
          ('Emberfox',     '20:00'),
          ('Cinderhorn',   '08:00'),
          ('Cinderhorn',   '16:00'),
          ('Abyssjaw',     '02:00'),
          ('Tidecrawler',  '06:00'),
          ('Coralfin',     '08:00'),
          ('Coralfin',     '14:00'),
          ('Reefstinger',  '10:00'),
          ('Depthwarden',  '23:00'),
          ('Shellghost',   '08:00'),
          ('Shimmereel',   '07:00'),
          ('Lagoonsprite', '06:00'),
          ('Nyx',          '22:00'),
          ('Gravelmaw',    '08:00'),
          ('Fogweaver',    '11:00'),
          ('Pyrecrab',     '13:00'),
          ('Driftmaw',     '09:00'),
          ('Driftmaw',     '17:00')
     ) AS sched(creature_name, feed_time)
         JOIN creatures c ON c.name = sched.creature_name
ON CONFLICT (creature_id, feed_time) DO NOTHING;