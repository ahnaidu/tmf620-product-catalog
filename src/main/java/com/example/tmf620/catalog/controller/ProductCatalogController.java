package com.example.tmf620.catalog.controller;

import com.example.tmf620.catalog.model.Catalog;
import com.example.tmf620.catalog.model.Category;
import com.example.tmf620.catalog.model.EventSubscription;
import com.example.tmf620.catalog.model.EventSubscriptionInput;
import com.example.tmf620.catalog.model.ProductOffering;
import com.example.tmf620.catalog.model.ProductOfferingPrice;
import com.example.tmf620.catalog.model.ProductSpecification;
import com.example.tmf620.catalog.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tmf-api/productCatalogManagement/v4")
public class ProductCatalogController {

    private final CatalogService service;

    public ProductCatalogController(CatalogService service) {
        this.service = service;
    }

    @GetMapping("/catalog")
    public List<Catalog> listCatalogs() {
        return service.listCatalogs();
    }

    @PostMapping("/catalog")
    @ResponseStatus(HttpStatus.CREATED)
    public Catalog createCatalog(@RequestBody Catalog payload) {
        return service.createCatalog(payload);
    }

    @GetMapping("/catalog/{id}")
    public Catalog getCatalog(@PathVariable String id) {
        return service.getCatalog(id);
    }

    @PatchMapping("/catalog/{id}")
    public Catalog patchCatalog(@PathVariable String id, @RequestBody Map<String, Object> patch) {
        return service.patchCatalog(id, patch);
    }

    @GetMapping("/category")
    public List<Category> listCategories() {
        return service.listCategories();
    }

    @PostMapping("/category")
    @ResponseStatus(HttpStatus.CREATED)
    public Category createCategory(@RequestBody Category payload) {
        return service.createCategory(payload);
    }

    @GetMapping("/category/{id}")
    public Category getCategory(@PathVariable String id) {
        return service.getCategory(id);
    }

    @PatchMapping("/category/{id}")
    public Category patchCategory(@PathVariable String id, @RequestBody Map<String, Object> patch) {
        return service.patchCategory(id, patch);
    }

    @GetMapping("/productSpecification")
    public List<ProductSpecification> listProductSpecifications() {
        return service.listProductSpecifications();
    }

    @PostMapping("/productSpecification")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductSpecification createProductSpecification(@RequestBody ProductSpecification payload) {
        return service.createProductSpecification(payload);
    }

    @GetMapping("/productSpecification/{id}")
    public ProductSpecification getProductSpecification(@PathVariable String id) {
        return service.getProductSpecification(id);
    }

    @PatchMapping("/productSpecification/{id}")
    public ProductSpecification patchProductSpecification(@PathVariable String id, @RequestBody Map<String, Object> patch) {
        return service.patchProductSpecification(id, patch);
    }

    @GetMapping("/productOffering")
    public List<ProductOffering> listProductOfferings() {
        return service.listProductOfferings();
    }

    @PostMapping("/productOffering")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductOffering createProductOffering(@RequestBody ProductOffering payload) {
        return service.createProductOffering(payload);
    }

    @GetMapping("/productOffering/{id}")
    public ProductOffering getProductOffering(@PathVariable String id) {
        return service.getProductOffering(id);
    }

    @PatchMapping("/productOffering/{id}")
    public ProductOffering patchProductOffering(@PathVariable String id, @RequestBody Map<String, Object> patch) {
        return service.patchProductOffering(id, patch);
    }

    @GetMapping("/productOfferingPrice")
    public List<ProductOfferingPrice> listProductOfferingPrices() {
        return service.listProductOfferingPrices();
    }

    @PostMapping("/productOfferingPrice")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductOfferingPrice createProductOfferingPrice(@RequestBody ProductOfferingPrice payload) {
        return service.createProductOfferingPrice(payload);
    }

    @GetMapping("/productOfferingPrice/{id}")
    public ProductOfferingPrice getProductOfferingPrice(@PathVariable String id) {
        return service.getProductOfferingPrice(id);
    }

    @PatchMapping("/productOfferingPrice/{id}")
    public ProductOfferingPrice patchProductOfferingPrice(@PathVariable String id, @RequestBody Map<String, Object> patch) {
        return service.patchProductOfferingPrice(id, patch);
    }

    @PostMapping("/hub")
    public ResponseEntity<EventSubscription> registerListener(@Valid @RequestBody EventSubscriptionInput input) {
        EventSubscription sub = service.registerSubscription(input);
        return ResponseEntity.status(HttpStatus.CREATED).body(sub);
    }

    @DeleteMapping("/hub")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unregisterListener(@RequestParam String id) {
        service.removeSubscription(id);
    }

    @PostMapping("/listener/productCatalogManagementEvent")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void receiveEvent(@RequestBody Map<String, Object> event) {
        // Stub endpoint for TMF event delivery callback contract.
    }
}
