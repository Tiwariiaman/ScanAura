-- ScanAura: align hotel_rooms.status database constraint with HotelRoomStatus enum.
-- Safe to run more than once. Back up the database before applying.
ALTER TABLE hotel_rooms
    DROP CONSTRAINT IF EXISTS hotel_rooms_status_check;

ALTER TABLE hotel_rooms
    ADD CONSTRAINT hotel_rooms_status_check
    CHECK (
        status IN (
            'AVAILABLE',
            'RESERVED',
            'OCCUPIED',
            'CLEANING',
            'BLOCKED',
            'MAINTENANCE'
        )
    );

-- Verify the resulting constraint.
SELECT
    conname,
    pg_get_constraintdef(oid) AS definition
FROM pg_constraint
WHERE conrelid = 'hotel_rooms'::regclass
  AND conname = 'hotel_rooms_status_check';
