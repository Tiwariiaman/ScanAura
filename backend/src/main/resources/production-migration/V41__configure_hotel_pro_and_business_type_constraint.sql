-- Configure the HOTEL-only annual plan and persist the HOTEL business type constraint.
-- Safe to run after V42; the upserts make this migration resilient to a manually-created plan.

ALTER TABLE plans ADD COLUMN IF NOT EXISTS business_type_scope VARCHAR(30);

INSERT INTO plans (
    id, name, monthly_price, half_yearly_price, yearly_price,
    trial_days, ai_import_limit, branded_qr, priority_support, active,
    business_type_scope, created_at, updated_at
)
SELECT gen_random_uuid(), 'Hotel Pro', 0.00, 0.00, 3999.00,
       0, 5, TRUE, TRUE, TRUE, 'HOTEL', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1 FROM plans WHERE LOWER(name) = 'hotel pro'
);

UPDATE plans
SET monthly_price = 0.00,
    half_yearly_price = 0.00,
    yearly_price = 3999.00,
    trial_days = 0,
    ai_import_limit = 5,
    branded_qr = TRUE,
    priority_support = TRUE,
    active = TRUE,
    business_type_scope = 'HOTEL',
    updated_at = CURRENT_TIMESTAMP
WHERE LOWER(name) = 'hotel pro';

INSERT INTO plan_feature_entitlements (
    id, plan_id, feature_key, enabled, usage_limit, created_at, updated_at
)
SELECT gen_random_uuid(), p.id, x.feature_key, x.enabled, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM plans p
CROSS JOIN (VALUES
    ('HOTEL_OPERATIONS', TRUE),
    ('FULL_ORDERING', TRUE),
    ('APPOINTMENTS', FALSE),
    ('QUEUE_MANAGEMENT', FALSE)
) AS x(feature_key, enabled)
WHERE LOWER(p.name) = 'hotel pro'
ON CONFLICT (plan_id, feature_key)
DO UPDATE SET enabled = EXCLUDED.enabled, updated_at = CURRENT_TIMESTAMP;

-- Include HOTEL in the business type check (the live database was previously repaired manually).
ALTER TABLE businesses DROP CONSTRAINT IF EXISTS businesses_business_type_check;
ALTER TABLE businesses ADD CONSTRAINT businesses_business_type_check
CHECK (business_type IN ('FOOD', 'HOTEL', 'RETAIL', 'ECOMMERCE', 'SERVICES', 'PERSONAL_BRAND', 'OTHER'));
