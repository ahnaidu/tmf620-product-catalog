package com.example.tmf620.catalog.service;

import com.example.tmf620.catalog.model.BaseEntity;
import com.example.tmf620.catalog.model.Catalog;
import com.example.tmf620.catalog.model.Category;
import com.example.tmf620.catalog.model.EventSubscription;
import com.example.tmf620.catalog.model.EventSubscriptionInput;
import com.example.tmf620.catalog.model.LifecycleStatus;
import com.example.tmf620.catalog.model.ProductOffering;
import com.example.tmf620.catalog.model.ProductOfferingPrice;
import com.example.tmf620.catalog.model.ProductSpecification;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Profile("inmemory")
public class CatalogStoreService implements CatalogService {

    private final Map<String, Catalog> catalogs = new LinkedHashMap<>();
    private final Map<String, Category> categories = new LinkedHashMap<>();
    private final Map<String, ProductSpecification> productSpecifications = new LinkedHashMap<>();
    private final Map<String, ProductOffering> productOfferings = new LinkedHashMap<>();
    private final Map<String, ProductOfferingPrice> productOfferingPrices = new LinkedHashMap<>();
    private final Map<String, EventSubscription> subscriptions = new LinkedHashMap<>();

    private final ObjectMapper objectMapper;

    public CatalogStoreService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        seedData();
    }

    public List<Catalog> listCatalogs() {
        return new ArrayList<>(catalogs.values());
    }

    public Catalog getCatalog(String id) {
        return getById(catalogs, id, "Catalog");
    }

    public Catalog createCatalog(Catalog payload) {
        return createEntity(payload, catalogs, "catalog");
    }

    public Catalog patchCatalog(String id, Map<String, Object> patch) {
        Catalog existing = getCatalog(id);
        applyPatch(existing, patch);
        touchEntity(existing, "catalog");
        return existing;
    }

    public List<Category> listCategories() {
        return new ArrayList<>(categories.values());
    }

    public Category getCategory(String id) {
        return getById(categories, id, "Category");
    }

    public Category createCategory(Category payload) {
        return createEntity(payload, categories, "category");
    }

    public Category patchCategory(String id, Map<String, Object> patch) {
        Category existing = getCategory(id);
        applyPatch(existing, patch);
        touchEntity(existing, "category");
        return existing;
    }

    public List<ProductSpecification> listProductSpecifications() {
        return new ArrayList<>(productSpecifications.values());
    }

    public ProductSpecification getProductSpecification(String id) {
        return getById(productSpecifications, id, "ProductSpecification");
    }

    public ProductSpecification createProductSpecification(ProductSpecification payload) {
        return createEntity(payload, productSpecifications, "productSpecification");
    }

    public ProductSpecification patchProductSpecification(String id, Map<String, Object> patch) {
        ProductSpecification existing = getProductSpecification(id);
        applyPatch(existing, patch);
        touchEntity(existing, "productSpecification");
        return existing;
    }

    public List<ProductOffering> listProductOfferings() {
        return new ArrayList<>(productOfferings.values());
    }

    public ProductOffering getProductOffering(String id) {
        return getById(productOfferings, id, "ProductOffering");
    }

    public ProductOffering createProductOffering(ProductOffering payload) {
        if (payload.getProductSpecificationId() != null && !productSpecifications.containsKey(payload.getProductSpecificationId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown productSpecificationId");
        }
        return createEntity(payload, productOfferings, "productOffering");
    }

    public ProductOffering patchProductOffering(String id, Map<String, Object> patch) {
        ProductOffering existing = getProductOffering(id);
        applyPatch(existing, patch);
        touchEntity(existing, "productOffering");
        return existing;
    }

    public List<ProductOfferingPrice> listProductOfferingPrices() {
        return new ArrayList<>(productOfferingPrices.values());
    }

    public ProductOfferingPrice getProductOfferingPrice(String id) {
        return getById(productOfferingPrices, id, "ProductOfferingPrice");
    }

    public ProductOfferingPrice createProductOfferingPrice(ProductOfferingPrice payload) {
        return createEntity(payload, productOfferingPrices, "productOfferingPrice");
    }

    public ProductOfferingPrice patchProductOfferingPrice(String id, Map<String, Object> patch) {
        ProductOfferingPrice existing = getProductOfferingPrice(id);
        applyPatch(existing, patch);
        touchEntity(existing, "productOfferingPrice");
        return existing;
    }

    public EventSubscription registerSubscription(EventSubscriptionInput input) {
        EventSubscription sub = new EventSubscription();
        sub.setId(UUID.randomUUID().toString());
        sub.setCallback(input.getCallback());
        sub.setQuery(input.getQuery());
        sub.setHref("/tmf-api/productCatalogManagement/v4/hub?id=" + sub.getId());
        subscriptions.put(sub.getId(), sub);
        return sub;
    }

    public void removeSubscription(String id) {
        subscriptions.remove(id);
    }

    private <T extends BaseEntity> T createEntity(T payload, Map<String, T> store, String resourcePath) {
        requireName(payload);
        if (payload.getId() == null || payload.getId().isBlank()) {
            payload.setId(UUID.randomUUID().toString());
        }
        touchEntity(payload, resourcePath);
        if (payload.getLifecycleStatus() == null) {
            payload.setLifecycleStatus(LifecycleStatus.InDesign);
        }
        store.put(payload.getId(), payload);
        return payload;
    }

    private <T> T getById(Map<String, T> store, String id, String type) {
        T value = store.get(id);
        if (value == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, type + " not found for id " + id);
        }
        return value;
    }

    private void requireName(BaseEntity payload) {
        if (payload.getName() == null || payload.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name is required");
        }
    }

    private void touchEntity(BaseEntity payload, String resourcePath) {
        payload.setHref("/tmf-api/productCatalogManagement/v4/" + resourcePath + "/" + payload.getId());
        payload.setLastUpdate(OffsetDateTime.now().toString());
    }

    private void applyPatch(BaseEntity existing, Map<String, Object> patch) {
        Map<String, Object> safePatch = new LinkedHashMap<>(patch);
        safePatch.remove("id");
        safePatch.remove("href");
        safePatch.remove("lastUpdate");
        try {
            objectMapper.updateValue(existing, safePatch);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid patch payload", ex);
        }
    }

    private void seedData() {
        ProductSpecification spec = new ProductSpecification();
        spec.setName("Postpaid 5G Connectivity");
        spec.setDescription("Core connectivity specification");
        spec.setVersion("1.0");
        spec.setLifecycleStatus(LifecycleStatus.Active);
        spec.getCharacteristics().add("DataQuotaGB");
        spec.getCharacteristics().add("VoiceMinutes");
        createProductSpecification(spec);

        ProductOffering offering = new ProductOffering();
        offering.setName("5G Plan 199");
        offering.setDescription("Retail monthly plan");
        offering.setVersion("1.0");
        offering.setLifecycleStatus(LifecycleStatus.Active);
        offering.setIsBundle(false);
        offering.setProductSpecificationId(spec.getId());
        createProductOffering(offering);

        ProductOfferingPrice price = new ProductOfferingPrice();
        price.setName("Monthly Recurring Charge");
        price.setPriceType("recurring");
        price.setAmount(java.math.BigDecimal.valueOf(199));
        price.setCurrency("INR");
        price.setRecurringChargePeriodType("month");
        price.setRecurringChargePeriodLength(1);
        price.setLifecycleStatus(LifecycleStatus.Active);
        createProductOfferingPrice(price);
    }
}
