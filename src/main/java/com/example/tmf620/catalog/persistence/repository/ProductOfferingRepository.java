package com.example.tmf620.catalog.persistence.repository;

import com.example.tmf620.catalog.persistence.entity.ProductOfferingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProductOfferingRepository extends JpaRepository<ProductOfferingEntity, UUID> {
}
