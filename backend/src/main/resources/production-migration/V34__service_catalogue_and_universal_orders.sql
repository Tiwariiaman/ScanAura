CREATE TABLE service_offerings (
 id UUID PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL,
 business_id UUID NOT NULL REFERENCES businesses(id), category_id UUID REFERENCES categories(id),
 name VARCHAR(160) NOT NULL, description VARCHAR(1500), original_price NUMERIC(12,2), offer_price NUMERIC(12,2),
 duration_minutes INTEGER, image_url VARCHAR(1000), image_public_id VARCHAR(500),
 available BOOLEAN NOT NULL DEFAULT TRUE, active BOOLEAN NOT NULL DEFAULT TRUE, display_order INTEGER NOT NULL DEFAULT 0,
 CONSTRAINT chk_service_prices_non_negative CHECK ((original_price IS NULL OR original_price > 0) AND (offer_price IS NULL OR offer_price > 0)),
 CONSTRAINT chk_service_offer_le_original CHECK (original_price IS NULL OR offer_price IS NULL OR offer_price <= original_price),
 CONSTRAINT chk_service_duration_positive CHECK (duration_minutes IS NULL OR duration_minutes > 0)
);
CREATE INDEX idx_service_business_active ON service_offerings(business_id, active);

CREATE TABLE service_packages (
 id UUID PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL,
 business_id UUID NOT NULL REFERENCES businesses(id), name VARCHAR(160) NOT NULL, description VARCHAR(1500),
 original_price NUMERIC(12,2), offer_price NUMERIC(12,2), duration_minutes INTEGER, active BOOLEAN NOT NULL DEFAULT TRUE,
 CONSTRAINT chk_package_prices CHECK ((original_price IS NULL OR original_price > 0) AND (offer_price IS NULL OR offer_price > 0)),
 CONSTRAINT chk_package_offer_le_original CHECK (original_price IS NULL OR offer_price IS NULL OR offer_price <= original_price),
 CONSTRAINT chk_package_duration_positive CHECK (duration_minutes IS NULL OR duration_minutes > 0)
);
CREATE INDEX idx_service_package_business ON service_packages(business_id, active);
CREATE TABLE service_package_items (
 package_id UUID NOT NULL REFERENCES service_packages(id) ON DELETE CASCADE,
 service_id UUID NOT NULL REFERENCES service_offerings(id),
 PRIMARY KEY(package_id, service_id)
);

CREATE TABLE customer_orders (
 id UUID PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL,
 order_number VARCHAR(32) NOT NULL UNIQUE, business_id UUID NOT NULL REFERENCES businesses(id),
 customer_name VARCHAR(120) NOT NULL, customer_phone VARCHAR(24) NOT NULL, customer_email VARCHAR(180),
 fulfilment_type VARCHAR(30) NOT NULL, payment_method VARCHAR(30) NOT NULL, payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING', status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
 table_number VARCHAR(30), room_number VARCHAR(30), delivery_address VARCHAR(1000), customer_note VARCHAR(1000), cancellation_reason VARCHAR(500),
 subtotal NUMERIC(12,2) NOT NULL DEFAULT 0, additional_charges NUMERIC(12,2) NOT NULL DEFAULT 0, grand_total NUMERIC(12,2) NOT NULL DEFAULT 0
);
CREATE INDEX idx_order_business_created ON customer_orders(business_id, created_at DESC);
CREATE INDEX idx_order_customer_phone ON customer_orders(customer_phone);

CREATE TABLE customer_order_items (
 id UUID PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL,
 order_id UUID NOT NULL REFERENCES customer_orders(id) ON DELETE CASCADE,
 catalog_id UUID REFERENCES catalogs(id), service_id UUID REFERENCES service_offerings(id), service_package_id UUID REFERENCES service_packages(id),
 item_name_snapshot VARCHAR(180) NOT NULL, quantity INTEGER NOT NULL CHECK (quantity BETWEEN 1 AND 99),
 unit_price NUMERIC(12,2) NOT NULL CHECK (unit_price > 0), line_total NUMERIC(12,2) NOT NULL CHECK (line_total > 0), item_note VARCHAR(500),
 CONSTRAINT chk_order_item_single_source CHECK (num_nonnulls(catalog_id, service_id, service_package_id) = 1)
);
CREATE INDEX idx_order_item_order ON customer_order_items(order_id);

CREATE TABLE order_status_history (
 id UUID PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL,
 order_id UUID NOT NULL REFERENCES customer_orders(id) ON DELETE CASCADE,
 status VARCHAR(30) NOT NULL, changed_by VARCHAR(120), note VARCHAR(500)
);
CREATE INDEX idx_order_history_order_created ON order_status_history(order_id, created_at);
