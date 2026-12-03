CREATE TABLE hotel_rooms (
 id UUID PRIMARY KEY, business_id UUID NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
 room_number VARCHAR(30) NOT NULL, room_type VARCHAR(80) NOT NULL, floor_label VARCHAR(30),
 capacity INTEGER NOT NULL CHECK (capacity > 0), bed_count INTEGER NOT NULL CHECK (bed_count > 0),
 price_per_night NUMERIC(12,2) NOT NULL CHECK (price_per_night > 0), amenities VARCHAR(1500), image_url VARCHAR(1000),
 status VARCHAR(24) NOT NULL DEFAULT 'AVAILABLE', active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT uk_hotel_room_business_number UNIQUE(business_id,room_number),
 CONSTRAINT ck_hotel_room_status CHECK(status IN ('AVAILABLE','BLOCKED','MAINTENANCE'))
);
CREATE INDEX idx_hotel_rooms_business_type ON hotel_rooms(business_id,room_type,status);
CREATE TABLE hotel_reservations (
 id UUID PRIMARY KEY, business_id UUID NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
 room_id UUID NOT NULL REFERENCES hotel_rooms(id), guest_name VARCHAR(150) NOT NULL, guest_phone VARCHAR(30) NOT NULL,
 guest_email VARCHAR(254), check_in_date DATE NOT NULL, check_out_date DATE NOT NULL,
 guest_count INTEGER NOT NULL CHECK(guest_count > 0), quoted_total NUMERIC(12,2) NOT NULL CHECK(quoted_total >= 0),
 status VARCHAR(24) NOT NULL DEFAULT 'PENDING', customer_notes VARCHAR(1000), decision_note VARCHAR(1000),
 checked_in_at TIMESTAMP, checked_out_at TIMESTAMP,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT ck_hotel_res_dates CHECK(check_out_date > check_in_date),
 CONSTRAINT ck_hotel_res_status CHECK(status IN ('PENDING','CONFIRMED','REJECTED','CHECKED_IN','CHECKED_OUT','CANCELLED'))
);
CREATE INDEX idx_hotel_res_business_dates ON hotel_reservations(business_id,check_in_date,check_out_date);
CREATE INDEX idx_hotel_res_room_dates ON hotel_reservations(room_id,check_in_date,check_out_date);
CREATE TABLE hotel_guests (
 id UUID PRIMARY KEY, business_id UUID NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
 reservation_id UUID NOT NULL UNIQUE REFERENCES hotel_reservations(id), room_id UUID NOT NULL REFERENCES hotel_rooms(id),
 name VARCHAR(150) NOT NULL, phone VARCHAR(30) NOT NULL, email VARCHAR(254), identity_reference_hash VARCHAR(255),
 checked_in_at TIMESTAMP NOT NULL, checked_out_at TIMESTAMP,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_hotel_guest_business_phone ON hotel_guests(business_id,phone);
CREATE TABLE hotel_folio_items (
 id UUID PRIMARY KEY, guest_id UUID NOT NULL REFERENCES hotel_guests(id) ON DELETE CASCADE,
 description VARCHAR(160) NOT NULL, amount NUMERIC(12,2) NOT NULL CHECK(amount > 0), reference_type VARCHAR(40), reference_id VARCHAR(80),
 status VARCHAR(16) NOT NULL DEFAULT 'OPEN', created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT ck_hotel_folio_status CHECK(status IN ('OPEN','SETTLED','VOID'))
);
CREATE INDEX idx_hotel_folio_guest ON hotel_folio_items(guest_id,created_at);
CREATE TABLE hotel_folio_payments (
 id UUID PRIMARY KEY, guest_id UUID NOT NULL REFERENCES hotel_guests(id) ON DELETE CASCADE,
 amount NUMERIC(12,2) NOT NULL CHECK(amount > 0), payment_method VARCHAR(30) NOT NULL, reference VARCHAR(120),
 received_at TIMESTAMP NOT NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_hotel_folio_payment_guest ON hotel_folio_payments(guest_id,received_at);
CREATE TABLE business_analytics_events (
 id UUID PRIMARY KEY, business_id UUID NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
 event_type VARCHAR(40) NOT NULL, subject_id VARCHAR(80), source VARCHAR(80),
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_analytics_business_created ON business_analytics_events(business_id,created_at);
CREATE INDEX idx_analytics_business_type ON business_analytics_events(business_id,event_type);
CREATE TABLE plan_feature_entitlements (
 id UUID PRIMARY KEY, plan_id UUID NOT NULL REFERENCES plans(id) ON DELETE CASCADE,
 feature_key VARCHAR(80) NOT NULL, enabled BOOLEAN NOT NULL DEFAULT FALSE, usage_limit INTEGER,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT uk_plan_feature_entitlement UNIQUE(plan_id,feature_key),
 CONSTRAINT ck_plan_feature_usage_limit CHECK(usage_limit IS NULL OR usage_limit >= 0)
);
INSERT INTO plan_feature_entitlements(id,plan_id,feature_key,enabled,usage_limit)
SELECT gen_random_uuid(),p.id,'FULL_ORDERING',CASE WHEN lower(p.name)='plus' THEN TRUE ELSE FALSE END,NULL FROM plans p
ON CONFLICT(plan_id,feature_key) DO NOTHING;
INSERT INTO plan_feature_entitlements(id,plan_id,feature_key,enabled,usage_limit)
SELECT gen_random_uuid(),p.id,'HOTEL_OPERATIONS',CASE WHEN lower(p.name)='plus' THEN TRUE ELSE FALSE END,NULL FROM plans p
ON CONFLICT(plan_id,feature_key) DO NOTHING;
INSERT INTO plan_feature_entitlements(id,plan_id,feature_key,enabled,usage_limit)
SELECT gen_random_uuid(),p.id,'APPOINTMENTS',CASE WHEN lower(p.name)='plus' THEN TRUE ELSE FALSE END,NULL FROM plans p
ON CONFLICT(plan_id,feature_key) DO NOTHING;
