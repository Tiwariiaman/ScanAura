ALTER TABLE catalog_variants
    ADD COLUMN IF NOT EXISTS original_price NUMERIC(10,2),
    ADD COLUMN IF NOT EXISTS offer_price NUMERIC(10,2);

-- Preserve the current single price as the original price for existing varieties.
UPDATE catalog_variants
SET original_price = price
WHERE original_price IS NULL;

ALTER TABLE catalog_variants
    ALTER COLUMN original_price SET NOT NULL;

ALTER TABLE catalog_variants
    ADD CONSTRAINT chk_catalog_variant_original_price_positive
        CHECK (original_price > 0),
    ADD CONSTRAINT chk_catalog_variant_offer_price_valid
        CHECK (offer_price IS NULL OR (offer_price > 0 AND offer_price <= original_price));
