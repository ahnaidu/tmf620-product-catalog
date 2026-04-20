package com.example.tmf620.catalog.service;

import com.example.tmf620.catalog.model.Catalog;
import com.example.tmf620.catalog.model.Category;
import com.example.tmf620.catalog.model.EventSubscription;
import com.example.tmf620.catalog.model.EventSubscriptionInput;
import com.example.tmf620.catalog.model.ProductOffering;
import com.example.tmf620.catalog.model.ProductOfferingPrice;
import com.example.tmf620.catalog.model.ProductSpecification;
import com.example.tmf620.catalog.model.TimePeriod;
import com.example.tmf620.catalog.persistence.entity.CatalogEntity;
import com.example.tmf620.catalog.persistence.entity.CategoryEntity;
import com.example.tmf620.catalog.persistence.entity.EventSubscriptionEntity;
import com.example.tmf620.catalog.persistence.entity.ProductOfferingEntity;
import com.example.tmf620.catalog.persistence.entity.ProductOfferingPriceEntity;
import com.example.tmf620.catalog.persistence.entity.ProductSpecCharacteristicEntity;
import com.example.tmf620.catalog.persistence.entity.ProductSpecificationEntity;
import com.example.tmf620.catalog.persistence.repository.CatalogRepository;
import com.example.tmf620.catalog.persistence.repository.CategoryRepository;
import com.example.tmf620.catalog.persistence.repository.EventSubscriptionRepository;
import com.example.tmf620.catalog.persistence.repository.ProductOfferingPriceRepository;
import com.example.tmf620.catalog.persistence.repository.ProductOfferingRepository;
import com.example.tmf620.catalog.persistence.repository.ProductSpecificationRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Profile("db")
@Transactional
public class CatalogDbService implements CatalogService {

    private final CatalogRepository catalogRepository;
    private final CategoryRepository categoryRepository;
    private final ProductSpecificationRepository productSpecificationRepository;
    private final ProductOfferingRepository productOfferingRepository;
    private final ProductOfferingPriceRepository productOfferingPriceRepository;
    private final EventSubscriptionRepository eventSubscriptionRepository;
    private final ObjectMapper objectMapper;

