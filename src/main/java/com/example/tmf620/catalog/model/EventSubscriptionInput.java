package com.example.tmf620.catalog.model;

import jakarta.validation.constraints.NotBlank;

public class EventSubscriptionInput {
    @NotBlank
    private String callback;
    private String query;

    public String getCallback() {
        return callback;
    }

    public void setCallback(String callback) {
        this.callback = callback;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }
}
