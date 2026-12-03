package com.scanaura.publicapi.service.impl;

import com.scanaura.activity.loyalty.entity.LoyaltySettings;
import com.scanaura.activity.loyalty.repository.LoyaltySettingsRepository;
import com.scanaura.business.entity.Business;
import com.scanaura.business.repository.BusinessRepository;
import com.scanaura.catalog.entity.Catalog;
import com.scanaura.catalog.repository.CatalogRepository;
import com.scanaura.category.entity.Category;
import com.scanaura.category.repository.CategoryRepository;
import com.scanaura.common.exception.BusinessException;
import com.scanaura.common.enums.QrType;
import com.scanaura.gallery.dto.GalleryImageResponse;
import com.scanaura.gallery.repository.GalleryImageRepository;
import com.scanaura.publicapi.dto.*;
import com.scanaura.publicapi.service.PublicService;
import com.scanaura.qr.entity.QrCode;
import com.scanaura.qr.repository.QrCodeRepository;
import com.scanaura.qr.service.QrScanService;
import com.scanaura.subscription.service.SubscriptionValidationService;
import com.scanaura.subscription.repository.SubscriptionRepository;
import com.scanaura.subscription.repository.PlanFeatureEntitlementRepository;
import com.scanaura.subscription.entity.Subscription;
import com.scanaura.common.enums.BusinessType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.time.LocalDate;
import com.scanaura.common.enums.OrderingMode;

@Service
@RequiredArgsConstructor
public class PublicServiceImpl implements PublicService {

    private final QrCodeRepository qrCodeRepository;
    private final BusinessRepository businessRepository;
    private final CategoryRepository categoryRepository;
    private final CatalogRepository catalogRepository;
    private final SubscriptionValidationService subscriptionValidationService;
    private final SubscriptionRepository subscriptionRepository;
    private final PlanFeatureEntitlementRepository entitlementRepository;
    private final QrScanService qrScanService;

    private final GalleryImageRepository galleryImageRepository;

    /*
     * Loyalty settings are controlled separately from Business.
     * The businessId stored in LoyaltySettings is used to determine
     * whether loyalty is enabled for the public landing page.
     */
    private final LoyaltySettingsRepository loyaltySettingsRepository;

    private final com.scanaura.payment.service.PaymentSettingsService paymentSettingsService;