    public CatalogDbService(
            CatalogRepository catalogRepository,
            CategoryRepository categoryRepository,
            ProductSpecificationRepository productSpecificationRepository,
            ProductOfferingRepository productOfferingRepository,
            ProductOfferingPriceRepository productOfferingPriceRepository,
            EventSubscriptionRepository eventSubscriptionRepository,
            ObjectMapper objectMapper
    ) {
        this.catalogRepository = catalogRepository;
        this.categoryRepository = categoryRepository;
        this.productSpecificationRepository = productSpecificationRepository;
        this.productOfferingRepository = productOfferingRepository;
        this.productOfferingPriceRepository = productOfferingPriceRepository;
        this.eventSubscriptionRepository = eventSubscriptionRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Catalog> listCatalogs() {
        return catalogRepository.findAll().stream().map(this::toCatalog).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Catalog getCatalog(String id) {
        return toCatalog(catalogRepository.findById(parseUuid(id))
                .orElseThrow(() -> notFound("Catalog", id)));
    }

    @Override
    public Catalog createCatalog(Catalog payload) {
        validateName(payload.getName());
        CatalogEntity entity = new CatalogEntity();
        applyCommon(entity, payload);
        return toCatalog(catalogRepository.save(entity));
    }

    @Override
    public Catalog patchCatalog(String id, Map<String, Object> patch) {
        Catalog merged = applyPatch(getCatalog(id), patch);
        CatalogEntity entity = catalogRepository.findById(parseUuid(id)).orElseThrow(() -> notFound("Catalog", id));
        applyCommon(entity, merged);
        return toCatalog(catalogRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> listCategories() {
        return categoryRepository.findAll().stream().map(this::toCategory).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Category getCategory(String id) {
        return toCategory(categoryRepository.findById(parseUuid(id))
                .orElseThrow(() -> notFound("Category", id)));
    }

    @Override
    public Category createCategory(Category payload) {
        validateName(payload.getName());
        CategoryEntity entity = new CategoryEntity();
        applyCommon(entity, payload);
        entity.setIsRoot(Boolean.TRUE.equals(payload.getIsRoot()));
        if (payload.getParentId() != null && !payload.getParentId().isBlank()) {
            entity.setParentCategoryId(parseUuid(payload.getParentId()));
        }
        entity.setCatalogId(resolveDefaultCatalogId());
        return toCategory(categoryRepository.save(entity));
    }

    @Override
    public Category patchCategory(String id, Map<String, Object> patch) {
        Category merged = applyPatch(getCategory(id), patch);
        CategoryEntity entity = categoryRepository.findById(parseUuid(id)).orElseThrow(() -> notFound("Category", id));
        applyCommon(entity, merged);
        entity.setIsRoot(Boolean.TRUE.equals(merged.getIsRoot()));
        entity.setParentCategoryId(merged.getParentId() == null || merged.getParentId().isBlank() ? null : parseUuid(merged.getParentId()));
        return toCategory(categoryRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductSpecification> listProductSpecifications() {
        return productSpecificationRepository.findAll().stream().map(this::toProductSpecification).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductSpecification getProductSpecification(String id) {
        return toProductSpecification(productSpecificationRepository.findById(parseUuid(id))
                .orElseThrow(() -> notFound("ProductSpecification", id)));
    }

    @Override
    public ProductSpecification createProductSpecification(ProductSpecification payload) {
        validateName(payload.getName());
        ProductSpecificationEntity entity = new ProductSpecificationEntity();
        applyCommon(entity, payload);
        setCharacteristics(entity, payload.getCharacteristics());
        return toProductSpecification(productSpecificationRepository.save(entity));
    }

    @Override
    public ProductSpecification patchProductSpecification(String id, Map<String, Object> patch) {
        ProductSpecification merged = applyPatch(getProductSpecification(id), patch);
        ProductSpecificationEntity entity = productSpecificationRepository.findById(parseUuid(id))
                .orElseThrow(() -> notFound("ProductSpecification", id));
        applyCommon(entity, merged);
        setCharacteristics(entity, merged.getCharacteristics());
        return toProductSpecification(productSpecificationRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductOffering> listProductOfferings() {
        return productOfferingRepository.findAll().stream().map(this::toProductOffering).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductOffering getProductOffering(String id) {
        return toProductOffering(productOfferingRepository.findById(parseUuid(id))
                .orElseThrow(() -> notFound("ProductOffering", id)));
    }

    @Override
    public ProductOffering createProductOffering(ProductOffering payload) {
        validateName(payload.getName());
        if (payload.getProductSpecificationId() == null || payload.getProductSpecificationId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "productSpecificationId is required");
        }
        UUID specId = parseUuid(payload.getProductSpecificationId());
        if (!productSpecificationRepository.existsById(specId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown productSpecificationId");
        }

        ProductOfferingEntity entity = new ProductOfferingEntity();
        applyCommon(entity, payload);
        entity.setIsBundle(Boolean.TRUE.equals(payload.getIsBundle()));
        entity.setProductSpecificationId(specId);
        entity.setCategoryIds(payload.getCategoryIds().stream().map(this::parseUuid).collect(Collectors.toSet()));
        return toProductOffering(productOfferingRepository.save(entity));
    }

    @Override
    public ProductOffering patchProductOffering(String id, Map<String, Object> patch) {
        ProductOffering merged = applyPatch(getProductOffering(id), patch);
        ProductOfferingEntity entity = productOfferingRepository.findById(parseUuid(id))
                .orElseThrow(() -> notFound("ProductOffering", id));
        applyCommon(entity, merged);
        if (merged.getProductSpecificationId() != null && !merged.getProductSpecificationId().isBlank()) {
            UUID specId = parseUuid(merged.getProductSpecificationId());
            if (!productSpecificationRepository.existsById(specId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown productSpecificationId");
            }
            entity.setProductSpecificationId(specId);
        }
        entity.setIsBundle(Boolean.TRUE.equals(merged.getIsBundle()));
        entity.setCategoryIds(merged.getCategoryIds().stream().map(this::parseUuid).collect(Collectors.toSet()));
        return toProductOffering(productOfferingRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductOfferingPrice> listProductOfferingPrices() {
        return productOfferingPriceRepository.findAll().stream().map(this::toProductOfferingPrice).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductOfferingPrice getProductOfferingPrice(String id) {
        return toProductOfferingPrice(productOfferingPriceRepository.findById(parseUuid(id))
                .orElseThrow(() -> notFound("ProductOfferingPrice", id)));
    }

    @Override
    public ProductOfferingPrice createProductOfferingPrice(ProductOfferingPrice payload) {
        validateName(payload.getName());
        ProductOfferingPriceEntity entity = new ProductOfferingPriceEntity();
        applyCommon(entity, payload);
        entity.setPriceType(payload.getPriceType());
        entity.setAmount(payload.getAmount());
        entity.setCurrency(payload.getCurrency());
        entity.setRecurringChargePeriodType(payload.getRecurringChargePeriodType());
        entity.setRecurringChargePeriodLength(payload.getRecurringChargePeriodLength());
        entity.setProductOfferingId(resolveDefaultOfferingId());
        return toProductOfferingPrice(productOfferingPriceRepository.save(entity));
    }

    @Override
    public ProductOfferingPrice patchProductOfferingPrice(String id, Map<String, Object> patch) {
        ProductOfferingPrice merged = applyPatch(getProductOfferingPrice(id), patch);
        ProductOfferingPriceEntity entity = productOfferingPriceRepository.findById(parseUuid(id))
                .orElseThrow(() -> notFound("ProductOfferingPrice", id));
        applyCommon(entity, merged);
        entity.setPriceType(merged.getPriceType());
        entity.setAmount(merged.getAmount());
        entity.setCurrency(merged.getCurrency());
        entity.setRecurringChargePeriodType(merged.getRecurringChargePeriodType());
        entity.setRecurringChargePeriodLength(merged.getRecurringChargePeriodLength());
        return toProductOfferingPrice(productOfferingPriceRepository.save(entity));
    }

    @Override
    public EventSubscription registerSubscription(EventSubscriptionInput input) {
        EventSubscriptionEntity entity = new EventSubscriptionEntity();
        entity.setCallbackUrl(input.getCallback());
        entity.setQueryFilter(input.getQuery());
        EventSubscriptionEntity saved = eventSubscriptionRepository.save(entity);

        EventSubscription dto = new EventSubscription();
        dto.setId(saved.getId().toString());
        dto.setCallback(saved.getCallbackUrl());
        dto.setQuery(saved.getQueryFilter());
        dto.setHref("/tmf-api/productCatalogManagement/v4/hub?id=" + dto.getId());
        return dto;
    }

    @Override
    public void removeSubscription(String id) {
        eventSubscriptionRepository.deleteById(parseUuid(id));
    }

    private Catalog toCatalog(CatalogEntity entity) {
        Catalog dto = new Catalog();
        fillCommon(dto, entity, "catalog");
        return dto;
    }

    private Category toCategory(CategoryEntity entity) {
        Category dto = new Category();
        fillCommon(dto, entity, "category");
        dto.setIsRoot(entity.getIsRoot());
        dto.setParentId(entity.getParentCategoryId() == null ? null : entity.getParentCategoryId().toString());
        return dto;
    }

    private ProductSpecification toProductSpecification(ProductSpecificationEntity entity) {
        ProductSpecification dto = new ProductSpecification();
        fillCommon(dto, entity, "productSpecification");
        dto.setCharacteristics(entity.getCharacteristics().stream().map(ProductSpecCharacteristicEntity::getName).toList());
        return dto;
    }

    private ProductOffering toProductOffering(ProductOfferingEntity entity) {
        ProductOffering dto = new ProductOffering();
        fillCommon(dto, entity, "productOffering");
        dto.setIsBundle(entity.getIsBundle());
        dto.setProductSpecificationId(entity.getProductSpecificationId() == null ? null : entity.getProductSpecificationId().toString());
        dto.setCategoryIds(entity.getCategoryIds().stream().map(UUID::toString).toList());
        return dto;
    }

    private ProductOfferingPrice toProductOfferingPrice(ProductOfferingPriceEntity entity) {
        ProductOfferingPrice dto = new ProductOfferingPrice();
        fillCommon(dto, entity, "productOfferingPrice");
        dto.setPriceType(entity.getPriceType());
        dto.setAmount(entity.getAmount());
        dto.setCurrency(entity.getCurrency());
        dto.setRecurringChargePeriodType(entity.getRecurringChargePeriodType());
        dto.setRecurringChargePeriodLength(entity.getRecurringChargePeriodLength());
        return dto;
    }

    private void fillCommon(com.example.tmf620.catalog.model.BaseEntity dto, com.example.tmf620.catalog.persistence.entity.AbstractCatalogEntity entity, String resource) {
        dto.setId(entity.getId().toString());
        dto.setHref("/tmf-api/productCatalogManagement/v4/" + resource + "/" + entity.getId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setVersion(entity.getVersion());
        dto.setLifecycleStatus(entity.getLifecycleStatus());
        dto.setLastUpdate(entity.getUpdatedAt() == null ? null : entity.getUpdatedAt().toString());
        TimePeriod period = new TimePeriod();
        period.setStartDateTime(entity.getValidForStart() == null ? null : entity.getValidForStart().toString());
        period.setEndDateTime(entity.getValidForEnd() == null ? null : entity.getValidForEnd().toString());
        dto.setValidFor(period);
    }

    private void applyCommon(com.example.tmf620.catalog.persistence.entity.AbstractCatalogEntity entity, com.example.tmf620.catalog.model.BaseEntity dto) {
        validateName(dto.getName());
        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        if (dto.getVersion() != null && !dto.getVersion().isBlank()) {
            entity.setVersion(dto.getVersion());
        }
        if (dto.getLifecycleStatus() != null) {
            entity.setLifecycleStatus(dto.getLifecycleStatus());
        }
        if (dto.getValidFor() != null) {
            entity.setValidForStart(parseDate(dto.getValidFor().getStartDateTime()));
            entity.setValidForEnd(parseDate(dto.getValidFor().getEndDateTime()));
        }
        if (entity.getBusinessId() == null || entity.getBusinessId().isBlank()) {
            entity.setBusinessId(UUID.randomUUID().toString());
        }
    }

    private void setCharacteristics(ProductSpecificationEntity entity, List<String> values) {
        entity.getCharacteristics().clear();
        if (values == null) {
            return;
        }
        for (String value : values) {
            if (value == null || value.isBlank()) {
                continue;
            }
            ProductSpecCharacteristicEntity characteristic = new ProductSpecCharacteristicEntity();
            characteristic.setProductSpecification(entity);
            characteristic.setName(value);
            entity.getCharacteristics().add(characteristic);
        }
    }

    private UUID resolveDefaultCatalogId() {
        return catalogRepository.findAll().stream().findFirst().map(CatalogEntity::getId).orElseGet(() -> {
            CatalogEntity catalog = new CatalogEntity();
            catalog.setName("Default Catalog");
            catalog.setBusinessId(UUID.randomUUID().toString());
            return catalogRepository.save(catalog).getId();
        });
    }

    private UUID resolveDefaultOfferingId() {
        return productOfferingRepository.findAll().stream().findFirst().map(ProductOfferingEntity::getId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "Create a ProductOffering before ProductOfferingPrice")
        );
    }

    private <T extends com.example.tmf620.catalog.model.BaseEntity> T applyPatch(T current, Map<String, Object> patch) {
        patch.remove("id");
        patch.remove("href");
        patch.remove("lastUpdate");
        try {
            return objectMapper.updateValue(current, patch);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid patch payload", ex);
        }
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name is required");
        }
    }

    private OffsetDateTime parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return OffsetDateTime.parse(value);
    }

    private UUID parseUuid(String id) {
        try {
            return UUID.fromString(id);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid UUID: " + id);
        }
    }

    private ResponseStatusException notFound(String type, String id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, type + " not found for id " + id);
    }
}
