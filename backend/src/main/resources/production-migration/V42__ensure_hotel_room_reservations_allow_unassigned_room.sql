-- A public reservation is created as PENDING before a physical room is assigned.
-- Ensure databases upgraded through earlier migration baselines have the same rule.
ALTER TABLE hotel_reservations ALTER COLUMN room_id DROP NOT NULL;
ALTER TABLE hotel_reservations
    ADD COLUMN IF NOT EXISTS room_type_id UUID REFERENCES hotel_room_types(id);
