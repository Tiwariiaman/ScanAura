package com.scanaura.business.dto;

import com.scanaura.common.enums.BusinessType;
import com.scanaura.common.enums.OrderingMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class BusinessResponse {

    private UUID id;

    private String businessName;

    private BusinessType businessType;

    private OrderingMode orderingMode;

    private Boolean fullOrderingAvailable;

    private String logoUrl;

    private String logoPublicId;

    private String phone;

    private String whatsapp;

    private String email;

    private String address;

    private String city;

    private String state;

    private String country;

    private String pincode;

    private String website;

    private String description;

    private String upiId;

    private String googleReviewUrl;

    private Boolean googleReviewEnabled;

    private Boolean paymentEnabled;

    private String qrSlug;

    private Boolean active;

    private String instagramUrl;
    private Boolean instagramEnabled;

    private String facebookUrl;
    private Boolean facebookEnabled;

    private String youtubeUrl;
    private Boolean youtubeEnabled;

    private String brandColor;

    private String googleMapsUrl;
    private boolean callEnabled;
    private boolean whatsappEnabled;
    private boolean mapsEnabled;
    private boolean galleryEnabled;

    private String publicSlug;
    private Boolean dineInEnabled;
    private Boolean takeawayEnabled;
    private Boolean deliveryEnabled;
    private Boolean roomServiceEnabled;
    private Boolean selfServiceEnabled;
    private Boolean pickupEnabled;
}