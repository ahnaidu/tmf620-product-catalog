package com.example.tmf620.catalog.service;

import com.example.tmf620.catalog.model.Catalog;
import com.example.tmf620.catalog.model.Category;
import com.example.tmf620.catalog.model.EventSubscription;
import com.example.tmf620.catalog.model.EventSubscriptionInput;
import com.example.tmf620.catalog.model.ProductOffering;
import com.example.tmf620.catalog.model.ProductOfferingPrice;
import com.example.tmf620.catalog.model.ProductSpecification;

import java.util.List;
import java.util.Map;

public interface CatalogService {
    List<Catalog> listCatalogs();

    Catalog getCatalog(String id);

    Catalog createCatalog(Catalog payload);

    Catalog patchCatalog(String id, Map<String, Object> patch);

    List<Category> listCategories();

    Category getCategory(String id);

    Category createCategory(Category payload);

    Category patchCategory(String id, Map<String, Object> patch);

    List<ProductSpecification> listProductSpecifications();

    ProductSpecification getProductSpecification(String id);

    ProductSpecification createProductSpecification(ProductSpecification payload);

    ProductSpecification patchProductSpecification(String id, Map<String, Object> patch);

    List<ProductOffering> listProductOfferings();

    ProductOffering getProductOffering(String id);

    ProductOffering createProductOffering(ProductOffering payload);

    ProductOffering patchProductOffering(String id, Map<String, Object> patch);

    List<ProductOfferingPrice> listProductOfferingPrices();

    ProductOfferingPrice getProductOfferingPrice(String id);

    ProductOfferingPrice createProductOfferingPrice(ProductOfferingPrice payload);

    ProductOfferingPrice patchProductOfferingPrice(String id, Map<String, Object> patch);

    EventSubscription registerSubscription(EventSubscriptionInput input);

    void removeSubscription(String id);
}
