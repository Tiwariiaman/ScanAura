CREATE TABLE IF NOT EXISTS catalog_variants (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    catalog_id UUID NOT NULL REFERENCES catalogs(id) ON DELETE CASCADE,
    name VARCHAR(80) NOT NULL,
    price NUMERIC(10,2) NOT NULL CHECK (price > 0),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    display_order INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_catalog_variants_catalog_order
    ON catalog_variants(catalog_id, display_order, name);
ALTER TABLE customer_order_items
    ADD COLUMN IF NOT EXISTS catalog_variant_id UUID REFERENCES catalog_variants(id),
    ADD COLUMN IF NOT EXISTS variant_name_snapshot VARCHAR(80);
