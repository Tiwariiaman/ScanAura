-- Phase 13: immutable business-type policy, plan scoping and queue tracking.
ALTER TABLE plans ADD COLUMN IF NOT EXISTS business_type_scope VARCHAR(30);

-- Shared plans remain unscoped. Hotel Pro is a HOTEL-only annual plan.
INSERT INTO plans (id, name, monthly_price, half_yearly_price, yearly_price, trial_days, ai_import_limit, branded_qr, priority_support, active, business_type_scope, created_at, updated_at)
SELECT gen_random_uuid(), 'Hotel Pro', 0.00, 0.00, 0.00, 0, 5, TRUE, TRUE, TRUE, 'HOTEL', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM plans WHERE lower(name) = 'hotel pro');

-- Feature entitlements: Basic remains WhatsApp-first; Plus unlocks in-app operations.
INSERT INTO plan_feature_entitlements(id, plan_id, feature_key, enabled, usage_limit, created_at, updated_at)
SELECT gen_random_uuid(), p.id, x.feature_key, x.enabled, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM plans p CROSS JOIN (VALUES
 ('FULL_ORDERING', TRUE), ('APPOINTMENTS', TRUE), ('QUEUE_MANAGEMENT', TRUE), ('HOTEL_OPERATIONS', FALSE)
) AS x(feature_key, enabled)
WHERE lower(p.name) = 'plus'
ON CONFLICT (plan_id, feature_key) DO UPDATE SET enabled = EXCLUDED.enabled;

INSERT INTO plan_feature_entitlements(id, plan_id, feature_key, enabled, usage_limit, created_at, updated_at)
SELECT gen_random_uuid(), p.id, x.feature_key, x.enabled, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM plans p CROSS JOIN (VALUES
 ('FULL_ORDERING', FALSE), ('APPOINTMENTS', FALSE), ('QUEUE_MANAGEMENT', FALSE), ('HOTEL_OPERATIONS', FALSE)
) AS x(feature_key, enabled)
WHERE lower(p.name) = 'basic'
ON CONFLICT (plan_id, feature_key) DO UPDATE SET enabled = EXCLUDED.enabled;

-- Hotel Pro is active but cannot be purchased/granted until its actual annual price is configured.
UPDATE plans SET business_type_scope = 'HOTEL' WHERE lower(name) = 'hotel pro';
INSERT INTO plan_feature_entitlements(id, plan_id, feature_key, enabled, usage_limit, created_at, updated_at)
SELECT gen_random_uuid(), p.id, x.feature_key, x.enabled, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM plans p CROSS JOIN (VALUES ('HOTEL_OPERATIONS', TRUE), ('FULL_ORDERING', TRUE), ('APPOINTMENTS', FALSE), ('QUEUE_MANAGEMENT', FALSE)) AS x(feature_key, enabled)
WHERE lower(p.name) = 'hotel pro'
ON CONFLICT (plan_id, feature_key) DO UPDATE SET enabled = EXCLUDED.enabled;

-- The queue UUID is the opaque customer tracking reference.
ALTER TABLE business_queue_tokens ADD COLUMN IF NOT EXISTS tracking_code VARCHAR(40);
UPDATE business_queue_tokens SET tracking_code = 'Q-' || upper(substr(replace(id::text, '-', ''), 1, 12)) WHERE tracking_code IS NULL;
ALTER TABLE business_queue_tokens ALTER COLUMN tracking_code SET NOT NULL;
CREATE UNIQUE INDEX IF NOT EXISTS uq_queue_tracking_code ON business_queue_tokens(tracking_code);
