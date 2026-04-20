package com.example.tmf620.catalog.model;

import java.util.ArrayList;
import java.util.List;

public class ProductOffering extends BaseEntity {
    private Boolean isBundle;
    private String productSpecificationId;
    private List<String> categoryIds = new ArrayList<>();

    public Boolean getIsBundle() {
        return isBundle;
    }

    public void setIsBundle(Boolean bundle) {
        isBundle = bundle;
    }

    public String getProductSpecificationId() {
        return productSpecificationId;
    }

    public void setProductSpecificationId(String productSpecificationId) {
        this.productSpecificationId = productSpecificationId;
    }

    public List<String> getCategoryIds() {
        return categoryIds;
    }

    public void setCategoryIds(List<String> categoryIds) {
        this.categoryIds = categoryIds;
    }
}
