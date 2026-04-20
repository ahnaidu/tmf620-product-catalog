package com.example.tmf620.catalog.model;

import java.util.ArrayList;
import java.util.List;

public class ProductSpecification extends BaseEntity {
    private List<String> characteristics = new ArrayList<>();

    public List<String> getCharacteristics() {
        return characteristics;
    }

    public void setCharacteristics(List<String> characteristics) {
        this.characteristics = characteristics;
    }
}
