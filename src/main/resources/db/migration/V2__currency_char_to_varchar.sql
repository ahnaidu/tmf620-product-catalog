-- Align currency column type with JPA String mapping.
ALTER TABLE product_offering_price
    ALTER COLUMN currency TYPE VARCHAR(3);
