-- Add a short customer-facing reservation reference while preserving UUID primary keys.
ALTER TABLE hotel_reservations ADD COLUMN IF NOT EXISTS reference_code VARCHAR(12);
UPDATE hotel_reservations
SET reference_code = 'HT-' || upper(substr(md5(id::text), 1, 8))
WHERE reference_code IS NULL OR btrim(reference_code) = '';
CREATE UNIQUE INDEX IF NOT EXISTS uk_hotel_reservations_reference_code
    ON hotel_reservations(reference_code);
ALTER TABLE hotel_reservations ALTER COLUMN reference_code SET NOT NULL;
