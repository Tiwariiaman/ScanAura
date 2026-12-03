CREATE TABLE online_payment_attempts (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    order_id UUID NOT NULL REFERENCES customer_orders(id) ON DELETE CASCADE,
    provider VARCHAR(30) NOT NULL,
    provider_payment_id VARCHAR(80) UNIQUE,
    provider_order_id VARCHAR(80),
    webhook_secret_snapshot_encrypted VARCHAR(1000) NOT NULL,
    checkout_url VARCHAR(1000),
    status VARCHAR(40) NOT NULL DEFAULT 'INITIATED',
    utr VARCHAR(40),
    gateway_event VARCHAR(40),
    gateway_delivery_id VARCHAR(100),
    review_note VARCHAR(500)
);
CREATE INDEX idx_online_payment_order ON online_payment_attempts(order_id, created_at DESC);
CREATE INDEX idx_online_payment_provider_id ON online_payment_attempts(provider_payment_id);

CREATE TABLE online_payment_webhook_receipts (
    id UUID PRIMARY KEY,
    delivery_id VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    provider_payment_id VARCHAR(80) NOT NULL,
    event_name VARCHAR(40) NOT NULL
);

CREATE TABLE business_upi_gateway_credentials (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    business_id UUID NOT NULL UNIQUE REFERENCES businesses(id) ON DELETE CASCADE,
    provider VARCHAR(30) NOT NULL,
    merchant_id VARCHAR(100) NOT NULL,
    merchant_api_key_encrypted VARCHAR(1000) NOT NULL,
    webhook_secret_encrypted VARCHAR(1000) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE
);
