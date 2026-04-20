package com.example.tmf620.catalog.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "product_offering_price")
public class ProductOfferingPriceEntity extends AbstractCatalogEntity {

    @Column(name = "product_offering_id", nullable = false)
    private UUID productOfferingId;

    @Column(name = "price_type", nullable = false)
    private String priceType;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "recurring_charge_period_type")
    private String recurringChargePeriodType;

    @Column(name = "recurring_charge_period_length")
    private Integer recurringChargePeriodLength;

    public UUID getProductOfferingId() {
        return productOfferingId;
    }

    public void setProductOfferingId(UUID productOfferingId) {
        this.productOfferingId = productOfferingId;
    }

    public String getPriceType() {
        return priceType;
    }

    public void setPriceType(String priceType) {
        this.priceType = priceType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getRecurringChargePeriodType() {
        return recurringChargePeriodType;
    }

    public void setRecurringChargePeriodType(String recurringChargePeriodType) {
        this.recurringChargePeriodType = recurringChargePeriodType;
    }

    public Integer getRecurringChargePeriodLength() {
        return recurringChargePeriodLength;
    }

    public void setRecurringChargePeriodLength(Integer recurringChargePeriodLength) {
        this.recurringChargePeriodLength = recurringChargePeriodLength;
    }
}
