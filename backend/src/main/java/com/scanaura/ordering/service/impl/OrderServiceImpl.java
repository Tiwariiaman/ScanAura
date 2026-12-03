    package com.scanaura.ordering.service.impl;

    import com.scanaura.auth.entity.User;
    import com.scanaura.business.entity.Business;
    import com.scanaura.business.repository.BusinessRepository;
    import com.scanaura.business.service.BusinessTypePolicy;
    import com.scanaura.catalog.entity.Catalog;
    import com.scanaura.catalog.entity.CatalogVariant;
    import com.scanaura.catalog.repository.CatalogRepository;
    import com.scanaura.catalog.repository.CatalogVariantRepository;
    import com.scanaura.services.entity.ServiceOffering;
    import com.scanaura.services.entity.ServicePackage;
    import com.scanaura.services.repository.ServiceOfferingRepository;
    import com.scanaura.services.repository.ServicePackageRepository;
    import com.scanaura.common.enums.BusinessType;
    import com.scanaura.common.exception.BusinessException;
    import com.scanaura.common.util.SecurityUtil;
    import com.scanaura.hotel.entity.HotelFolioItem;
    import com.scanaura.hotel.entity.HotelGuest;
    import com.scanaura.hotel.repository.HotelFolioItemRepository;
    import com.scanaura.hotel.repository.HotelGuestRepository;
    import com.scanaura.ordering.dto.*;
    import com.scanaura.ordering.entity.CustomerOrder;
    import com.scanaura.ordering.entity.CustomerOrderItem;
    import com.scanaura.ordering.entity.OrderStatusHistory;
    import com.scanaura.ordering.enums.*;
    import com.scanaura.ordering.repository.CustomerOrderRepository;
    import com.scanaura.ordering.repository.OrderStatusHistoryRepository;
    import com.scanaura.ordering.service.OrderService;
    import com.scanaura.publicapi.service.PublicQrBusinessResolver;
    import com.scanaura.notification.service.OwnerNotificationService;
    import com.scanaura.subscription.service.PlanFeatureAccessService;
    import lombok.RequiredArgsConstructor;
    import org.springframework.stereotype.Service;
    import org.springframework.transaction.annotation.Transactional;

    import java.math.BigDecimal;
    import java.util.List;
    import java.util.Locale;
    import java.util.UUID;

    @Service
    @RequiredArgsConstructor
    @Transactional
    public class OrderServiceImpl implements OrderService {
        private final OwnerNotificationService ownerNotifications;
        private final BusinessRepository businesses;
        private final CatalogRepository catalogs;
        private final CatalogVariantRepository catalogVariants;
        private final ServiceOfferingRepository services;
        private final ServicePackageRepository packages;
        private final CustomerOrderRepository orders;
        private final OrderStatusHistoryRepository history;
        private final PlanFeatureAccessService featureAccess;
        private final com.scanaura.payment.service.PaymentSettingsService paymentSettings;
        private final HotelGuestRepository hotelGuests;
        private final HotelFolioItemRepository hotelFolioItems;
        private final PublicQrBusinessResolver publicQrBusinessResolver;

        @Override
        public OrderResponse place(String qr, CreateOrderRequest request) {
            Business business = publicQrBusinessResolver.resolveActiveBusiness(qr);
            requireOrderingAccess(business);
            validateFulfilment(business, request);
            paymentSettings.validate(business, request.getFulfilmentType().name(), request.getPaymentMethod().name());

            if (request.getFulfilmentType() == FulfilmentType.ROOM_SERVICE
                    && request.getPaymentMethod() == PaymentMethod.PAY_AT_RECEPTION
                    && hotelGuests.findByBusinessAndRoom_RoomNumberAndCheckedOutAtIsNull(business, request.getRoomNumber()).isEmpty()) {
                throw new BusinessException("Pay-at-reception room service requires an active checked-in hotel guest for this room.");
            }

            CustomerOrder order = new CustomerOrder();
            order.setBusiness(business);
            order.setOrderNumber("SA" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase(Locale.ROOT));
            order.setCustomerName(request.getCustomerName().trim());
            order.setCustomerPhone(request.getCustomerPhone().trim());
            order.setCustomerEmail(request.getCustomerEmail());
            order.setFulfilmentType(request.getFulfilmentType());
            order.setPaymentMethod(request.getPaymentMethod());
            order.setTableNumber(request.getTableNumber());
            order.setRoomNumber(request.getRoomNumber());
            order.setDeliveryAddress(request.getDeliveryAddress());
            order.setCustomerNote(request.getCustomerNote());

            BigDecimal subtotal = BigDecimal.ZERO;
            for (CreateOrderItemRequest line : request.getItems()) {
                int sources = (line.getCatalogId() == null ? 0 : 1)
                        + (line.getServiceId() == null ? 0 : 1)
                        + (line.getPackageId() == null ? 0 : 1);
                if (sources != 1) {
                    throw new BusinessException("Each order item must reference exactly one catalogue product, service, or service package.");
                }

                CustomerOrderItem item = new CustomerOrderItem();
                BigDecimal unitPrice;
                String itemName;
                if (line.getCatalogId() != null) {
                    Catalog catalog = catalogs.findByIdAndBusiness(line.getCatalogId(), business)
                            .filter(value -> Boolean.TRUE.equals(value.getActive()) && Boolean.TRUE.equals(value.getAvailable()))
                            .orElseThrow(() -> new BusinessException("A selected product is unavailable."));
                    if (line.getVariantId() != null) {
                        CatalogVariant variant = catalogVariants.findByIdAndCatalog(line.getVariantId(), catalog)
                                .filter(v -> Boolean.TRUE.equals(v.getActive()))
                                .orElseThrow(() -> new BusinessException("The selected size or variety is unavailable."));
                        unitPrice = variant.getEffectivePrice();
                        item.setCatalogVariant(variant);
                        item.setVariantName(variant.getName());
                        itemName = catalog.getName() + " (" + variant.getName() + ")";
                    } else {
                        unitPrice = catalog.getOfferPrice() != null
                                ? catalog.getOfferPrice()
                                : (catalog.getOriginalPrice() != null ? catalog.getOriginalPrice() : catalog.getPrice());
                        itemName = catalog.getName();
                    }
                    item.setCatalog(catalog);
                } else if (line.getServiceId() != null) {
                    ServiceOffering service = services.findByIdAndBusinessAndActiveTrueAndAvailableTrue(line.getServiceId(), business)
                            .orElseThrow(() -> new BusinessException("A selected service is unavailable."));
                    unitPrice = service.getOfferPrice() != null ? service.getOfferPrice() : service.getOriginalPrice();
                    itemName = service.getName();
                    item.setService(service);
                } else {
                    ServicePackage servicePackage = packages.findByIdAndBusiness(line.getPackageId(), business)
                            .filter(value -> Boolean.TRUE.equals(value.getActive()))
                            .orElseThrow(() -> new BusinessException("A selected service package is unavailable."));
                    unitPrice = servicePackage.getOfferPrice() != null
                            ? servicePackage.getOfferPrice()
                            : servicePackage.getOriginalPrice();
                    itemName = servicePackage.getName();
                    item.setServicePackage(servicePackage);
                }

                if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new BusinessException("A selected item does not have a valid price.");
                }
                BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(line.getQuantity()));
                item.setItemName(itemName);
                item.setQuantity(line.getQuantity());
                item.setUnitPrice(unitPrice);
                item.setLineTotal(lineTotal);
                item.setNote(line.getNote());
                order.addItem(item);
                subtotal = subtotal.add(lineTotal);
            }

            order.setSubtotal(subtotal);
            order.setAdditionalCharges(BigDecimal.ZERO);
            order.setGrandTotal(subtotal);
            CustomerOrder saved = orders.save(order);
            addHistory(saved, OrderStatus.PENDING, "CUSTOMER", "Order placed");
            ownerNotifications.notifyOwner(business, "New ScanAura order " + saved.getOrderNumber(),
                    "A new order has been received.\nCustomer: " + saved.getCustomerName()
                            + "\nPhone: " + saved.getCustomerPhone()
                            + "\nAmount: " + saved.getGrandTotal()
                            + "\nOrder ID: " + saved.getOrderNumber());
            return map(saved);
        }


        @Override
        public OrderResponse placeForOwner(CreateOrderRequest request) {

            // Get the business belonging to the logged-in owner
            User user = SecurityUtil.getCurrentUser();

            Business business = businesses.findByOwner(user)
                    .orElseThrow(() -> new BusinessException("Business not found."));

            // Check subscription access and order settings
            requireOrderingAccess(business);
            validateFulfilment(business, request);

            paymentSettings.validate(
                    business,
                    request.getFulfilmentType().name(),
                    request.getPaymentMethod().name()
            );

            // Validate hotel room-service orders
            if (request.getFulfilmentType() == FulfilmentType.ROOM_SERVICE
                    && request.getPaymentMethod() == PaymentMethod.PAY_AT_RECEPTION
                    && hotelGuests.findByBusinessAndRoom_RoomNumberAndCheckedOutAtIsNull(
                    business,
                    request.getRoomNumber()
            ).isEmpty()) {

                throw new BusinessException(
                        "Pay-at-reception room service requires an active checked-in hotel guest for this room."
                );
            }

            // Create order
            CustomerOrder order = new CustomerOrder();

            order.setBusiness(business);

            order.setOrderNumber(
                    "SA" + UUID.randomUUID()
                            .toString()
                            .replace("-", "")
                            .substring(0, 10)
                            .toUpperCase(Locale.ROOT)
            );

            order.setCustomerName(request.getCustomerName().trim());
            order.setCustomerPhone(request.getCustomerPhone().trim());
            order.setCustomerEmail(request.getCustomerEmail());

            order.setFulfilmentType(request.getFulfilmentType());
            order.setPaymentMethod(request.getPaymentMethod());

            order.setTableNumber(request.getTableNumber());
            order.setRoomNumber(request.getRoomNumber());
            order.setDeliveryAddress(request.getDeliveryAddress());
            order.setCustomerNote(request.getCustomerNote());

            BigDecimal subtotal = BigDecimal.ZERO;

            // Add order items
            for (CreateOrderItemRequest line : request.getItems()) {

                int sources =
                        (line.getCatalogId() == null ? 0 : 1)
                                + (line.getServiceId() == null ? 0 : 1)
                                + (line.getPackageId() == null ? 0 : 1);

                if (sources != 1) {
                    throw new BusinessException(
                            "Each order item must reference exactly one catalogue product, service, or service package."
                    );
                }

                CustomerOrderItem item = new CustomerOrderItem();

                BigDecimal unitPrice;
                String itemName;

                // Catalogue product
                if (line.getCatalogId() != null) {

                    Catalog catalog = catalogs
                            .findByIdAndBusiness(line.getCatalogId(), business)
                            .filter(value ->
                                    Boolean.TRUE.equals(value.getActive())
                                            && Boolean.TRUE.equals(value.getAvailable())
                            )
                            .orElseThrow(() ->
                                    new BusinessException("A selected product is unavailable.")
                            );

                    if (line.getVariantId() != null) {

                        CatalogVariant variant = catalogVariants
                                .findByIdAndCatalog(line.getVariantId(), catalog)
                                .filter(v -> Boolean.TRUE.equals(v.getActive()))
                                .orElseThrow(() ->
                                        new BusinessException("The selected size or variety is unavailable.")
                                );

                        unitPrice = variant.getEffectivePrice();

                        item.setCatalogVariant(variant);
                        item.setVariantName(variant.getName());

                        itemName = catalog.getName()
                                + " (" + variant.getName() + ")";

                    } else {

                        unitPrice = catalog.getOfferPrice() != null
                                ? catalog.getOfferPrice()
                                : (catalog.getOriginalPrice() != null
                                ? catalog.getOriginalPrice()
                                : catalog.getPrice());

                        itemName = catalog.getName();
                    }

                    item.setCatalog(catalog);

                }
                // Service
                else if (line.getServiceId() != null) {

                    ServiceOffering service = services
                            .findByIdAndBusinessAndActiveTrueAndAvailableTrue(
                                    line.getServiceId(),
                                    business
                            )
                            .orElseThrow(() ->
                                    new BusinessException("A selected service is unavailable.")
                            );

                    unitPrice = service.getOfferPrice() != null
                            ? service.getOfferPrice()
                            : service.getOriginalPrice();

                    itemName = service.getName();

                    item.setService(service);

                }
                // Service package
                else {

                    ServicePackage servicePackage = packages
                            .findByIdAndBusiness(line.getPackageId(), business)
                            .filter(value -> Boolean.TRUE.equals(value.getActive()))
                            .orElseThrow(() ->
                                    new BusinessException("A selected service package is unavailable.")
                            );

                    unitPrice = servicePackage.getOfferPrice() != null
                            ? servicePackage.getOfferPrice()
                            : servicePackage.getOriginalPrice();

                    itemName = servicePackage.getName();

                    item.setServicePackage(servicePackage);
                }

                if (unitPrice == null
                        || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {

                    throw new BusinessException(
                            "A selected item does not have a valid price."
                    );
                }

                BigDecimal lineTotal = unitPrice.multiply(
                        BigDecimal.valueOf(line.getQuantity())
                );

                item.setItemName(itemName);
                item.setQuantity(line.getQuantity());
                item.setUnitPrice(unitPrice);
                item.setLineTotal(lineTotal);
                item.setNote(line.getNote());

                order.addItem(item);

                subtotal = subtotal.add(lineTotal);
            }

            // Save totals
            order.setSubtotal(subtotal);
            order.setAdditionalCharges(BigDecimal.ZERO);
            order.setGrandTotal(subtotal);

            CustomerOrder saved = orders.save(order);

            // Record owner-created order
            addHistory(
                    saved,
                    OrderStatus.PENDING,
                    user.getMobile() != null ? user.getMobile() : user.getEmail(),
                    "Order created by business owner"
            );

            return map(saved);
        }


        private void validateFulfilment(Business business, CreateOrderRequest request) {
            FulfilmentType fulfilment = request.getFulfilmentType();
            if (!BusinessTypePolicy.supportsFulfilment(business.getBusinessType(), fulfilment.name())) {
                throw new BusinessException("This fulfilment option is not supported for this business type.");
            }
            if (fulfilment == FulfilmentType.DINE_IN && (!business.isDineInEnabled() || blank(request.getTableNumber()))) {
                throw new BusinessException("Dine-in is unavailable or table number is missing.");
            }
            if (fulfilment == FulfilmentType.TAKEAWAY && !business.isTakeawayEnabled()) {
                throw new BusinessException("Takeaway is unavailable.");
            }
            if (fulfilment == FulfilmentType.DELIVERY && (!business.isDeliveryEnabled() || blank(request.getDeliveryAddress()))) {
                throw new BusinessException("Delivery is unavailable or address is missing.");
            }
            if (fulfilment == FulfilmentType.ROOM_SERVICE && (!business.isRoomServiceEnabled() || blank(request.getRoomNumber()))) {
                throw new BusinessException("Room service is unavailable or room number is missing.");
            }
            if (fulfilment == FulfilmentType.SELF_SERVICE && !business.isSelfServiceEnabled()) {
                throw new BusinessException("Self-service is unavailable.");
            }
            if (fulfilment == FulfilmentType.PICKUP && !business.isPickupEnabled()) {
                throw new BusinessException("Pickup is unavailable.");
            }
            if (request.getPaymentMethod() == PaymentMethod.PAY_AT_RECEPTION && fulfilment != FulfilmentType.ROOM_SERVICE) {
                throw new BusinessException("Pay at reception is only available for room service.");
            }
        }

        private void requireOrderingAccess(Business business) {
            if (business.getBusinessType() == BusinessType.HOTEL) {
                featureAccess.requireBusinessFeature(business, "HOTEL_OPERATIONS");
            } else {
                featureAccess.requireBusinessFeature(business, "FULL_ORDERING");
            }
        }

        private boolean blank(String value) {
            return value == null || value.isBlank();
        }

        @Override
        @Transactional(readOnly = true)
        public List<OrderResponse> businessOrders() {
            Business business = businesses.findByOwner(SecurityUtil.getCurrentUser())
                    .orElseThrow(() -> new BusinessException("Business not found."));
            requireOrderingAccess(business);
            return orders.findTop100ByBusinessOrderByCreatedAtDesc(business).stream().map(this::map).toList();
        }

        @Override
        public OrderResponse updateStatus(UUID id, UpdateOrderStatusRequest request) {
            User user = SecurityUtil.getCurrentUser();
            Business business = businesses.findByOwner(user).orElseThrow(() -> new BusinessException("Business not found."));
            requireOrderingAccess(business);
            CustomerOrder order = orders.findByIdAndBusiness(id, business)
                    .orElseThrow(() -> new BusinessException("Order not found."));
            if (!isAllowedTransition(business.getBusinessType(), order, request.getStatus())) {
                throw new BusinessException("Invalid order status transition for this business workflow.");
            }

            order.setStatus(request.getStatus());
            CustomerOrder saved = orders.save(order);

            if (request.getStatus() == OrderStatus.COMPLETED
                    && saved.getFulfilmentType() == FulfilmentType.ROOM_SERVICE
                    && saved.getPaymentMethod() == PaymentMethod.PAY_AT_RECEPTION) {
                HotelGuest guest = hotelGuests.findByBusinessAndRoom_RoomNumberAndCheckedOutAtIsNull(business, saved.getRoomNumber())
                        .orElseThrow(() -> new BusinessException("Active hotel guest for the room could not be found."));
                HotelFolioItem charge = new HotelFolioItem();
                charge.setGuest(guest);
                charge.setDescription("Room service order " + saved.getOrderNumber());
                charge.setAmount(saved.getGrandTotal());
                charge.setReferenceType("ROOM_SERVICE_ORDER");
                charge.setReferenceId(saved.getId().toString());
                hotelFolioItems.save(charge);
            } else if (request.getStatus() == OrderStatus.COMPLETED && saved.getPaymentMethod() != PaymentMethod.ONLINE) {
                // Counter/COD payments are collected at the final fulfilment hand-off.
                saved.setPaymentStatus(PaymentStatus.PAID);
            }

            addHistory(saved, request.getStatus(), user.getMobile() != null ? user.getMobile() : user.getEmail(), request.getNote());
            return map(saved);
        }

        private boolean isAllowedTransition(BusinessType businessType, CustomerOrder order, OrderStatus to) {
            OrderStatus from = order.getStatus();
            if (from == OrderStatus.COMPLETED || from == OrderStatus.CANCELLED || from == OrderStatus.REJECTED) {
                return false;
            }
            if (from == OrderStatus.PENDING) {
                return to == OrderStatus.ACCEPTED || to == OrderStatus.REJECTED;
            }

            boolean preparationWorkflow = businessType == BusinessType.FOOD || businessType == BusinessType.HOTEL;
            boolean delivery = order.getFulfilmentType() == FulfilmentType.DELIVERY;
            boolean pickup = order.getFulfilmentType() == FulfilmentType.PICKUP;

            return switch (from) {
                case ACCEPTED -> preparationWorkflow
                        ? to == OrderStatus.PREPARING
                        : (delivery ? to == OrderStatus.OUT_FOR_DELIVERY : pickup && to == OrderStatus.READY);
                case PREPARING -> delivery ? to == OrderStatus.OUT_FOR_DELIVERY : to == OrderStatus.COMPLETED;
                case READY -> to == OrderStatus.COMPLETED;
                case OUT_FOR_DELIVERY -> to == OrderStatus.COMPLETED;
                default -> false;
            };
        }

        @Override
        @Transactional(readOnly = true)
        public OrderTrackingResponse customerLookup(String qrCode, String orderNumber, String phone) {
            Business business = publicQrBusinessResolver.resolveActiveBusiness(qrCode);
            String supplied = orderNumber == null ? "" : orderNumber.trim();
            CustomerOrder order = orders.findByBusinessAndOrderNumberAndCustomerPhone(business, supplied, phone).orElse(null);
            if (order == null && supplied.matches("[A-Za-z0-9]{6}")) {
                String suffix = supplied.toUpperCase(Locale.ROOT);
                order = orders.findTop100ByBusinessAndCustomerPhoneOrderByCreatedAtDesc(business, phone).stream()
                        .filter(candidate -> candidate.getOrderNumber() != null
                                && candidate.getOrderNumber().replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT).endsWith(suffix))
                        .findFirst().orElse(null);
            }
            if (order == null) throw new BusinessException("Order not found. Check the last 6 characters of your order ID and phone number.");
            return mapTracking(order);
        }

        private void addHistory(CustomerOrder order, OrderStatus status, String actor, String note) {
            OrderStatusHistory entry = new OrderStatusHistory();
            entry.setOrder(order);
            entry.setStatus(status);
            entry.setChangedBy(actor);
            entry.setNote(note);
            history.save(entry);
        }

        private OrderResponse map(CustomerOrder order) {
            Business business = order.getBusiness();
            return OrderResponse.builder()
                    .id(order.getId())
                    .orderNumber(order.getOrderNumber())
                    .businessName(business.getBusinessName())
                    .businessType(business.getBusinessType())
                    .businessPhone(business.getPhone())
                    .businessAddress(business.getAddress())
                    .businessCity(business.getCity())
                    .businessState(business.getState())
                    .businessCountry(business.getCountry())
                    .businessPincode(business.getPincode())
                    .businessLogoUrl(business.getLogoUrl())
                    .customerName(order.getCustomerName())
                    .customerPhone(order.getCustomerPhone())
                    .customerEmail(order.getCustomerEmail())
                    .fulfilmentType(order.getFulfilmentType())
                    .paymentMethod(order.getPaymentMethod())
                    .paymentStatus(order.getPaymentStatus())
                    .status(order.getStatus())
                    .tableNumber(order.getTableNumber())
                    .roomNumber(order.getRoomNumber())
                    .deliveryAddress(order.getDeliveryAddress())
                    .customerNote(order.getCustomerNote())
                    .subtotal(order.getSubtotal())
                    .additionalCharges(order.getAdditionalCharges())
                    .grandTotal(order.getGrandTotal())
                    .createdAt(order.getCreatedAt())
                    .items(mapItems(order))
                    .statusHistory(mapHistory(order, true))
                    .build();
        }

        private OrderTrackingResponse mapTracking(CustomerOrder order) {
            Business business = order.getBusiness();
            return new OrderTrackingResponse(
                    order.getId(), order.getOrderNumber(), business.getBusinessName(), business.getBusinessType(),
                    business.getPhone(), business.getAddress(), business.getCity(), business.getState(), business.getCountry(),
                    business.getPincode(), business.getLogoUrl(), order.getCustomerName(), order.getCustomerPhone(),
                    order.getFulfilmentType(), order.getPaymentMethod(), order.getPaymentStatus(), order.getStatus(),
                    order.getTableNumber(), order.getRoomNumber(), order.getDeliveryAddress(), order.getCustomerNote(),
                    order.getSubtotal(), order.getAdditionalCharges(), order.getGrandTotal(), order.getCreatedAt(),
                    mapItems(order), mapHistory(order, false)
            );
        }

        private List<OrderItemResponse> mapItems(CustomerOrder order) {
            return order.getItems().stream().map(item -> OrderItemResponse.builder()
                    .id(item.getId())
                    .catalogId(item.getCatalog() == null ? null : item.getCatalog().getId())
                    .variantId(item.getCatalogVariant() == null ? null : item.getCatalogVariant().getId())
                    .variantName(item.getVariantName())
                    .serviceId(item.getService() == null ? null : item.getService().getId())
                    .packageId(item.getServicePackage() == null ? null : item.getServicePackage().getId())
                    .itemName(item.getItemName())
                    .quantity(item.getQuantity())
                    .unitPrice(item.getUnitPrice())
                    .lineTotal(item.getLineTotal())
                    .note(item.getNote())
                    .build()).toList();
        }

        private List<OrderStatusHistoryResponse> mapHistory(CustomerOrder order, boolean exposeActor) {
            return history.findByOrder_IdOrderByCreatedAtAsc(order.getId()).stream()
                    .map(entry -> OrderStatusHistoryResponse.builder()
                            .status(entry.getStatus())
                            .changedBy(exposeActor ? entry.getChangedBy() : null)
                            .note(entry.getNote())
                            .createdAt(entry.getCreatedAt())
                            .build()).toList();
        }
    }
