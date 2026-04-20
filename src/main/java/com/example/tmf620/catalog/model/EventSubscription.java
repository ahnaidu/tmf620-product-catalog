package com.example.tmf620.catalog.model;

public class EventSubscription extends EventSubscriptionInput {
    private String id;
    private String href;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getHref() {
        return href;
    }

    public void setHref(String href) {
        this.href = href;
    }
}
