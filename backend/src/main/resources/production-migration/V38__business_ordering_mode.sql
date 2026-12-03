-- Ordering mode: each business uses exactly one customer order submission workflow.
ALTER TABLE businesses
    ADD COLUMN IF NOT EXISTS ordering_mode VARCHAR(20) NOT NULL DEFAULT 'WHATSAPP';

UPDATE businesses
SET ordering_mode = 'WHATSAPP'
WHERE ordering_mode IS NULL OR ordering_mode NOT IN ('WHATSAPP', 'FULL_ORDERING');
