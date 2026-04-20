package com.example.tmf620.catalog.persistence.repository;

import com.example.tmf620.catalog.persistence.entity.ProductSpecificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProductSpecificationRepository extends JpaRepository<ProductSpecificationEntity, UUID> {
}
