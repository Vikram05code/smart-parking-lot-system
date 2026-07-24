-- ===========================================
-- Add allocation metadata to parking_spots
-- ===========================================

ALTER TABLE parking_spots
ADD COLUMN spot_type VARCHAR(30) NOT NULL DEFAULT 'STANDARD';

ALTER TABLE parking_spots
ADD COLUMN priority INTEGER NOT NULL DEFAULT 100;

ALTER TABLE parking_spots
ADD COLUMN distance_from_entrance INTEGER NOT NULL DEFAULT 999;

ALTER TABLE parking_spots
ADD COLUMN reservable BOOLEAN NOT NULL DEFAULT TRUE;

-- ===========================================
-- Add entrance priority to parking_floors
-- ===========================================

ALTER TABLE parking_floors
ADD COLUMN entrance_priority INTEGER NOT NULL DEFAULT 1;