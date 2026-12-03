-- Business-specific payment toggles. ONLINE is configured by default in the policy but
-- remains unavailable to checkout until a gateway adapter is selected and configured.
CREATE TABLE IF NOT EXISTS business_payment_options (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    business_id UUID NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
    fulfilment_type VARCHAR(30) NOT NULL,
    payment_method VARCHAR(30) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_business_payment_option UNIQUE (business_id, fulfilment_type, payment_method),
    CONSTRAINT ck_business_payment_method CHECK (payment_method IN ('CASH_ON_DELIVERY','PAY_AT_COUNTER','PAY_AT_PICKUP','PAY_AT_RECEPTION','ONLINE'))
);
CREATE INDEX IF NOT EXISTS idx_payment_options_business ON business_payment_options(business_id);
