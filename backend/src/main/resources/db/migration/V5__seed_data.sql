-- V5: Seed data for habitats and creatures
-- Provides test data for development and verification.
-- All values must satisfy CHECK constraints from V4:
--   biome: FOREST, DESERT, OCEAN
--   danger_level: LOW, MEDIUM, HIGH
--   condition: STABLE, QUARANTINED, CRITICAL
-- Note: V3 already inserted a 'Default Habitat' (id=1), so these habitats start at id 2+.

-- ============================================
-- HABITAT SEED DATA (10 rows)
-- ============================================
INSERT INTO habitats (biome, location, min_temp_c, max_temp_c, created_at) VALUES
                                                                               ('FOREST', 'Sector A — Moss Caverns', 8, 18, NOW()),
                                                                               ('FOREST', 'Sector B — Fern Hollow', 10, 22, NOW()),
                                                                               ('FOREST', 'Sector C — Rootveil Thicket', 5, 15, NOW()),
                                                                               ('DESERT', 'Sector D — Sunstone Flats', 30, 55, NOW()),
                                                                               ('DESERT', 'Sector E — Dustwind Canyon', 25, 48, NOW()),
                                                                               ('DESERT', 'Sector F — Ember Basin', 35, 60, NOW()),
                                                                               ('OCEAN', 'Sector G — Abyssal Rift', 2, 8, NOW()),
                                                                               ('OCEAN', 'Sector H — Coral Spire', 12, 26, NOW()),
                                                                               ('OCEAN', 'Sector I — Tidecaller Depths', 4, 10, NOW()),
                                                                               ('OCEAN', 'Sector J — Shimmer Lagoon', 18, 30, NOW());

-- ============================================
-- CREATURE SEED DATA (25 rows)
-- habitat_id references habitats table.
-- IDs 2-11 correspond to the 10 habitats inserted above.
-- ============================================
INSERT INTO creatures (name, species, danger_level, condition, notes, habitat_id, created_at) VALUES
                                                                                                  ('Mossclaw', 'Ursid verdantis', 'MEDIUM', 'STABLE', 'Territorial near water sources.', 2, NOW()),
                                                                                                  ('Fernwhisper', 'Vulpin lumina', 'LOW', 'STABLE', 'Bioluminescent fur; shy but curious.', 2, NOW()),
                                                                                                  ('Thornback', 'Cervid arboris', 'LOW', 'STABLE', 'Feeds on fungal mats; social grazer.', 3, NOW()),
                                                                                                  ('Gloomfang', 'Serpentis umbra', 'HIGH', 'QUARANTINED', 'Venomous bite; avoid direct contact.', 3, NOW()),
                                                                                                  ('Rootstalker', 'Arachnid silvatica', 'MEDIUM', 'STABLE', 'Ambush predator; hides in canopy.', 4, NOW()),
                                                                                                  ('Barkshade', 'Insectoid cortex', 'LOW', 'STABLE', 'Camouflages perfectly against tree bark.', 4, NOW()),
                                                                                                  ('Dustviper', 'Serpentis arena', 'HIGH', 'CRITICAL', 'Extremely aggressive in heat. Handle with caution.', 5, NOW()),
                                                                                                  ('Sandskimmer', 'Lacertid solaris', 'LOW', 'STABLE', 'Fast-moving desert lizard; harmless.', 5, NOW()),
                                                                                                  ('Scorchtalon', 'Raptor ignis', 'HIGH', 'QUARANTINED', 'Fire-resistant feathers; attacks when cornered.', 6, NOW()),
                                                                                                  ('Heatmite', 'Acarid thermalis', 'LOW', 'STABLE', 'Microscopic but forms large colonies.', 6, NOW()),
                                                                                                  ('Emberfox', 'Vulpin pyrus', 'MEDIUM', 'STABLE', 'Nocturnal; drawn to campfires.', 7, NOW()),
                                                                                                  ('Cinderhorn', 'Bovid ignis', 'MEDIUM', 'QUARANTINED', 'Sparks fly from horns during stress.', 7, NOW()),
                                                                                                  ('Abyssjaw', 'Piscis abyssalis', 'HIGH', 'CRITICAL', 'Deep-sea predator; bioluminescent lure.', 8, NOW()),
                                                                                                  ('Tidecrawler', 'Crustacean pelagis', 'LOW', 'STABLE', 'Slow-moving bottom feeder; harmless.', 8, NOW()),
                                                                                                  ('Coralfin', 'Piscis corallum', 'LOW', 'STABLE', 'Lives symbiotically with reef structures.', 9, NOW()),
                                                                                                  ('Reefstinger', 'Cnidaria voltis', 'MEDIUM', 'STABLE', 'Mild electric discharge when threatened.', 9, NOW()),
                                                                                                  ('Depthwarden', 'Cephalopod abyssi', 'HIGH', 'QUARANTINED', 'Intelligent; has escaped containment twice.', 10, NOW()),
                                                                                                  ('Shellghost', 'Gastropod phantas', 'LOW', 'STABLE', 'Translucent shell; nearly invisible in water.', 10, NOW()),
                                                                                                  ('Shimmereel', 'Anguilla lucis', 'MEDIUM', 'STABLE', 'Produces blinding light pulses.', 11, NOW()),
                                                                                                  ('Lagoonsprite', 'Amphibia sprites', 'LOW', 'STABLE', 'Tiny; sings at dawn. Popular in research.', 11, NOW()),
                                                                                                  ('Nyx', 'Void Fox', 'HIGH', 'QUARANTINED', 'Avoid bright light; phases through barriers.', 2, NOW()),
                                                                                                  ('Gravelmaw', 'Terralith dentis', 'MEDIUM', 'STABLE', 'Burrows through rock; territorial underground.', 5, NOW()),
                                                                                                  ('Fogweaver', 'Arachnid nebula', 'MEDIUM', 'CRITICAL', 'Produces hallucinogenic mist from silk glands.', 3, NOW()),
                                                                                                  ('Pyrecrab', 'Crustacean ignis', 'HIGH', 'QUARANTINED', 'Superheated shell; do not handle bare-handed.', 7, NOW()),
                                                                                                  ('Driftmaw', 'Piscis errantis', 'MEDIUM', 'STABLE', 'Migratory; follows warm ocean currents.', 9, NOW());