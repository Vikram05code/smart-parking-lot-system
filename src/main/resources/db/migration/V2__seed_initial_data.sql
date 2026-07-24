-- ============================================================
-- Smart Parking Lot System — Seed Data
-- V2: 1 lot · 5 floors · 300 spots
--     Floor 1-2: 20 SMALL + 30 MEDIUM + 10 LARGE = 60 spots each
--     Floor 3-5: 10 SMALL + 20 MEDIUM + 5  LARGE = 35 spots each
-- ============================================================

-- Insert the parking lot
INSERT INTO parking_lots (id, name, address, total_floors, is_active, created_at, updated_at)
VALUES (nextval('parking_lot_seq'), 'Smart Urban Parking', '123 Main Street, Urban District', 5, TRUE, NOW(), NOW())
ON CONFLICT DO NOTHING;

-- Insert floors for the first (and only) active lot
DO $$
DECLARE
    lot_id  BIGINT;
    f       INT;
    labels  TEXT[] := ARRAY['Ground Floor','Floor 1','Floor 2','Floor 3','Floor 4'];
    spot_no VARCHAR;
    s       INT;
    size    VARCHAR;
    sizes   TEXT[];
    counts  INT[];
    prefix  CHAR(1);
BEGIN
    SELECT id INTO lot_id FROM parking_lots ORDER BY id LIMIT 1;

    FOR f IN 1..5 LOOP
        INSERT INTO parking_floors (id, floor_number, floor_label, parking_lot_id, created_at, updated_at)
        VALUES (nextval('parking_floor_seq'), f, labels[f], lot_id, NOW(), NOW());
    END LOOP;

    -- Seed spots per floor
    FOR f IN 1..5 LOOP
        DECLARE floor_id BIGINT;
        BEGIN
            SELECT id INTO floor_id FROM parking_floors WHERE floor_number = f AND parking_lot_id = lot_id;

            IF f <= 2 THEN
                -- Floors 1-2: 20 SMALL + 30 MEDIUM + 10 LARGE
                sizes  := ARRAY['SMALL','MEDIUM','LARGE'];
                counts := ARRAY[20, 30, 10];
            ELSE
                -- Floors 3-5: 10 SMALL + 20 MEDIUM + 5 LARGE
                sizes  := ARRAY['SMALL','MEDIUM','LARGE'];
                counts := ARRAY[10, 20, 5];
            END IF;

            FOR idx IN 1..array_length(sizes, 1) LOOP
                size   := sizes[idx];
                prefix := CASE size WHEN 'SMALL' THEN 'S' WHEN 'MEDIUM' THEN 'M' ELSE 'L' END;
                FOR s IN 1..counts[idx] LOOP
                    spot_no := prefix || '-' || LPAD(s::TEXT, 3, '0');
                    INSERT INTO parking_spots (id, spot_number, spot_size, status, floor_id, version, created_at, updated_at)
                    VALUES (nextval('parking_spot_seq'), spot_no, size, 'AVAILABLE', floor_id, 0, NOW(), NOW());
                END LOOP;
            END LOOP;
        END;
    END LOOP;
END $$;
