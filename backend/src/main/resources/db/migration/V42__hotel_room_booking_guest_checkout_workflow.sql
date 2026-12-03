-- Hotel room categories are separate from physical room numbers. Existing hotel_rooms
-- are retained as physical rooms and grouped into categories for backward compatibility.
CREATE TABLE IF NOT EXISTS hotel_room_types (
 id UUID PRIMARY KEY DEFAULT gen_random_uuid(), business_id UUID NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
 name VARCHAR(100) NOT NULL, description VARCHAR(1200), bed_configuration VARCHAR(120) NOT NULL,
 capacity INTEGER NOT NULL CHECK (capacity BETWEEN 1 AND 30), bed_count INTEGER NOT NULL CHECK (bed_count BETWEEN 1 AND 30),
 price_per_night NUMERIC(12,2) NOT NULL CHECK (price_per_night > 0), active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT uk_hotel_room_type_name UNIQUE(business_id,name)
);
CREATE TABLE IF NOT EXISTS hotel_room_type_images (
 room_type_id UUID NOT NULL REFERENCES hotel_room_types(id) ON DELETE CASCADE,
 display_order INTEGER NOT NULL CHECK(display_order BETWEEN 0 AND 3), image_url VARCHAR(1000) NOT NULL,
 PRIMARY KEY(room_type_id,display_order)
);
CREATE TABLE IF NOT EXISTS hotel_room_type_facilities (
 room_type_id UUID NOT NULL REFERENCES hotel_room_types(id) ON DELETE CASCADE,
 facility VARCHAR(100) NOT NULL, PRIMARY KEY(room_type_id,facility)
);
ALTER TABLE hotel_rooms ADD COLUMN IF NOT EXISTS room_type_id UUID REFERENCES hotel_room_types(id);
-- Backfill one category per business and legacy room type; legacy room attributes remain intact.
WITH grouped AS (
 SELECT business_id, room_type, MIN(capacity) AS capacity, MIN(bed_count) AS bed_count,
        MIN(price_per_night) AS price_per_night
 FROM hotel_rooms GROUP BY business_id, room_type
), inserted AS (
 INSERT INTO hotel_room_types(id,business_id,name,bed_configuration,capacity,bed_count,price_per_night,description,created_at,updated_at)
 SELECT gen_random_uuid(),business_id,room_type,room_type,GREATEST(1,capacity),GREATEST(1,bed_count),GREATEST(0.01,price_per_night),NULL,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP
 FROM grouped g WHERE NOT EXISTS (SELECT 1 FROM hotel_room_types t WHERE t.business_id=g.business_id AND lower(t.name)=lower(g.room_type))
 RETURNING id,business_id,name
)
UPDATE hotel_rooms r SET room_type_id=t.id FROM hotel_room_types t
WHERE t.business_id=r.business_id AND lower(t.name)=lower(r.room_type) AND r.room_type_id IS NULL;
INSERT INTO hotel_room_type_images(room_type_id,display_order,image_url)
SELECT room_type_id,0,MIN(image_url) FROM hotel_rooms
WHERE room_type_id IS NOT NULL AND image_url IS NOT NULL AND btrim(image_url)<>''
GROUP BY room_type_id ON CONFLICT DO NOTHING;
INSERT INTO hotel_room_type_facilities(room_type_id,facility)
SELECT DISTINCT r.room_type_id, btrim(split_facility.value)
FROM hotel_rooms r
CROSS JOIN LATERAL regexp_split_to_table(COALESCE(r.amenities,''), ',') AS split_facility(value)
WHERE r.room_type_id IS NOT NULL AND btrim(split_facility.value)<>''
ON CONFLICT DO NOTHING;
ALTER TABLE hotel_reservations ALTER COLUMN room_id DROP NOT NULL;
ALTER TABLE hotel_reservations ADD COLUMN IF NOT EXISTS room_type_id UUID REFERENCES hotel_room_types(id);
ALTER TABLE hotel_reservations ADD COLUMN IF NOT EXISTS payment_method VARCHAR(30) DEFAULT 'PAY_AT_RECEPTION';
ALTER TABLE hotel_reservations ADD COLUMN IF NOT EXISTS payment_status VARCHAR(24) DEFAULT 'PENDING';
UPDATE hotel_reservations r SET room_type_id=hr.room_type_id FROM hotel_rooms hr WHERE r.room_id=hr.id AND r.room_type_id IS NULL;
UPDATE hotel_reservations SET payment_method='PAY_AT_RECEPTION' WHERE payment_method IS NULL;
UPDATE hotel_reservations SET payment_status='PENDING' WHERE payment_status IS NULL;
ALTER TABLE hotel_rooms DROP CONSTRAINT IF EXISTS ck_hotel_room_status;
ALTER TABLE hotel_rooms ADD CONSTRAINT ck_hotel_room_status CHECK(status IN ('AVAILABLE','RESERVED','OCCUPIED','CLEANING','BLOCKED','MAINTENANCE'));
ALTER TABLE hotel_reservations DROP CONSTRAINT IF EXISTS ck_hotel_res_status;
ALTER TABLE hotel_reservations ADD CONSTRAINT ck_hotel_res_status CHECK(status IN ('PENDING','AWAITING_PAYMENT','CONFIRMED','REJECTED','CHECKED_IN','CHECKOUT_REQUESTED','CHECKED_OUT','CANCELLED','NO_SHOW'));
CREATE TABLE IF NOT EXISTS hotel_settings (
 id UUID PRIMARY KEY DEFAULT gen_random_uuid(), business_id UUID NOT NULL UNIQUE REFERENCES businesses(id) ON DELETE CASCADE,
 check_in_time TIME NOT NULL DEFAULT '12:00', check_out_time TIME NOT NULL DEFAULT '11:00',
 early_check_in_grace_minutes INTEGER NOT NULL DEFAULT 0 CHECK(early_check_in_grace_minutes BETWEEN 0 AND 720),
 late_check_out_grace_minutes INTEGER NOT NULL DEFAULT 0 CHECK(late_check_out_grace_minutes BETWEEN 0 AND 720),
 require_guest_documents BOOLEAN NOT NULL DEFAULT TRUE, active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS hotel_reservation_guests (
 id UUID PRIMARY KEY DEFAULT gen_random_uuid(), reservation_id UUID NOT NULL REFERENCES hotel_reservations(id) ON DELETE CASCADE,
 guest_name VARCHAR(150) NOT NULL, guest_phone VARCHAR(30), document_type VARCHAR(40), primary_guest BOOLEAN NOT NULL DEFAULT FALSE, guest_order INTEGER NOT NULL DEFAULT 0,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_hotel_res_guest_reservation ON hotel_reservation_guests(reservation_id);
CREATE TABLE IF NOT EXISTS hotel_guest_documents (
 id UUID PRIMARY KEY DEFAULT gen_random_uuid(), reservation_guest_id UUID NOT NULL REFERENCES hotel_reservation_guests(id) ON DELETE CASCADE,
 storage_key VARCHAR(80) NOT NULL UNIQUE, original_filename VARCHAR(180), content_type VARCHAR(100), file_size BIGINT NOT NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_hotel_guest_document_guest ON hotel_guest_documents(reservation_guest_id);
CREATE TABLE IF NOT EXISTS hotel_checkout_requests (
 id UUID PRIMARY KEY DEFAULT gen_random_uuid(), reservation_id UUID NOT NULL REFERENCES hotel_reservations(id) ON DELETE CASCADE,
 status VARCHAR(20) NOT NULL DEFAULT 'PENDING', requested_at TIMESTAMP NOT NULL, decided_at TIMESTAMP, owner_note VARCHAR(1000),
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT ck_hotel_checkout_status CHECK(status IN ('PENDING','APPROVED','REJECTED'))
);
CREATE INDEX IF NOT EXISTS idx_hotel_checkout_status ON hotel_checkout_requests(status,created_at);