    @Override
    public LandingResponse getLandingPage(String qrCode) {

        Business business = getBusiness(qrCode);


        subscriptionValidationService.validateBusinessAccess(business);

        // Record one scan for the validated public QR landing visit.
        qrScanService.recordScan(qrCode);

        boolean paymentAvailable =
                business.getUpiId() != null
                        && !business.getUpiId().isBlank()
                        && Boolean.TRUE.equals(
                        business.getPaymentEnabled()
                );

        boolean googleReviewAvailable =
                business.getGoogleReviewUrl() != null
                        && !business.getGoogleReviewUrl().isBlank()
                        && Boolean.TRUE.equals(
                        business.getGoogleReviewEnabled()
                );

        boolean instagramAvailable =
                business.getInstagramUrl() != null
                        && !business.getInstagramUrl().isBlank()
                        && Boolean.TRUE.equals(
                        business.getInstagramEnabled()
                );

        boolean facebookAvailable =
                business.getFacebookUrl() != null
                        && !business.getFacebookUrl().isBlank()
                        && Boolean.TRUE.equals(
                        business.getFacebookEnabled()
                );

        boolean youtubeAvailable =
                business.getYoutubeUrl() != null
                        && !business.getYoutubeUrl().isBlank()
                        && Boolean.TRUE.equals(
                        business.getYoutubeEnabled()
                );

        boolean callAvailable =
                hasValue(business.getPhone())
                        && business.isCallEnabled();

        boolean whatsappAvailable =
                hasValue(business.getWhatsapp())
                        && business.isWhatsappEnabled();

        boolean mapsAvailable =
                hasValue(business.getGoogleMapsUrl())
                        && business.isMapsEnabled();


        boolean galleryAvailable = business.isGalleryEnabled();

        List<GalleryImageResponse> galleryImages =
                galleryAvailable
                        ? galleryImageRepository
                        .findAllByBusinessIdOrderByDisplayOrderAscIdAsc(
                                business.getId()
                        )
                        .stream()
                        .map(image ->
                                GalleryImageResponse.builder()
                                        .id(image.getId())
                                        .imageUrl(image.getImageUrl())
                                        .displayOrder(image.getDisplayOrder())
                                        .build()
                        )
                        .toList()
                        : List.of();

        /*
         * Loyalty is business-owner controlled.
         *
         * If no LoyaltySettings row exists for this business,
         * loyalty is considered disabled.
         */
        Subscription subscription = subscriptionRepository.findByBusiness(business).orElse(null);
        boolean hotelOperationsAvailable = business.getBusinessType() == BusinessType.HOTEL
                && hasEntitlement(subscription, "HOTEL_OPERATIONS");
        boolean productOrderingEligible = business.getBusinessType() == BusinessType.FOOD
                || business.getBusinessType() == BusinessType.RETAIL
                || business.getBusinessType() == BusinessType.ECOMMERCE
                || business.getBusinessType() == BusinessType.PERSONAL_BRAND;
        boolean fullOrderingAvailable = (productOrderingEligible && hasEntitlement(subscription, "FULL_ORDERING"))
                || (business.getBusinessType() == BusinessType.HOTEL && hotelOperationsAvailable);
        OrderingMode effectiveOrderingMode =
                (business.getBusinessType() == BusinessType.HOTEL && hotelOperationsAvailable)
                        || (productOrderingEligible && business.getOrderingMode() == OrderingMode.FULL_ORDERING && fullOrderingAvailable)
                        ? OrderingMode.FULL_ORDERING
                        : OrderingMode.WHATSAPP;
        boolean serviceOperationsAvailable = business.getBusinessType() == BusinessType.SERVICES
                && (hasEntitlement(subscription, "APPOINTMENTS") || hasEntitlement(subscription, "QUEUE_MANAGEMENT"));

        boolean loyaltyAvailable =
                loyaltySettingsRepository
                        .findByBusinessId(business.getId())
                        .map(LoyaltySettings::getEnabled)
                        .map(Boolean.TRUE::equals)
                        .orElse(false);

        return LandingResponse.builder()
                .businessId(business.getId())
                .businessName(business.getBusinessName())
                .publicSlug(business.getPublicSlug())
                .businessType(business.getBusinessType())
                .orderingMode(effectiveOrderingMode)
                .fullOrderingEnabled(fullOrderingAvailable)
                .serviceOperationsEnabled(serviceOperationsAvailable)
                .hotelOperationsEnabled(hotelOperationsAvailable)
                .paymentOptions(paymentSettingsService.publicSettings(business).options())
                .city(business.getCity())
                .logoUrl(business.getLogoUrl())

                // Contact
                .phone(
                        callAvailable
                                ? business.getPhone()
                                : null
                )
                .callEnabled(
                        callAvailable
                )

                .whatsapp(
                        hasValue(business.getWhatsapp())
                                ? business.getWhatsapp()
                                : null
                )
                .whatsappEnabled(
                        whatsappAvailable
                )
                .dineInEnabled(com.scanaura.business.service.BusinessTypePolicy.supportsFulfilment(business.getBusinessType(), "DINE_IN") && business.isDineInEnabled())
                .takeawayEnabled(com.scanaura.business.service.BusinessTypePolicy.supportsFulfilment(business.getBusinessType(), "TAKEAWAY") && business.isTakeawayEnabled())
                .deliveryEnabled(com.scanaura.business.service.BusinessTypePolicy.supportsFulfilment(business.getBusinessType(), "DELIVERY") && business.isDeliveryEnabled())
                .roomServiceEnabled(com.scanaura.business.service.BusinessTypePolicy.supportsFulfilment(business.getBusinessType(), "ROOM_SERVICE") && business.isRoomServiceEnabled())
                .selfServiceEnabled(com.scanaura.business.service.BusinessTypePolicy.supportsFulfilment(business.getBusinessType(), "SELF_SERVICE") && business.isSelfServiceEnabled())
                .pickupEnabled(com.scanaura.business.service.BusinessTypePolicy.supportsFulfilment(business.getBusinessType(), "PICKUP") && business.isPickupEnabled())

                // Location
                .address(business.getAddress())
                .state(business.getState())
                .country(business.getCountry())
                .pincode(business.getPincode())

                .googleMapsUrl(
                        mapsAvailable
                                ? business.getGoogleMapsUrl()
                                : null
                )
                .mapsEnabled(
                        mapsAvailable
                )

                // Gallery
                .galleryEnabled(galleryAvailable)
                .galleryImages(galleryImages)

                .menuAvailable(true)

                .paymentEnabled(paymentAvailable)

                .brandColor(business.getBrandColor())

                .loyaltyEnabled(loyaltyAvailable)

                .googleReviewUrl(
                        googleReviewAvailable
                                ? business.getGoogleReviewUrl()
                                : null
                )
                .googleReviewEnabled(
                        googleReviewAvailable
                )

                .instagramUrl(
                        instagramAvailable
                                ? business.getInstagramUrl()
                                : null
                )
                .instagramEnabled(
                        instagramAvailable
                )

                .facebookUrl(
                        facebookAvailable
                                ? business.getFacebookUrl()
                                : null
                )
                .facebookEnabled(
                        facebookAvailable
                )

                .youtubeUrl(
                        youtubeAvailable
                                ? business.getYoutubeUrl()
                                : null
                )
                .youtubeEnabled(
                        youtubeAvailable
                )

                .build();
    }

