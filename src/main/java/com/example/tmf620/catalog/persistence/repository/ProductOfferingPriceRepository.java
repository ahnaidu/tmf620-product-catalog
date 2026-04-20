package com.example.tmf620.catalog.persistence.repository;

import com.example.tmf620.catalog.persistence.entity.ProductOfferingPriceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProductOfferingPriceRepository extends JpaRepository<ProductOfferingPriceEntity, UUID> {
}
