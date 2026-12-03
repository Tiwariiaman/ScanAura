package com.scanaura.catalog.service.impl;

import com.scanaura.auth.entity.User;
import com.scanaura.business.entity.Business;
import com.scanaura.business.repository.BusinessRepository;
import com.scanaura.catalog.dto.CatalogRequest;
import com.scanaura.catalog.dto.CatalogResponse;
import com.scanaura.catalog.dto.CatalogVariantRequest;
import com.scanaura.catalog.dto.CatalogVariantResponse;
import com.scanaura.catalog.entity.CatalogVariant;
import com.scanaura.catalog.entity.Catalog;
import com.scanaura.catalog.repository.CatalogRepository;
import com.scanaura.catalog.service.CatalogService;
import com.scanaura.category.entity.Category;
import com.scanaura.category.repository.CategoryRepository;
import com.scanaura.common.enums.BusinessType;
import com.scanaura.common.exception.BusinessException;
import com.scanaura.common.util.SecurityUtil;
import com.scanaura.image.service.ImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CatalogServiceImpl implements CatalogService {

    private final CatalogRepository catalogRepository;
    private final BusinessRepository businessRepository;
    private final CategoryRepository categoryRepository;
    private final ImageService imageService;

    @Override
    public CatalogResponse createCatalog(CatalogRequest request) {

        User currentUser = SecurityUtil.getCurrentUser();

        Business business = businessRepository.findByOwner(currentUser)
                .orElseThrow(() ->
                        new BusinessException("Business not found."));

        Category category = null;

        if (request.getCategoryId() != null) {
            category = categoryRepository.findByIdAndBusiness(
                            request.getCategoryId(),
                            business)
                    .orElseThrow(() ->
                            new BusinessException("Category not found."));
        }

        Catalog catalog = new Catalog();

        catalog.setBusiness(business);
        catalog.setCategory(category);

        catalog.setName(request.getName());
        catalog.setDescription(request.getDescription());
        applyPricing(catalog, request);
        catalog.setImageUrl(request.getImageUrl());
        catalog.setImagePublicId(request.getImagePublicId());

        if (business.getBusinessType() == BusinessType.FOOD) {
            catalog.setVeg(request.getVeg());
        } else {
            // Existing catalogs.veg column is NOT NULL; this field is hidden for non-food businesses.
            catalog.setVeg(Boolean.TRUE);
        }

        catalog.setAvailable(request.getAvailable() != null ? request.getAvailable() : true);
        catalog.setActive(request.getActive() != null ? request.getActive() : true);
        catalog.setBestSeller(request.getBestSeller());
        catalog.setRecommended(request.getRecommended());

        catalog.setDisplayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0);
        applyVariants(catalog, request.getVariants());

        Catalog saved = catalogRepository.save(catalog);

        return mapToResponse(saved);
    }

    @Override
    public List<CatalogResponse> getCatalogs(UUID categoryId) {

        User currentUser = SecurityUtil.getCurrentUser();

        Business business = businessRepository.findByOwner(currentUser)
                .orElseThrow(() ->
                        new BusinessException("Business not found."));

        List<Catalog> catalogs = categoryId == null
                ? catalogRepository.findByBusinessOrderByDisplayOrderAsc(business)
                : catalogRepository.findByBusinessAndCategory_IdOrderByDisplayOrderAsc(business, categoryId);

        return catalogs.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public CatalogResponse getCatalog(UUID catalogId) {

        User currentUser = SecurityUtil.getCurrentUser();

        Business business = businessRepository.findByOwner(currentUser)
                .orElseThrow(() ->
                        new BusinessException("Business not found."));

        Catalog catalog = catalogRepository.findByIdAndBusiness(
                        catalogId,
                        business)
                .orElseThrow(() ->
                        new BusinessException("Catalog not found."));

        return mapToResponse(catalog);
    }

    @Override
    @Transactional
    public CatalogResponse updateCatalog(
            UUID catalogId,
            CatalogRequest request
    ) {

        User currentUser = SecurityUtil.getCurrentUser();

        Business business = businessRepository.findByOwner(currentUser)
                .orElseThrow(() ->
                        new BusinessException("Business not found."));

        Catalog catalog = catalogRepository.findByIdAndBusiness(
                        catalogId,
                        business)
                .orElseThrow(() ->
                        new BusinessException("Catalog not found."));

        Category category = null;

        if (request.getCategoryId() != null) {
            category = categoryRepository.findByIdAndBusiness(
                            request.getCategoryId(),
                            business)
                    .orElseThrow(() ->
                            new BusinessException("Category not found."));
        }

        String oldImagePublicId = catalog.getImagePublicId();

        if (request.getImagePublicId() != null
                && !request.getImagePublicId().trim().isEmpty()) {

            String newImagePublicId =
                    request.getImagePublicId().trim();

            catalog.setImageUrl(request.getImageUrl());
            catalog.setImagePublicId(newImagePublicId);

            if (oldImagePublicId != null
                    && !oldImagePublicId.trim().isEmpty()
                    && !oldImagePublicId.trim()
                    .equals(newImagePublicId)) {

                imageService.delete(oldImagePublicId.trim());
            }

        } else if (request.getImageUrl() != null
                && !request.getImageUrl().trim().isEmpty()) {

            catalog.setImageUrl(request.getImageUrl());
        }

        catalog.setCategory(category);

        catalog.setName(request.getName());
        catalog.setDescription(request.getDescription());
        applyPricing(catalog, request);

        if (business.getBusinessType() == BusinessType.FOOD) {
            catalog.setVeg(request.getVeg());
        } else {
            // Existing catalogs.veg column is NOT NULL; this field is hidden for non-food businesses.
            catalog.setVeg(Boolean.TRUE);
        }

        catalog.setAvailable(request.getAvailable() != null ? request.getAvailable() : true);
        if (request.getActive() != null) {
            catalog.setActive(request.getActive());
        }
        catalog.setBestSeller(request.getBestSeller());
        catalog.setRecommended(request.getRecommended());

        catalog.setDisplayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0);
        applyVariants(catalog, request.getVariants());

        Catalog updated = catalogRepository.save(catalog);

        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void deleteCatalog(UUID catalogId) {

        User currentUser = SecurityUtil.getCurrentUser();

        Business business = businessRepository.findByOwner(currentUser)
                .orElseThrow(() ->
                        new BusinessException("Business not found."));

        Catalog catalog = catalogRepository.findByIdAndBusiness(
                        catalogId,
                        business)
                .orElseThrow(() ->
                        new BusinessException("Catalog not found."));

        String imagePublicId = catalog.getImagePublicId();

        catalogRepository.delete(catalog);

        if (imagePublicId != null
                && !imagePublicId.trim().isEmpty()) {

            imageService.delete(
                    imagePublicId.trim()
            );
        }
    }

    /**
     * Accepts both the new two-price contract and the legacy `price` field.
     * When only `price` is supplied, it is treated as a regular, undiscounted price.
     */

    private void applyVariants(Catalog catalog, List<CatalogVariantRequest> requests) {
        if (requests == null) return; // old app versions omit this field; preserve saved variants
        List<CatalogVariant> variants = requests.stream().map(request -> {
            BigDecimal original = request.getOriginalPrice() != null ? request.getOriginalPrice() : request.getPrice();
            BigDecimal offer = request.getOfferPrice();
            if (request.getName() == null || request.getName().isBlank()
                    || original == null || original.compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException("Each variety needs a name and an original price greater than zero.");
            }
            if (offer != null && (offer.compareTo(BigDecimal.ZERO) <= 0 || offer.compareTo(original) > 0)) {
                throw new BusinessException("Variety offer price must be greater than zero and cannot exceed its original price.");
            }
            CatalogVariant variant = new CatalogVariant();
            variant.setName(request.getName().trim());
            variant.setOriginalPrice(original);
            variant.setOfferPrice(offer);
            variant.setPrice(offer != null ? offer : original);
            variant.setActive(request.getActive() == null || request.getActive());
            variant.setDisplayOrder(request.getDisplayOrder() == null ? 0 : request.getDisplayOrder());
            return variant;
        }).toList();
        catalog.replaceVariants(variants);
    }

    private void applyPricing(Catalog catalog, CatalogRequest request) {
        BigDecimal original = request.getOriginalPrice();
        BigDecimal offer = request.getOfferPrice();

        if (original != null || offer != null) {
            validatePrice(original, "Original price");
            validatePrice(offer, "Offer price");
            if (offer != null && original == null) {
                throw new BusinessException("Original price is required when an offer price is provided.");
            }
            if (offer != null && offer.compareTo(original) > 0) {
                throw new BusinessException("Offer price cannot be greater than original price.");
            }
            catalog.setOriginalPrice(original);
            catalog.setOfferPrice(offer);
        } else {
            BigDecimal legacyPrice = request.getPrice();
            validatePrice(legacyPrice, "Price");
            catalog.setOriginalPrice(legacyPrice);
            catalog.setOfferPrice(null);
        }

        // Keep the legacy column synchronized for older clients and reports.
        catalog.setPrice(effectivePrice(catalog));
    }

    private void validatePrice(BigDecimal value, String label) {
        if (value != null && value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(label + " must be greater than zero.");
        }
    }

    private BigDecimal effectivePrice(Catalog catalog) {
        if (catalog.getOfferPrice() != null) return catalog.getOfferPrice();
        if (catalog.getOriginalPrice() != null) return catalog.getOriginalPrice();
        return catalog.getPrice();
    }

    private BigDecimal discountPercentage(Catalog catalog) {
        BigDecimal original = catalog.getOriginalPrice();
        BigDecimal offer = catalog.getOfferPrice();
        if (original == null || offer == null || original.compareTo(offer) <= 0) return null;
        return original.subtract(offer)
                .multiply(BigDecimal.valueOf(100))
                .divide(original, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal variantDiscount(CatalogVariant variant) {
        BigDecimal original = variant.getOriginalPrice();
        BigDecimal offer = variant.getOfferPrice();
        if (original == null || offer == null || original.compareTo(offer) <= 0) return null;
        return original.subtract(offer).multiply(BigDecimal.valueOf(100))
                .divide(original, 2, RoundingMode.HALF_UP);
    }

    private CatalogResponse mapToResponse(Catalog catalog) {

        return CatalogResponse.builder()
                .id(catalog.getId())
                .categoryId(
                        catalog.getCategory() != null
                                ? catalog.getCategory().getId()
                                : null
                )
                .categoryName(
                        catalog.getCategory() != null
                                ? catalog.getCategory().getName()
                                : null
                )
                .name(catalog.getName())
                .description(catalog.getDescription())
                .price(effectivePrice(catalog))
                .originalPrice(catalog.getOriginalPrice())
                .offerPrice(catalog.getOfferPrice())
                .discountPercentage(discountPercentage(catalog))
                .imageUrl(catalog.getImageUrl())
                .imagePublicId(catalog.getImagePublicId())
                .veg(catalog.getVeg())
                .available(catalog.getAvailable())
                .bestSeller(catalog.getBestSeller())
                .recommended(catalog.getRecommended())
                .displayOrder(catalog.getDisplayOrder())
                .active(catalog.getActive())
                .variants(catalog.getVariants() == null ? List.of() : catalog.getVariants().stream()
                        .filter(v -> Boolean.TRUE.equals(v.getActive()))
                        .map(v -> CatalogVariantResponse.builder().id(v.getId()).name(v.getName())
                                .price(v.getEffectivePrice()).originalPrice(v.getOriginalPrice()).offerPrice(v.getOfferPrice()).discountPercentage(variantDiscount(v)).active(v.getActive()).displayOrder(v.getDisplayOrder()).build())
                        .toList())
                .build();
    }
}