-- V7__add_status_to_creatures.sql
-- Adds creature lifecycle status (ACTIVE / REMOVED).
-- Separate from `condition` which tracks health (STABLE/QUARANTINED/CRITICAL).
-- Capstone routes use this for soft delete: DELETE marks status=REMOVED,
-- the row stays in the database for audit history.

-- 1) Add status column. Nullable for now so the ALTER doesn't fail on existing rows.
ALTER TABLE creatures
    ADD COLUMN IF NOT EXISTS status VARCHAR(20);

-- 2) Backfill existing creatures so none are NULL.
-- Everything currently in the table is operational, so default to ACTIVE.
UPDATE creatures
SET status = 'ACTIVE'
WHERE status IS NULL;

-- 3) Lock it down: required, and limited to two known values.
ALTER TABLE creatures
    ALTER COLUMN status SET NOT NULL;

-- 4) Constraint added in a DO block so re-running this migration on a fresh DB
-- doesn't error out on a duplicate constraint name.
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM pg_constraint WHERE conname = 'chk_creatures_status'
        ) THEN
            ALTER TABLE creatures
                ADD CONSTRAINT chk_creatures_status
                    CHECK (status IN ('ACTIVE', 'REMOVED'));
        END IF;
    END $$;