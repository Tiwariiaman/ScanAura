package com.scanaura.business.service;

import com.scanaura.business.entity.Business;
import com.scanaura.business.dto.BusinessRequest;
import com.scanaura.common.enums.BusinessType;

import java.util.Set;

/** Authoritative business-type policy. UI visibility is never a substitute for backend validation. */
public final class BusinessTypePolicy {
    private BusinessTypePolicy() {}
    public static boolean supportsFoodFulfilment(BusinessType type) { return type == BusinessType.FOOD; }
    public static boolean supportsHotelFulfilment(BusinessType type) { return type == BusinessType.HOTEL; }
    public static boolean supportsRetailFulfilment(BusinessType type) { return type == BusinessType.RETAIL || type == BusinessType.ECOMMERCE || type == BusinessType.PERSONAL_BRAND; }
    public static boolean supportsFulfilment(BusinessType type, String mode) {
        if (type == null || mode == null) return false;
        return switch (type) {
            case FOOD -> Set.of("DINE_IN", "TAKEAWAY", "DELIVERY").contains(mode);
            case HOTEL -> Set.of("ROOM_SERVICE", "SELF_SERVICE").contains(mode);
            case RETAIL, ECOMMERCE, PERSONAL_BRAND -> Set.of("DELIVERY", "PICKUP").contains(mode);
            case SERVICES, OTHER -> false;
        };
    }
    public static void applyNewBusinessDefaults(Business business, BusinessRequest request) {
        BusinessType type = business.getBusinessType();
        business.setDineInEnabled(type == BusinessType.FOOD && (request.getDineInEnabled() == null || request.getDineInEnabled()));
        business.setTakeawayEnabled(type == BusinessType.FOOD && (request.getTakeawayEnabled() == null || request.getTakeawayEnabled()));
        business.setDeliveryEnabled((type == BusinessType.FOOD || supportsRetailFulfilment(type)) && (request.getDeliveryEnabled() == null || request.getDeliveryEnabled()));
        business.setRoomServiceEnabled(type == BusinessType.HOTEL && (request.getRoomServiceEnabled() == null || request.getRoomServiceEnabled()));
        business.setSelfServiceEnabled(type == BusinessType.HOTEL && (request.getSelfServiceEnabled() == null || request.getSelfServiceEnabled()));
        business.setPickupEnabled(supportsRetailFulfilment(type) && (request.getPickupEnabled() == null || request.getPickupEnabled()));
    }
}
