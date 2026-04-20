# Product Catalog Database Design (TMF620)

This schema provides a relational foundation for TMF620 Product Catalog Management.

## Core tables
- catalog
- category
- product_specification
- product_spec_characteristic
- product_spec_char_value
- product_offering
- product_offering_price

## Mapping tables
- product_offering_category
- product_offering_channel
- product_offering_market_segment
- product_offering_relationship

## Supporting tables
- event_subscription
- catalog_audit_log

## Lifecycle governance
- lifecycle_status enum is shared across core entities.
- Trigger validation enforces:
  - ProductOffering Active only when ProductSpecification is Active.
  - ProductOfferingPrice Active only when ProductOffering is Active.

## Key design choices
- business_id + version unique constraints support versioned entities.
- valid_for_start and valid_for_end support effective-date windows.
- relationship_type enum models bundle and commercial relationships.
- audit table stores change summary in JSONB for traceability.

## Apply schema
Run from project root:

psql -d your_db -f database/schema.sql

## Next integration step for Spring Boot
- Add JPA entities and repositories for:
  - product_specification
  - product_offering
  - product_offering_price
- Replace in-memory service with repository-backed service.
