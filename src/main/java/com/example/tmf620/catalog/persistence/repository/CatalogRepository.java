package com.example.tmf620.catalog.persistence.repository;

import com.example.tmf620.catalog.persistence.entity.CatalogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CatalogRepository extends JpaRepository<CatalogEntity, UUID> {
}