    @Override
    public PaymentResponse getPaymentDetails(String qrCode) {

        Business business = getBusiness(qrCode);

        subscriptionValidationService.validateBusinessAccess(business);

        boolean paymentAvailable =
                hasValue(business.getUpiId())
                        && Boolean.TRUE.equals(
                        business.getPaymentEnabled()
                );

        if (!paymentAvailable) {
            throw new BusinessException(
                    "UPI payment is not available."
            );
        }

        return PaymentResponse.builder()
                .businessName(business.getBusinessName())
                .upiId(business.getUpiId())
                .build();
    }

    @Override
    public SharePreviewResponse getSharePreview(String qrCode) {
        return getSharePreview(qrCode, null);
    }

    @Override
    public SharePreviewResponse getSharePreview(String qrCode, String itemId) {
        Business business = getBusiness(qrCode);
        if (itemId == null || itemId.isBlank()) {
            return buildSharePreview(business, false, null);
        }

        final UUID catalogId;
        try {
            catalogId = UUID.fromString(itemId.trim());
        } catch (IllegalArgumentException exception) {
            throw new BusinessException("Menu item not found.");
        }

        Catalog sharedItem = catalogRepository.findByIdAndBusiness(catalogId, business)
                .filter(item -> Boolean.TRUE.equals(item.getActive()))
                .orElseThrow(() -> new BusinessException("Menu item not found."));
        return buildSharePreview(business, false, sharedItem);
    }

    @Override
    public SharePreviewResponse getPublicBusinessPage(String publicSlug) {

        if (publicSlug == null || !publicSlug.matches("^[a-z0-9]+(?:-[a-z0-9]+)*$")) {
            throw new BusinessException("Business page not found.");
        }

        Business business = businessRepository.findByPublicSlugIgnoreCase(publicSlug)
                .filter(value -> Boolean.TRUE.equals(value.getActive()))
                .orElseThrow(() -> new BusinessException("Business page not found."));

        subscriptionValidationService.validateBusinessAccess(business);

        return buildSharePreview(business, true, null);
    }

    @Override
    public String getDigitalQrCodeForPublicSlug(String publicSlug) {
        if (publicSlug == null || !publicSlug.matches("^[a-z0-9]+(?:-[a-z0-9]+)*$")) {
            throw new BusinessException("Business page not found.");
        }
        Business business = businessRepository.findByPublicSlugIgnoreCase(publicSlug)
                .filter(value -> Boolean.TRUE.equals(value.getActive()))
                .orElseThrow(() -> new BusinessException("Business page not found."));
        subscriptionValidationService.validateBusinessAccess(business);
        QrCode qr = qrCodeRepository.findByBusinessAndType(business, QrType.DIGITAL)
                .filter(value -> Boolean.TRUE.equals(value.getActive()))
                .filter(value -> Boolean.TRUE.equals(value.getAssigned()))
                .orElseThrow(() -> new BusinessException("Digital QR not found for this business."));
        return qr.getQrCode();
    }

