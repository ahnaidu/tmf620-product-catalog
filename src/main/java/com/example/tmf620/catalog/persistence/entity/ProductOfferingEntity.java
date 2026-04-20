package com.example.tmf620.catalog.persistence.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "product_offering")
public class ProductOfferingEntity extends AbstractCatalogEntity {

    @Column(name = "is_bundle", nullable = false)
    private Boolean isBundle = Boolean.FALSE;

    @Column(name = "product_specification_id", nullable = false)
    private UUID productSpecificationId;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "product_offering_category", joinColumns = @JoinColumn(name = "product_offering_id"))
    @Column(name = "category_id")
    private Set<UUID> categoryIds = new HashSet<>();

    public Boolean getIsBundle() {
        return isBundle;
    }

    public void setIsBundle(Boolean bundle) {
        isBundle = bundle;
    }

    public UUID getProductSpecificationId() {
        return productSpecificationId;
    }

    public void setProductSpecificationId(UUID productSpecificationId) {
        this.productSpecificationId = productSpecificationId;
    }

    public Set<UUID> getCategoryIds() {
        return categoryIds;
    }

    public void setCategoryIds(Set<UUID> categoryIds) {
        this.categoryIds = categoryIds;
    }
}
