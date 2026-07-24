-- ============================================================
-- Smart Parking Lot System — Initial Schema
-- V1: Core tables, sequences, indexes, and constraints
-- ============================================================

-- ─── Sequences ──────────────────────────────────────────────
CREATE SEQUENCE IF NOT EXISTS parking_lot_seq    START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS parking_floor_seq  START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS parking_spot_seq   START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS vehicle_seq        START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS parking_ticket_seq START WITH 1 INCREMENT BY 1;

-- ─── Parking Lots ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS parking_lots (
    id           BIGINT       PRIMARY KEY DEFAULT nextval('parking_lot_seq'),
    name         VARCHAR(200) NOT NULL,
    address      VARCHAR(500) NOT NULL,
    total_floors INT          NOT NULL CHECK (total_floors > 0),
    is_active    BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- ─── Parking Floors ──────────────────────────────────────────
CREATE TABLE IF NOT EXISTS parking_floors (
    id             BIGINT      PRIMARY KEY DEFAULT nextval('parking_floor_seq'),
    floor_number   INT         NOT NULL CHECK (floor_number >= 0),
    floor_label    VARCHAR(50) NOT NULL,
    parking_lot_id BIGINT      NOT NULL REFERENCES parking_lots(id) ON DELETE CASCADE,
    created_at     TIMESTAMP   NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMP   NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_floor_lot UNIQUE (floor_number, parking_lot_id)
);

CREATE INDEX IF NOT EXISTS idx_floor_lot ON parking_floors (parking_lot_id);

-- ─── Parking Spots ───────────────────────────────────────────
CREATE TABLE IF NOT EXISTS parking_spots (
    id          BIGINT       PRIMARY KEY DEFAULT nextval('parking_spot_seq'),
    spot_number VARCHAR(10)  NOT NULL,
    spot_size   VARCHAR(20)  NOT NULL CHECK (spot_size IN ('SMALL', 'MEDIUM', 'LARGE')),
    status      VARCHAR(20)  NOT NULL DEFAULT 'AVAILABLE'
                             CHECK (status IN ('AVAILABLE', 'OCCUPIED', 'MAINTENANCE')),
    floor_id    BIGINT       NOT NULL REFERENCES parking_floors(id) ON DELETE CASCADE,
    version     BIGINT       NOT NULL DEFAULT 0,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_spot_floor UNIQUE (spot_number, floor_id)
);

CREATE INDEX IF NOT EXISTS idx_spot_status_size ON parking_spots (status, spot_size);
CREATE INDEX IF NOT EXISTS idx_spot_floor        ON parking_spots (floor_id);

-- ─── Vehicles ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS vehicles (
    id            BIGINT       PRIMARY KEY DEFAULT nextval('vehicle_seq'),
    license_plate VARCHAR(20)  NOT NULL UNIQUE,
    vehicle_type  VARCHAR(20)  NOT NULL CHECK (vehicle_type IN ('MOTORCYCLE', 'CAR', 'BUS')),
    owner_name    VARCHAR(200),
    created_at    TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_vehicle_license_plate ON vehicles (license_plate);

-- ─── Parking Tickets ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS parking_tickets (
    id                BIGINT         PRIMARY KEY DEFAULT nextval('parking_ticket_seq'),
    ticket_number     VARCHAR(30)    NOT NULL UNIQUE,
    vehicle_id        BIGINT         NOT NULL REFERENCES vehicles(id),
    parking_spot_id   BIGINT         NOT NULL REFERENCES parking_spots(id),
    entry_time        TIMESTAMP      NOT NULL,
    exit_time         TIMESTAMP,
    duration_minutes  BIGINT,
    fee               NUMERIC(10,2),
    status            VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE'
                                     CHECK (status IN ('ACTIVE', 'COMPLETED', 'CANCELLED')),
    created_at        TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMP      NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_ticket_number          ON parking_tickets (ticket_number);
CREATE INDEX IF NOT EXISTS idx_ticket_vehicle_status  ON parking_tickets (vehicle_id, status);
CREATE INDEX IF NOT EXISTS idx_ticket_status          ON parking_tickets (status);
CREATE INDEX IF NOT EXISTS idx_ticket_entry_time      ON parking_tickets (entry_time);

-- ─── Auto-update updated_at via trigger ──────────────────────
CREATE OR REPLACE FUNCTION update_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DO $$
DECLARE
    t TEXT;
BEGIN
    FOREACH t IN ARRAY ARRAY['parking_lots','parking_floors','parking_spots','vehicles','parking_tickets']
    LOOP
        EXECUTE format(
            'DROP TRIGGER IF EXISTS trg_updated_at_%1$s ON %1$s;
             CREATE TRIGGER trg_updated_at_%1$s
             BEFORE UPDATE ON %1$s
             FOR EACH ROW EXECUTE FUNCTION update_updated_at();', t);
    END LOOP;
END $$;
