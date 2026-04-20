-- TMF620 Product Catalog relational schema (PostgreSQL 15+)
-- Focus: catalog structure, specification, offering, pricing, lifecycle, and auditability.

CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS catalog (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    business_id VARCHAR(100) NOT NULL,
    version VARCHAR(30) NOT NULL DEFAULT '1.0',
    name VARCHAR(255) NOT NULL,
    description TEXT,
    lifecycle_status VARCHAR(20) NOT NULL DEFAULT 'InDesign',
    valid_for_start TIMESTAMPTZ,
    valid_for_end TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_catalog_business_version UNIQUE (business_id, version),
    CONSTRAINT ck_catalog_valid_for CHECK (valid_for_end IS NULL OR valid_for_start IS NULL OR valid_for_end >= valid_for_start)
);

CREATE TABLE IF NOT EXISTS category (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    business_id VARCHAR(100) NOT NULL,
    version VARCHAR(30) NOT NULL DEFAULT '1.0',
    catalog_id UUID NOT NULL REFERENCES catalog(id) ON DELETE CASCADE,
    parent_category_id UUID REFERENCES category(id) ON DELETE SET NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    is_root BOOLEAN NOT NULL DEFAULT FALSE,
    lifecycle_status VARCHAR(20) NOT NULL DEFAULT 'InDesign',
    valid_for_start TIMESTAMPTZ,
    valid_for_end TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_category_business_version UNIQUE (business_id, version),
    CONSTRAINT ck_category_valid_for CHECK (valid_for_end IS NULL OR valid_for_start IS NULL OR valid_for_end >= valid_for_start)
);

CREATE TABLE IF NOT EXISTS product_specification (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    business_id VARCHAR(100) NOT NULL,
    version VARCHAR(30) NOT NULL DEFAULT '1.0',
    name VARCHAR(255) NOT NULL,
    description TEXT,
    lifecycle_status VARCHAR(20) NOT NULL DEFAULT 'InDesign',
    valid_for_start TIMESTAMPTZ,
    valid_for_end TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_spec_business_version UNIQUE (business_id, version),
    CONSTRAINT ck_spec_valid_for CHECK (valid_for_end IS NULL OR valid_for_start IS NULL OR valid_for_end >= valid_for_start)
);

CREATE TABLE IF NOT EXISTS product_spec_characteristic (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_specification_id UUID NOT NULL REFERENCES product_specification(id) ON DELETE CASCADE,
    name VARCHAR(120) NOT NULL,
    description TEXT,
    value_type VARCHAR(60) NOT NULL,
    configurable BOOLEAN NOT NULL DEFAULT TRUE,
    min_cardinality INTEGER NOT NULL DEFAULT 0,
    max_cardinality INTEGER,
    is_unique BOOLEAN NOT NULL DEFAULT FALSE,
    regex_pattern VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_spec_characteristic_name UNIQUE (product_specification_id, name),
    CONSTRAINT ck_cardinality CHECK (max_cardinality IS NULL OR max_cardinality >= min_cardinality)
);

CREATE TABLE IF NOT EXISTS product_spec_char_value (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    characteristic_id UUID NOT NULL REFERENCES product_spec_characteristic(id) ON DELETE CASCADE,
    value_text TEXT,
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    value_from NUMERIC(14,4),
    value_to NUMERIC(14,4),
    unit_of_measure VARCHAR(40),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_value_range CHECK (value_to IS NULL OR value_from IS NULL OR value_to >= value_from)
);

CREATE TABLE IF NOT EXISTS product_offering (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    business_id VARCHAR(100) NOT NULL,
    version VARCHAR(30) NOT NULL DEFAULT '1.0',
    product_specification_id UUID NOT NULL REFERENCES product_specification(id),
    name VARCHAR(255) NOT NULL,
    description TEXT,
    is_bundle BOOLEAN NOT NULL DEFAULT FALSE,
    lifecycle_status VARCHAR(20) NOT NULL DEFAULT 'InDesign',
    valid_for_start TIMESTAMPTZ,
    valid_for_end TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_offering_business_version UNIQUE (business_id, version),
    CONSTRAINT ck_offering_valid_for CHECK (valid_for_end IS NULL OR valid_for_start IS NULL OR valid_for_end >= valid_for_start)
);

