package com.example.tmf620.catalog.persistence.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "product_specification")
public class ProductSpecificationEntity extends AbstractCatalogEntity {

    @OneToMany(mappedBy = "productSpecification", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ProductSpecCharacteristicEntity> characteristics = new ArrayList<>();

    public List<ProductSpecCharacteristicEntity> getCharacteristics() {
        return characteristics;
    }

    public void setCharacteristics(List<ProductSpecCharacteristicEntity> characteristics) {
        this.characteristics = characteristics;
    }
}
