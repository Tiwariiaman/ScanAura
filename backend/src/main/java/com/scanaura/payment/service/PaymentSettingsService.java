package com.scanaura.payment.service;

import com.scanaura.business.entity.Business;
import com.scanaura.business.repository.BusinessRepository;
import com.scanaura.common.enums.BusinessType;
import com.scanaura.common.exception.BusinessException;
import com.scanaura.common.util.SecurityUtil;
import com.scanaura.payment.dto.*;
import com.scanaura.payment.entity.BusinessPaymentOption;
import com.scanaura.payment.repository.BusinessPaymentOptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service @RequiredArgsConstructor @Transactional
public class PaymentSettingsService {
    private final BusinessRepository businesses;
    private final BusinessPaymentOptionRepository options;
    private final UpiGatewayCredentialService upiGatewayCredentials;

    public PaymentSettingsResponse current() { return getForBusiness(currentBusiness()); }

    public PaymentSettingsResponse publicSettings(Business business) { return getForBusiness(business); }

    public PaymentSettingsResponse getForBusiness(Business business) {
        Map<String, Boolean> overrides = new HashMap<>();
        for (BusinessPaymentOption option : options.findByBusinessOrderByFulfilmentTypeAscPaymentMethodAsc(business)) {
            overrides.put(key(option.getFulfilmentType(), option.getPaymentMethod()), option.isEnabled());
        }
        List<PaymentOptionResponse> result = new ArrayList<>();
        defaults(business.getBusinessType()).forEach((fulfilment, methods) -> methods.forEach(method -> {
            boolean enabled = overrides.getOrDefault(key(fulfilment, method), true);
            // ONLINE is advertised only when this specific business has its own configured UPI merchant account.
            boolean available = !"ONLINE".equals(method) || isGatewayConfigured(business);
            String unavailableReason = available ? null
                    : "Connect this business's UPI merchant account in Payment Settings to enable online payments.";
            result.add(new PaymentOptionResponse(fulfilment, method, enabled, available, unavailableReason));
        }));
        // Include supported methods disabled by default only when they are valid for this mode.
        return new PaymentSettingsResponse(List.copyOf(result), isGatewayConfigured(business));
    }

    public PaymentSettingsResponse update(PaymentSettingsUpdateRequest request) {
        Business business = currentBusiness();
        Map<String, Set<String>> allowed = defaults(business.getBusinessType());
        Set<String> seen = new HashSet<>();
        for (PaymentOptionUpdateRequest item : request.options()) {
            String fulfilment = normalize(item.fulfilmentType());
            String method = normalize(item.paymentMethod());
            if (!allowed.getOrDefault(fulfilment, Set.of()).contains(method)) {
                throw new BusinessException("Payment method " + method + " is not supported for " + fulfilment + " in this business type.");
            }
            String key = key(fulfilment, method);
            if (!seen.add(key)) throw new BusinessException("Duplicate payment option: " + key);
            BusinessPaymentOption option = options.findByBusinessAndFulfilmentTypeAndPaymentMethod(business, fulfilment, method)
                    .orElseGet(BusinessPaymentOption::new);
            option.setBusiness(business); option.setFulfilmentType(fulfilment); option.setPaymentMethod(method); option.setEnabled(item.enabled());
            options.save(option);
        }
        return getForBusiness(business);
    }

    public void validate(Business business, String fulfilment, String method) {
        String f = normalize(fulfilment); String m = normalize(method);
        Set<String> allowed = defaults(business.getBusinessType()).getOrDefault(f, Set.of());
        if (!allowed.contains(m)) throw new BusinessException("Selected payment method is not supported for this business and fulfilment type.");
        boolean enabled = options.findByBusinessAndFulfilmentTypeAndPaymentMethod(business, f, m)
                .map(BusinessPaymentOption::isEnabled).orElse(true);
        if (!enabled) throw new BusinessException("This payment method is currently disabled by the business.");
        if ("ONLINE".equals(m) && !isGatewayConfigured(business)) throw new BusinessException("This business has not connected its UPI merchant account yet.");
    }

    public boolean isGatewayConfigured(Business business) { return upiGatewayCredentials.isConfigured(business); }

    private Business currentBusiness() {
        return businesses.findByOwner(SecurityUtil.getCurrentUser()).orElseThrow(() -> new BusinessException("Business not found."));
    }

    private static Map<String, Set<String>> defaults(BusinessType type) {
        Map<String, Set<String>> values = new LinkedHashMap<>();
        switch (type) {
            case FOOD -> {
                values.put("DINE_IN", Set.of("PAY_AT_COUNTER", "ONLINE"));
                values.put("TAKEAWAY", Set.of("PAY_AT_COUNTER", "ONLINE"));
                values.put("DELIVERY", Set.of("CASH_ON_DELIVERY", "ONLINE"));
            }
            case RETAIL, ECOMMERCE, PERSONAL_BRAND -> {
                values.put("PICKUP", Set.of("PAY_AT_COUNTER", "ONLINE"));
                values.put("DELIVERY", Set.of("CASH_ON_DELIVERY", "ONLINE"));
            }
            case HOTEL -> {
                values.put("ROOM_RESERVATION", Set.of("PAY_AT_RECEPTION", "ONLINE"));
                values.put("ROOM_SERVICE", Set.of("PAY_AT_RECEPTION", "ONLINE"));
                values.put("SELF_SERVICE", Set.of("PAY_AT_COUNTER", "ONLINE"));
            }
            case SERVICES, OTHER -> { /* Appointment, queue and WhatsApp flows do not use product checkout. */ }
        }
        return values;
    }

    private static String normalize(String value) { return value == null ? "" : value.trim().toUpperCase(Locale.ROOT); }
    private static String key(String fulfilment, String method) { return fulfilment + ":" + method; }
}