CREATE TABLE IF NOT EXISTS product_offering_category (
    product_offering_id UUID NOT NULL REFERENCES product_offering(id) ON DELETE CASCADE,
    category_id UUID NOT NULL REFERENCES category(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (product_offering_id, category_id)
);

CREATE TABLE IF NOT EXISTS product_offering_relationship (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    from_product_offering_id UUID NOT NULL REFERENCES product_offering(id) ON DELETE CASCADE,
    to_product_offering_id UUID NOT NULL REFERENCES product_offering(id) ON DELETE CASCADE,
    relationship_type VARCHAR(20) NOT NULL,
    valid_for_start TIMESTAMPTZ,
    valid_for_end TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_offering_rel_self CHECK (from_product_offering_id <> to_product_offering_id),
    CONSTRAINT ck_offering_rel_valid_for CHECK (valid_for_end IS NULL OR valid_for_start IS NULL OR valid_for_end >= valid_for_start),
    CONSTRAINT uq_offering_rel UNIQUE (from_product_offering_id, to_product_offering_id, relationship_type)
);

CREATE TABLE IF NOT EXISTS product_offering_price (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    business_id VARCHAR(100) NOT NULL,
    version VARCHAR(30) NOT NULL DEFAULT '1.0',
    product_offering_id UUID NOT NULL REFERENCES product_offering(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    lifecycle_status VARCHAR(20) NOT NULL DEFAULT 'InDesign',
    price_type VARCHAR(20) NOT NULL,
    amount NUMERIC(14,2) NOT NULL,
    currency CHAR(3) NOT NULL,
    recurring_charge_period_type VARCHAR(20),
    recurring_charge_period_length INTEGER,
    unit_of_measure VARCHAR(40),
    valid_for_start TIMESTAMPTZ,
    valid_for_end TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_price_business_version UNIQUE (business_id, version),
    CONSTRAINT ck_price_positive CHECK (amount >= 0),
    CONSTRAINT ck_price_period_len CHECK (recurring_charge_period_length IS NULL OR recurring_charge_period_length > 0),
    CONSTRAINT ck_price_valid_for CHECK (valid_for_end IS NULL OR valid_for_start IS NULL OR valid_for_end >= valid_for_start)
);

CREATE TABLE IF NOT EXISTS product_offering_channel (
    product_offering_id UUID NOT NULL REFERENCES product_offering(id) ON DELETE CASCADE,
    channel_code VARCHAR(60) NOT NULL,
    PRIMARY KEY (product_offering_id, channel_code)
);

CREATE TABLE IF NOT EXISTS product_offering_market_segment (
    product_offering_id UUID NOT NULL REFERENCES product_offering(id) ON DELETE CASCADE,
    market_segment_code VARCHAR(60) NOT NULL,
    PRIMARY KEY (product_offering_id, market_segment_code)
);

CREATE TABLE IF NOT EXISTS event_subscription (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    callback_url TEXT NOT NULL,
    query_filter TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS catalog_audit_log (
    id BIGSERIAL PRIMARY KEY,
    aggregate_type VARCHAR(50) NOT NULL,
    aggregate_id UUID NOT NULL,
    operation VARCHAR(20) NOT NULL,
    actor VARCHAR(120),
    change_summary JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Indexes for API filtering and query performance.
CREATE INDEX IF NOT EXISTS ix_catalog_lifecycle ON catalog(lifecycle_status);
CREATE INDEX IF NOT EXISTS ix_category_catalog ON category(catalog_id);
CREATE INDEX IF NOT EXISTS ix_category_parent ON category(parent_category_id);
CREATE INDEX IF NOT EXISTS ix_spec_lifecycle ON product_specification(lifecycle_status);
CREATE INDEX IF NOT EXISTS ix_offering_spec ON product_offering(product_specification_id);
CREATE INDEX IF NOT EXISTS ix_offering_lifecycle ON product_offering(lifecycle_status);
CREATE INDEX IF NOT EXISTS ix_offering_valid_window ON product_offering(valid_for_start, valid_for_end);
CREATE INDEX IF NOT EXISTS ix_price_offering ON product_offering_price(product_offering_id);
CREATE INDEX IF NOT EXISTS ix_price_type ON product_offering_price(price_type);
CREATE INDEX IF NOT EXISTS ix_price_valid_window ON product_offering_price(valid_for_start, valid_for_end);
CREATE INDEX IF NOT EXISTS ix_audit_aggregate ON catalog_audit_log(aggregate_type, aggregate_id, created_at DESC);

-- Optional lifecycle consistency trigger for Product Offering.
CREATE OR REPLACE FUNCTION validate_offering_activation()
RETURNS TRIGGER AS $$
DECLARE
    spec_status VARCHAR(20);
BEGIN
    IF NEW.lifecycle_status = 'Active' THEN
        SELECT lifecycle_status INTO spec_status
        FROM product_specification
        WHERE id = NEW.product_specification_id;

        IF spec_status IS DISTINCT FROM 'Active' THEN
            RAISE EXCEPTION 'ProductOffering can be Active only when ProductSpecification is Active';
        END IF;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_validate_offering_activation ON product_offering;
CREATE TRIGGER trg_validate_offering_activation
BEFORE INSERT OR UPDATE ON product_offering
FOR EACH ROW EXECUTE FUNCTION validate_offering_activation();

-- Optional lifecycle consistency trigger for Product Offering Price.
CREATE OR REPLACE FUNCTION validate_price_activation()
RETURNS TRIGGER AS $$
DECLARE
    offering_status VARCHAR(20);
BEGIN
    IF NEW.lifecycle_status = 'Active' THEN
        SELECT lifecycle_status INTO offering_status
        FROM product_offering
        WHERE id = NEW.product_offering_id;

        IF offering_status IS DISTINCT FROM 'Active' THEN
            RAISE EXCEPTION 'ProductOfferingPrice can be Active only when ProductOffering is Active';
        END IF;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_validate_price_activation ON product_offering_price;
CREATE TRIGGER trg_validate_price_activation
BEFORE INSERT OR UPDATE ON product_offering_price
FOR EACH ROW EXECUTE FUNCTION validate_price_activation();
