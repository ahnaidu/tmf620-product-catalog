package com.example.tmf620.catalog.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "category")
public class CategoryEntity extends AbstractCatalogEntity {

    @Column(name = "catalog_id", nullable = false)
    private UUID catalogId;

    @Column(name = "parent_category_id")
    private UUID parentCategoryId;

    @Column(name = "is_root", nullable = false)
    private Boolean isRoot = Boolean.FALSE;

    public UUID getCatalogId() {
        return catalogId;
    }

    public void setCatalogId(UUID catalogId) {
        this.catalogId = catalogId;
    }

    public UUID getParentCategoryId() {
        return parentCategoryId;
    }

    public void setParentCategoryId(UUID parentCategoryId) {
        this.parentCategoryId = parentCategoryId;
    }

    public Boolean getIsRoot() {
        return isRoot;
    }

    public void setIsRoot(Boolean root) {
        isRoot = root;
    }
}
