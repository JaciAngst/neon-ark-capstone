-- V6: Add created_at defaults and temperature validation constraint
--
-- 1) Default values for created_at columns:
--    Ensures timestamps are always set even if the application layer
--    forgets to provide one. Reduces risk of NOT NULL violations.
--
-- 2) Temperature range constraint on habitats:
--    Ensures min_temp_c is always less than max_temp_c.
--    Prevents data entry errors that could affect habitat safety calculations.

-- Set default for creatures.created_at
ALTER TABLE creatures
    ALTER COLUMN created_at SET DEFAULT NOW();

-- Set default for habitats.created_at
ALTER TABLE habitats
    ALTER COLUMN created_at SET DEFAULT NOW();

-- Ensure min temperature is always less than max temperature
ALTER TABLE habitats
    ADD CONSTRAINT chk_habitats_temp_range
        CHECK (min_temp_c < max_temp_c);