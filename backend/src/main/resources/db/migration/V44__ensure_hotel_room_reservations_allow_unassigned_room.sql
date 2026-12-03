-- A public reservation is created as PENDING before a physical room is assigned.
-- room_id must therefore be nullable. This repeats the V42 intent as a safe repair
-- for databases that were upgraded with Hibernate ddl-auto=update instead of Flyway.
ALTER TABLE hotel_reservations ALTER COLUMN room_id DROP NOT NULL;

ALTER TABLE hotel_reservations
    ADD COLUMN IF NOT EXISTS room_type_id UUID REFERENCES hotel_room_types(id);
