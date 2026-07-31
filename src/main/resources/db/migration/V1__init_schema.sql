-- V1__init_schema.sql
-- Parking Lot Management System — initial schema.
-- Normalized into 5 tables: floors, parking_spots, vehicles, tickets, pricing_rules.

CREATE TABLE floors (
    id            BIGSERIAL PRIMARY KEY,
    floor_number  INTEGER NOT NULL,
    name          VARCHAR(100),
    CONSTRAINT uq_floors_floor_number UNIQUE (floor_number)
);

CREATE TABLE parking_spots (
    id           BIGSERIAL PRIMARY KEY,
    spot_number  INTEGER NOT NULL,
    spot_type    VARCHAR(20) NOT NULL CHECK (spot_type IN ('SMALL', 'MEDIUM', 'LARGE')),
    occupied     BOOLEAN NOT NULL DEFAULT FALSE,
    floor_id     BIGINT NOT NULL REFERENCES floors(id) ON DELETE CASCADE,
    version      BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_spot_per_floor UNIQUE (floor_id, spot_number)
);

-- Hottest read path in the system: "find me an available spot of type X".
-- Runs on every single vehicle entry request.
CREATE INDEX idx_spot_type_occupied ON parking_spots (spot_type, occupied);

-- Single-table inheritance for the Vehicle hierarchy (Car/Bike/Truck).
-- vehicle_type is Hibernate's discriminator column.
CREATE TABLE vehicles (
    id            BIGSERIAL PRIMARY KEY,
    plate_number  VARCHAR(20) NOT NULL,
    vehicle_type  VARCHAR(31) NOT NULL CHECK (vehicle_type IN ('CAR', 'BIKE', 'TRUCK')),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_vehicles_plate_number UNIQUE (plate_number)
);

CREATE TABLE tickets (
    id          BIGSERIAL PRIMARY KEY,
    vehicle_id  BIGINT NOT NULL REFERENCES vehicles(id) ON DELETE RESTRICT,
    spot_id     BIGINT NOT NULL REFERENCES parking_spots(id) ON DELETE RESTRICT,
    entry_time  TIMESTAMPTZ NOT NULL,
    exit_time   TIMESTAMPTZ,
    fee         NUMERIC(10, 2),
    status      VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'CLOSED'))
);

-- Used to quickly find "does this vehicle already have an active ticket"
-- and "is this spot currently tied to an open ticket".
CREATE INDEX idx_ticket_status ON tickets (status);
CREATE INDEX idx_ticket_vehicle_status ON tickets (vehicle_id, status);
CREATE INDEX idx_ticket_spot_status ON tickets (spot_id, status);

CREATE TABLE pricing_rules (
    id              BIGSERIAL PRIMARY KEY,
    vehicle_type    VARCHAR(20) NOT NULL CHECK (vehicle_type IN ('CAR', 'BIKE', 'TRUCK')),
    rate_per_hour   NUMERIC(10, 2) NOT NULL,
    CONSTRAINT uq_pricing_rules_vehicle_type UNIQUE (vehicle_type)
);

-- Seed default per-vehicle-type rates so VehicleTypePricingStrategy works
-- out of the box if parking.pricing.strategy=vehicleType is enabled.
INSERT INTO pricing_rules (vehicle_type, rate_per_hour) VALUES
    ('BIKE', 10.00),
    ('CAR', 20.00),
    ('TRUCK', 35.00);

-- Seed a small default lot: 2 floors with a mix of spot sizes, so the API
-- is immediately usable after startup without hitting the admin endpoints first.
INSERT INTO floors (floor_number, name) VALUES (1, 'Ground Floor'), (2, 'First Floor');

INSERT INTO parking_spots (spot_number, spot_type, occupied, floor_id)
SELECT s.spot_number, s.spot_type, FALSE, f.id
FROM floors f
CROSS JOIN LATERAL (
    VALUES
        (1, 'SMALL'), (2, 'SMALL'), (3, 'SMALL'),
        (4, 'MEDIUM'), (5, 'MEDIUM'), (6, 'MEDIUM'),
        (7, 'LARGE'), (8, 'LARGE')
) AS s(spot_number, spot_type);
