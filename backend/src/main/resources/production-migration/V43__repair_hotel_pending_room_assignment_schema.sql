-- Public booking requests are created before a physical room is assigned.
-- Re-apply the nullable room_id invariant in case an older baseline or manual
-- schema change left the initial V38 NOT NULL constraint in place.
ALTER TABLE hotel_reservations ALTER COLUMN room_id DROP NOT NULL;

-- Keep booking columns present on databases initially upgraded without Flyway.
ALTER TABLE hotel_reservations
    ADD COLUMN IF NOT EXISTS room_type_id UUID REFERENCES hotel_room_types(id);
ALTER TABLE hotel_reservations
    ADD COLUMN IF NOT EXISTS payment_method VARCHAR(30);
ALTER TABLE hotel_reservations
    ADD COLUMN IF NOT EXISTS payment_status VARCHAR(24);

-- Backfill category references for legacy reservations where a physical room exists.
UPDATE hotel_reservations r
SET room_type_id = hr.room_type_id
FROM hotel_rooms hr
WHERE r.room_id = hr.id
  AND r.room_type_id IS NULL;
