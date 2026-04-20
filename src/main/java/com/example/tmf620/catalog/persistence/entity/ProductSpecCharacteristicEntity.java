package com.example.tmf620.catalog.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "product_spec_characteristic")
public class ProductSpecCharacteristicEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_specification_id")
    private ProductSpecificationEntity productSpecification;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "value_type", nullable = false)
    private String valueType = "string";

    @Column(nullable = false)
    private Boolean configurable = Boolean.TRUE;

    @Column(name = "min_cardinality", nullable = false)
    private Integer minCardinality = 0;

    @Column(name = "max_cardinality")
    private Integer maxCardinality;

    @Column(name = "is_unique", nullable = false)
    private Boolean isUnique = Boolean.FALSE;

    @Column(name = "regex_pattern")
    private String regexPattern;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @jakarta.persistence.PrePersist
    public void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @jakarta.persistence.PreUpdate
    public void onUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public ProductSpecificationEntity getProductSpecification() {
        return productSpecification;
    }

    public void setProductSpecification(ProductSpecificationEntity productSpecification) {
        this.productSpecification = productSpecification;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
