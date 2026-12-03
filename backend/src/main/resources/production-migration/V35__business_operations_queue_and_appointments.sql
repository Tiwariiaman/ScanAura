-- Phase 5-7: order dashboard support, shared walk-in queue and appointment booking.
CREATE TABLE IF NOT EXISTS business_queue_counters (
  business_id UUID NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
  operating_date DATE NOT NULL,
  last_token INTEGER NOT NULL CHECK (last_token >= 0),
  PRIMARY KEY (business_id, operating_date)
);
CREATE TABLE IF NOT EXISTS business_queue_tokens (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  business_id UUID NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
  operating_date DATE NOT NULL,
  token_number INTEGER NOT NULL CHECK (token_number > 0),
  customer_name VARCHAR(120) NOT NULL,
  customer_phone VARCHAR(24) NOT NULL,
  service_label VARCHAR(160),
  customer_note VARCHAR(500),
  status VARCHAR(20) NOT NULL DEFAULT 'WAITING',
  called_at TIMESTAMP,
  serving_at TIMESTAMP,
  completed_at TIMESTAMP,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_queue_business_day_token UNIQUE (business_id, operating_date, token_number),
  CONSTRAINT ck_queue_status CHECK (status IN ('WAITING','CALLED','SERVING','COMPLETED','SKIPPED','CANCELLED'))
);
CREATE INDEX IF NOT EXISTS idx_queue_business_date_status ON business_queue_tokens(business_id, operating_date, status);
CREATE UNIQUE INDEX IF NOT EXISTS uq_queue_one_serving_per_day ON business_queue_tokens(business_id, operating_date) WHERE status = 'SERVING';
CREATE TABLE IF NOT EXISTS appointment_settings (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  business_id UUID NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
  day_of_week INTEGER NOT NULL CHECK (day_of_week BETWEEN 1 AND 7),
  enabled BOOLEAN NOT NULL DEFAULT FALSE,
  open_time TIME,
  close_time TIME,
  break_start TIME,
  break_end TIME,
  slot_duration_minutes INTEGER NOT NULL DEFAULT 30 CHECK (slot_duration_minutes BETWEEN 5 AND 240),
  max_per_slot INTEGER NOT NULL DEFAULT 1 CHECK (max_per_slot BETWEEN 1 AND 50),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_appointment_business_day UNIQUE (business_id, day_of_week)
);
CREATE TABLE IF NOT EXISTS appointments (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  business_id UUID NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
  service_id UUID NOT NULL REFERENCES service_offerings(id),
  customer_name VARCHAR(120) NOT NULL,
  customer_phone VARCHAR(24) NOT NULL,
  customer_email VARCHAR(180),
  appointment_date DATE NOT NULL,
  start_at TIMESTAMP NOT NULL,
  end_at TIMESTAMP NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  customer_note VARCHAR(800),
  owner_note VARCHAR(800),
  reschedule_reason VARCHAR(500),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT ck_appointment_status CHECK (status IN ('PENDING','APPROVED','REJECTED','RESCHEDULED','COMPLETED','CANCELLED','NO_SHOW')),
  CONSTRAINT ck_appointment_time CHECK (end_at > start_at)
);
CREATE INDEX IF NOT EXISTS idx_appointment_business_start ON appointments(business_id, start_at);
CREATE INDEX IF NOT EXISTS idx_appointment_customer_phone ON appointments(customer_phone);
