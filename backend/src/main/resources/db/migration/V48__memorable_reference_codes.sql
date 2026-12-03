-- Human-readable references for appointments and hotel reservations.
-- Existing UUID primary keys remain unchanged and continue to be used internally.
ALTER TABLE appointments ADD COLUMN IF NOT EXISTS reference_code VARCHAR(16);
UPDATE appointments SET reference_code = 'AP-' || upper(substr(md5(id::text), 1, 6))
WHERE reference_code IS NULL;
ALTER TABLE appointments ALTER COLUMN reference_code SET NOT NULL;
CREATE UNIQUE INDEX IF NOT EXISTS ux_appointments_reference_code ON appointments(reference_code);

ALTER TABLE hotel_reservations ADD COLUMN IF NOT EXISTS reference_code VARCHAR(16);
UPDATE hotel_reservations SET reference_code = 'HT-' || upper(substr(md5(id::text), 1, 6))
WHERE reference_code IS NULL;
ALTER TABLE hotel_reservations ALTER COLUMN reference_code SET NOT NULL;
CREATE UNIQUE INDEX IF NOT EXISTS ux_hotel_reservations_reference_code ON hotel_reservations(reference_code);