    @Override
    public List<Business> getBusinessesForSitemap() {
        return businessRepository.findAllByPublicSlugIsNotNullAndActiveTrueOrderByBusinessNameAsc();
    }

    private SharePreviewResponse buildSharePreview(Business business, boolean includeMenu, Catalog sharedItem) {

        String description = business.getDescription();
        if (description == null || description.isBlank()) {
            String location = business.getCity() == null || business.getCity().isBlank()
                    ? ""
                    : " in " + business.getCity().trim();
            description = "Explore " + business.getBusinessName()
                    + location + " — products, services, contact details and more on ScanAura.";
        }

        List<MenuCategoryResponse> menu = includeMenu
                ? buildMenuResponse(business).getMenu()
                : List.of();

        return SharePreviewResponse.builder()
                .businessName(business.getBusinessName())
                .logoUrl(business.getLogoUrl())
                .description(description)
                .businessType(business.getBusinessType() == null ? "LocalBusiness" : business.getBusinessType().name())
                .publicSlug(business.getPublicSlug())
                .itemName(sharedItem == null ? null : sharedItem.getName())
                .itemImageUrl(sharedItem == null ? null : sharedItem.getImageUrl())
                .itemDescription(sharedItem == null ? null : sharedItem.getDescription())
                .phone(business.isCallEnabled() ? business.getPhone() : null)
                .whatsapp(business.getWhatsapp())
                .address(business.getAddress())
                .city(business.getCity())
                .state(business.getState())
                .country(business.getCountry())
                .pincode(business.getPincode())
                .website(business.getWebsite())
                .googleMapsUrl(business.getGoogleMapsUrl())
                .googleReviewUrl(business.getGoogleReviewUrl())
                .instagramUrl(business.getInstagramUrl())
                .facebookUrl(business.getFacebookUrl())
                .youtubeUrl(business.getYoutubeUrl())
                .menu(menu)
                .build();
    }

    @Override
    public MenuResponse getMenu(String qrCode) {

        Business business = getBusiness(qrCode);
        subscriptionValidationService.validateBusinessAccess(business);

        return buildMenuResponse(business);
    }

