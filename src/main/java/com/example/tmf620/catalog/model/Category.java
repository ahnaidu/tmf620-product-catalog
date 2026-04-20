package com.example.tmf620.catalog.model;

public class Category extends BaseEntity {
    private String parentId;
    private Boolean isRoot;

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public Boolean getIsRoot() {
        return isRoot;
    }

    public void setIsRoot(Boolean root) {
        isRoot = root;
    }
}
