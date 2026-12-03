-- Phase 1: separate list/original price from the customer-facing offer price.
-- Existing values are preserved as original prices. The legacy `price` column
-- remains in place and is synchronized by the application for old clients.
ALTER TABLE catalogs
    ADD COLUMN IF NOT EXISTS original_price NUMERIC(10,2),
    ADD COLUMN IF NOT EXISTS offer_price NUMERIC(10,2);

UPDATE catalogs
SET original_price = price
WHERE original_price IS NULL AND price IS NOT NULL;

ALTER TABLE catalogs
    ADD CONSTRAINT catalogs_offer_price_positive_chk
        CHECK (offer_price IS NULL OR offer_price > 0),
    ADD CONSTRAINT catalogs_offer_not_above_original_chk
        CHECK (offer_price IS NULL OR (original_price IS NOT NULL AND offer_price <= original_price));