    private MenuResponse buildMenuResponse(Business business) {

        List<Category> categories =
                categoryRepository
                        .findByBusinessOrderByDisplayOrderAsc(business);

        List<MenuCategoryResponse> menu = new ArrayList<>();

        for (Category category : categories) {

            List<Catalog> catalogs =
                    catalogRepository
                            .findByBusinessAndCategoryOrderByDisplayOrderAsc(
                                    business,
                                    category
                            );

            List<MenuItemResponse> items = catalogs.stream()
                    .filter(catalog -> !Boolean.FALSE.equals(catalog.getAvailable()))
                    .map(catalog -> MenuItemResponse.builder()
                            .id(catalog.getId() == null ? null : catalog.getId().toString())
                            .name(catalog.getName())
                            .description(catalog.getDescription())
                            .price(catalog.getOfferPrice() != null ? catalog.getOfferPrice()
                                    : (catalog.getOriginalPrice() != null ? catalog.getOriginalPrice() : catalog.getPrice()))
                            .originalPrice(catalog.getOriginalPrice())
                            .offerPrice(catalog.getOfferPrice())
                            .discountPercentage(catalog.getOriginalPrice() != null && catalog.getOfferPrice() != null
                                    && catalog.getOriginalPrice().compareTo(catalog.getOfferPrice()) > 0
                                    ? catalog.getOriginalPrice().subtract(catalog.getOfferPrice()).multiply(java.math.BigDecimal.valueOf(100))
                                        .divide(catalog.getOriginalPrice(), 2, java.math.RoundingMode.HALF_UP) : null)
                            .variants(catalog.getVariants() == null ? List.of() : catalog.getVariants().stream()
                                    .filter(v -> Boolean.TRUE.equals(v.getActive()))
                                    .map(v -> com.scanaura.catalog.dto.CatalogVariantResponse.builder().id(v.getId()).name(v.getName())
                                            .price(v.getPrice()).active(v.getActive()).displayOrder(v.getDisplayOrder()).build()).toList())
                            .imageUrl(catalog.getImageUrl())
                            .veg(catalog.getVeg())
                            .available(catalog.getAvailable())
                            .bestSeller(catalog.getBestSeller())
                            .recommended(catalog.getRecommended())
                            .build())
                    .toList();

            if (!items.isEmpty()) {
                menu.add(MenuCategoryResponse.builder()
                        .categoryName(category.getName())
                        .items(items)
                        .build());
            }
        }

        List<Catalog> uncategorizedItems =
                catalogRepository
                        .findByBusinessAndCategoryIsNullOrderByDisplayOrderAsc(business);

        List<MenuItemResponse> uncategorized = uncategorizedItems.stream()
                .filter(catalog -> !Boolean.FALSE.equals(catalog.getAvailable()))
                .map(catalog -> MenuItemResponse.builder()
                        .id(catalog.getId() == null ? null : catalog.getId().toString())
                        .name(catalog.getName())
                        .description(catalog.getDescription())
                        .price(catalog.getOfferPrice() != null ? catalog.getOfferPrice()
                                : (catalog.getOriginalPrice() != null ? catalog.getOriginalPrice() : catalog.getPrice()))
                        .originalPrice(catalog.getOriginalPrice())
                        .offerPrice(catalog.getOfferPrice())
                        .discountPercentage(catalog.getOriginalPrice() != null && catalog.getOfferPrice() != null
                                && catalog.getOriginalPrice().compareTo(catalog.getOfferPrice()) > 0
                                ? catalog.getOriginalPrice().subtract(catalog.getOfferPrice()).multiply(java.math.BigDecimal.valueOf(100))
                                    .divide(catalog.getOriginalPrice(), 2, java.math.RoundingMode.HALF_UP) : null)
                        .variants(catalog.getVariants() == null ? List.of() : catalog.getVariants().stream()
                                .filter(v -> Boolean.TRUE.equals(v.getActive()))
                                .map(v -> com.scanaura.catalog.dto.CatalogVariantResponse.builder().id(v.getId()).name(v.getName())
                                        .price(v.getPrice()).active(v.getActive()).displayOrder(v.getDisplayOrder()).build()).toList())
                        .imageUrl(catalog.getImageUrl())
                        .veg(catalog.getVeg())
                        .available(catalog.getAvailable())
                        .bestSeller(catalog.getBestSeller())
                        .recommended(catalog.getRecommended())
                        .build())
                .toList();

        if (!uncategorized.isEmpty()) {
            menu.add(MenuCategoryResponse.builder()
                    .categoryName("Other items")
                    .items(uncategorized)
                    .build());
        }

        return MenuResponse.builder()
                .businessName(business.getBusinessName())
                .logoUrl(business.getLogoUrl())
                .menu(menu)
                .build();
    }

    private boolean hasValue(String value) {
        return value != null && !value.isBlank();
    }

    private Business getBusiness(String qrCode) {

        QrCode qr =
                qrCodeRepository
                        .findByQrCode(qrCode)
                        .orElseThrow(() ->
                                new BusinessException(
                                        "QR Code not found."
                                )
                        );

        if (!Boolean.TRUE.equals(qr.getActive())) {
            throw new BusinessException(
                    "QR Code is inactive."
            );
        }

        if (qr.getBusiness() == null) {
            throw new BusinessException(
                    "QR Code is not assigned."
            );
        }

        return qr.getBusiness();
    }

    private boolean hasEntitlement(Subscription subscription, String featureKey) {
        if (subscription == null || subscription.getPlan() == null
                || subscription.getStatus() == null
                || !(subscription.getStatus().name().equals("ACTIVE")
                    || subscription.getStatus().name().equals("TRIAL"))
                || subscription.getEndDate() == null
                || subscription.getEndDate().isBefore(LocalDate.now())) {
            return false;
        }
        return entitlementRepository.findByPlan_IdAndFeatureKey(subscription.getPlan().getId(), featureKey)
                .map(e -> Boolean.TRUE.equals(e.getEnabled()))
                .orElse(false);
    }
}
