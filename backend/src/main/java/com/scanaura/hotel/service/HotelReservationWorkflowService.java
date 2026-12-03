package com.scanaura.hotel.service;

import com.scanaura.business.entity.Business;
import com.scanaura.business.repository.BusinessRepository;
import com.scanaura.common.enums.BusinessType;
import com.scanaura.common.exception.BusinessException;
import com.scanaura.common.util.SecurityUtil;
import com.scanaura.hotel.dto.*;
import com.scanaura.hotel.entity.*;
import com.scanaura.hotel.enums.*;
import com.scanaura.hotel.repository.*;
import com.scanaura.subscription.service.PlanFeatureAccessService;
import com.scanaura.notification.service.OwnerNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service @RequiredArgsConstructor @Transactional
public class HotelReservationWorkflowService {
    private final BusinessRepository businesses; private final HotelRoomTypeRepository roomTypes; private final HotelRoomRepository rooms;
    private final HotelReservationRepository reservations; private final HotelReservationGuestRepository reservationGuests;
    private final HotelGuestDocumentRepository documents; private final HotelCheckoutRequestRepository checkoutRequests;
    private final HotelSettingsRepository settings; private final HotelPrivateDocumentStorage storage; private final PlanFeatureAccessService featureAccess; private final com.scanaura.payment.service.PaymentSettingsService paymentSettings;
    private final HotelGuestRepository hotelGuests; private final HotelFolioItemRepository folioItems; private final HotelFolioPaymentRepository folioPayments;
    private final OwnerNotificationService ownerNotifications;
    @Value("${scanaura.payment.provider:}") private String paymentProvider;

    private Business ownerBusiness() {
        featureAccess.requireCurrentBusinessFeature("HOTEL_OPERATIONS");
        Business b = businesses.findByOwner(SecurityUtil.getCurrentUser()).orElseThrow(() -> new BusinessException("Business not found."));
        featureAccess.requireBusinessType(b, BusinessType.HOTEL); return b;
    }
    private Business publicBusiness(String slug) {
        Business b = businesses.findByPublicSlugIgnoreCase(slug).filter(Business::getActive).orElseThrow(() -> new BusinessException("Hotel not found."));
        featureAccess.requireBusinessType(b, BusinessType.HOTEL); featureAccess.requireBusinessFeature(b, "HOTEL_OPERATIONS"); return b;
    }

    public HotelRoomTypeResponse createRoomType(CreateHotelRoomTypeRequest req) {
        Business b=ownerBusiness(); HotelRoomType t=new HotelRoomType(); t.setBusiness(b); t.setName(req.name().trim()); t.setDescription(req.description()); t.setBedConfiguration(req.bedConfiguration().trim());
        t.setCapacity(req.capacity()); t.setBedCount(req.bedCount()); t.setPricePerNight(req.pricePerNight());
        t.setImages(cleanStrings(req.images(),4)); t.setFacilities(cleanStrings(req.facilities(),30));
        return roomType(roomTypes.save(t),0);
    }
    @Transactional(readOnly=true) public List<HotelRoomTypeResponse> roomTypes(String slug) {
        return roomTypes(slug, null, null);
    }
    @Transactional(readOnly=true) public List<HotelRoomTypeResponse> roomTypes(String slug, LocalDate checkIn, LocalDate checkOut) {
        Business b=publicBusiness(slug);
        if ((checkIn == null) != (checkOut == null) || (checkIn != null && !checkOut.isAfter(checkIn))) throw new BusinessException("A valid check-in and check-out date range is required.");
        return roomTypes.findByBusinessAndActiveTrueOrderByNameAsc(b).stream()
                .map(t -> roomType(t, checkIn == null ? availableCount(t) : availableCount(t, checkIn, checkOut))).toList();
    }
    @Transactional(readOnly=true) public List<HotelRoomTypeResponse> ownerRoomTypes() {
        Business b=ownerBusiness(); return roomTypes.findByBusinessAndActiveTrueOrderByNameAsc(b).stream().map(t -> roomType(t, availableCount(t))).toList();
    }
    public HotelRoomResponse createPhysicalRoom(CreateHotelPhysicalRoomRequest req) {
        Business b=ownerBusiness(); HotelRoomType type=roomTypes.findByIdAndBusiness(req.roomTypeId(),b).orElseThrow(() -> new BusinessException("Room category not found."));
        HotelRoom room=new HotelRoom(); room.setBusiness(b); room.setCategory(type); room.setRoomNumber(req.roomNumber().trim()); room.setRoomType(type.getName()); room.setFloor(req.floor());
        room.setCapacity(type.getCapacity()); room.setBedCount(type.getBedCount()); room.setPricePerNight(type.getPricePerNight()); room.setAmenities(String.join(", ", type.getFacilities())); room.setImageUrl(type.getImages().isEmpty()?null:type.getImages().get(0));
        return mapRoom(rooms.save(room));
    }
    public List<HotelRoomResponse> createPhysicalRooms(CreateHotelPhysicalRoomsRequest req) {
        Business b = ownerBusiness();
        HotelRoomType type = roomTypes.findByIdAndBusiness(req.roomTypeId(), b)
                .orElseThrow(() -> new BusinessException("Room category not found."));
        LinkedHashSet<String> numbers = new LinkedHashSet<>();
        for (String raw : req.roomNumbers()) {
            String number = raw == null ? "" : raw.trim();
            if (number.isBlank()) throw new BusinessException("Room numbers cannot be blank.");
            if (!numbers.add(number.toUpperCase(Locale.ROOT))) throw new BusinessException("Duplicate room number in this request: " + number);
            if (rooms.existsByBusinessAndRoomNumber(b, number)) throw new BusinessException("Room " + number + " already exists in this hotel.");
        }
        List<HotelRoom> entities = numbers.stream().map(number -> {
            HotelRoom room = new HotelRoom();
            room.setBusiness(b); room.setCategory(type); room.setRoomNumber(number); room.setRoomType(type.getName());
            room.setFloor(req.floor()); room.setCapacity(type.getCapacity()); room.setBedCount(type.getBedCount());
            room.setPricePerNight(type.getPricePerNight()); room.setAmenities(String.join(", ", type.getFacilities()));
            room.setImageUrl(type.getImages().isEmpty() ? null : type.getImages().get(0));
            return room;
        }).toList();
        return rooms.saveAll(entities).stream().map(this::mapRoom).toList();
    }

    public HotelSettingsResponse updateSettings(HotelSettingsRequest req) {
        Business b=ownerBusiness();
        // Hotel checkout is normally the following day, so its clock time can be earlier than check-in (11:00 AM vs 12:00 PM).
        HotelSettings value=settings.findByBusiness(b).orElseGet(() -> { HotelSettings s=new HotelSettings(); s.setBusiness(b); return s; });
        value.setCheckInTime(req.checkInTime()); value.setCheckOutTime(req.checkOutTime()); value.setRequireGuestDocuments(req.requireGuestDocuments()); value.setEarlyCheckInGraceMinutes(req.earlyCheckInGraceMinutes()); value.setLateCheckOutGraceMinutes(req.lateCheckOutGraceMinutes()); return mapSettings(settings.save(value), b);
    }
    @Transactional(readOnly=true) public HotelSettingsResponse getSettings(String slug) {
        Business b=publicBusiness(slug); HotelSettings value=settings.findByBusiness(b).orElse(null);
        return value == null
                ? new HotelSettingsResponse(java.time.LocalTime.NOON, java.time.LocalTime.of(11,0), true, 0, 0, paymentSettings.publicSettings(b).options())
                : mapSettings(value, b);
    }
    @Transactional(readOnly=true) public HotelSettingsResponse ownerSettings() {
        Business b=ownerBusiness(); HotelSettings value=settings.findByBusiness(b).orElse(null);
        return value == null
                ? new HotelSettingsResponse(java.time.LocalTime.NOON, java.time.LocalTime.of(11,0), true, 0, 0, paymentSettings.publicSettings(b).options())
                : mapSettings(value, b);
    }

    public HotelReservationResponse requestReservation(String slug, CreateHotelReservationV2Request req) {
        Business b=publicBusiness(slug); LocalDate today=LocalDate.now();
        if (!HotelDateRules.isValidStay(req.checkInDate(), req.checkOutDate(), today)) throw new BusinessException("Check-out must be after check-in and check-in cannot be in the past.");
        HotelRoomType type=roomTypes.lockByIdAndBusiness(req.roomTypeId(),b).filter(t -> Boolean.TRUE.equals(t.getActive())).orElseThrow(() -> new BusinessException("Room category not found."));
        int guests=req.guests().size(); if(req.guests().get(0).phone()==null || req.guests().get(0).phone().isBlank()) throw new BusinessException("Primary guest phone number is required."); if (guests>type.getCapacity()) throw new BusinessException("Guest count exceeds the room category capacity.");
        // The request is intentionally unassigned until the owner approves it.
        // Count active physical inventory while holding write locks so simultaneous
        // requests cannot both consume the last room. The room_id column must be nullable.
        List<HotelRoom> physical = rooms.lockBookableRoomsByCategory(b, type);
        long totalRoomCount = physical.size();
        if (totalRoomCount == 0) {
            throw new BusinessException("This room category has no active physical rooms yet. Please contact the hotel.");
        }
        long activeRequests = reservations.countOverlappingByRoomType(type, req.checkInDate(), req.checkOutDate(),
                List.of(HotelReservationStatus.REJECTED, HotelReservationStatus.CANCELLED,
                        HotelReservationStatus.CHECKED_OUT, HotelReservationStatus.NO_SHOW));
        if (activeRequests >= totalRoomCount) {
            throw new BusinessException("No room is available for the selected dates. Please choose different dates or another room category.");
        }
        long nights = ChronoUnit.DAYS.between(req.checkInDate(), req.checkOutDate());
        HotelReservation reservation = new HotelReservation();
        reservation.setBusiness(b);
        reservation.setRoomType(type);
        // Physical room assignment is intentionally deferred until owner approval.
        // The database column hotel_reservations.room_id must therefore be nullable.
        reservation.setRoom(null);
        reservation.setGuestName(req.guests().get(0).name().trim());
        reservation.setGuestPhone(req.guests().get(0).phone().trim());
        reservation.setCheckInDate(req.checkInDate());
        reservation.setCheckOutDate(req.checkOutDate());
        reservation.setGuestCount(guests);
        reservation.setCustomerNotes(req.customerNotes());
        reservation.setQuotedTotal(type.getPricePerNight().multiply(BigDecimal.valueOf(nights)));
        reservation.setPaymentMethod(null);
        reservation.setPaymentStatus("PENDING");

        // Flush the parent before inserting its guests. This makes a stale room_id
        // NOT NULL constraint fail here (and appear in logs) rather than later at
        // transaction commit, where it was difficult to identify the failing row.
        HotelReservation saved = reservations.saveAndFlush(reservation);
        List<HotelReservationGuest> guestEntities = new ArrayList<>();
        for (int i = 0; i < req.guests().size(); i++) {
            var guestRequest = req.guests().get(i);
            HotelReservationGuest guest = new HotelReservationGuest();
            guest.setReservation(saved);
            guest.setName(guestRequest.name().trim());
            guest.setPhone(guestRequest.phone() == null || guestRequest.phone().isBlank()
                    ? null : guestRequest.phone().trim());
            guest.setDocumentType(guestRequest.documentType());
            guest.setPrimaryGuest(i == 0);
            guest.setGuestOrder(i);
            guestEntities.add(guest);
        }
        reservationGuests.saveAllAndFlush(guestEntities);
        ownerNotifications.notifyOwner(b, "New hotel reservation " + saved.getReferenceCode(),
                "A new reservation request has been received.\nGuest: " + saved.getGuestName()
                        + "\nPhone: " + saved.getGuestPhone()
                        + "\nDates: " + saved.getCheckInDate() + " to " + saved.getCheckOutDate()
                        + "\nReference: " + saved.getReferenceCode());
        return mapReservation(saved);
    }

    public HotelReservationResponse assignAndApprove(UUID reservationId, AssignHotelRoomRequest req) {
        Business b=ownerBusiness(); HotelReservation r=reservations.findByIdAndBusiness(reservationId,b).orElseThrow(() -> new BusinessException("Reservation not found."));
        if(r.getStatus()!=HotelReservationStatus.PENDING) throw new BusinessException("Only pending reservations can be approved.");
        boolean documentsRequired = settings.findByBusiness(b).map(HotelSettings::getRequireGuestDocuments).orElse(true);
        if (documentsRequired) {
            List<HotelReservationGuest> guests = reservationGuests.findByReservation_IdOrderByGuestOrderAsc(r.getId());
            if (guests.stream().anyMatch(g -> !documents.existsByGuest_Id(g.getId()))) throw new BusinessException("Every guest must have an identity document uploaded before approval.");
        }
        HotelRoom room=rooms.lockByIdAndBusiness(req.roomId(),b).orElseThrow(() -> new BusinessException("Physical room not found."));
        if(room.getCategory()==null || r.getRoomType()==null || !room.getCategory().getId().equals(r.getRoomType().getId())) throw new BusinessException("Selected physical room does not belong to the requested room category.");
        if(!Boolean.TRUE.equals(room.getActive()) || (room.getStatus()!=HotelRoomStatus.AVAILABLE && room.getStatus()!=HotelRoomStatus.RESERVED) || reservations.hasOverlap(room,r.getCheckInDate(),r.getCheckOutDate(),List.of(HotelReservationStatus.REJECTED,HotelReservationStatus.CANCELLED,HotelReservationStatus.CHECKED_OUT,HotelReservationStatus.NO_SHOW))) throw new BusinessException("Selected room is no longer available for these dates.");
        r.setRoom(room); room.setStatus(HotelRoomStatus.RESERVED); r.setStatus(HotelReservationStatus.CONFIRMED); r.setPaymentMethod(null); r.setPaymentStatus("PENDING"); r.setDecisionNote(req.note()); return mapReservation(reservations.save(r));
    }
    public HotelReservationResponse reject(UUID reservationId, String note) {
        Business b=ownerBusiness(); HotelReservation r=reservations.findByIdAndBusiness(reservationId,b).orElseThrow(() -> new BusinessException("Reservation not found."));
        if(r.getStatus()!=HotelReservationStatus.PENDING) throw new BusinessException("Only pending reservations can be rejected."); r.setStatus(HotelReservationStatus.REJECTED); r.setDecisionNote(note); return mapReservation(r);
    }
    public HotelReservationResponse selectPaymentMethod(String slug, String reservationId, String phone, String method) {
        Business b=publicBusiness(slug); HotelReservation r=findPublicReservation(b,reservationId,phone);
        if(r.getStatus()!=HotelReservationStatus.CONFIRMED) throw new BusinessException("Payment can be selected only after the hotel approves the booking.");
        paymentSettings.validate(b, "ROOM_RESERVATION", method);
        r.setPaymentMethod(method.trim().toUpperCase(Locale.ROOT));
        if("PAY_AT_RECEPTION".equalsIgnoreCase(method)) r.setPaymentStatus("PENDING");
        return mapReservation(r);
    }
    @Transactional(readOnly=true) public List<HotelReservationResponse> ownerReservations() {
        Business b=ownerBusiness(); return reservations.findByBusinessOrderByCreatedAtDesc(b).stream().map(this::mapReservation).toList();
    }
    @Transactional(readOnly=true) public List<HotelGuestDocumentResponse> reservationDocuments(UUID reservationId) {
        Business b=ownerBusiness();
        HotelReservation reservation=reservations.findByIdAndBusiness(reservationId,b).orElseThrow(() -> new BusinessException("Reservation not found."));
        return documents.findByGuest_Reservation_IdOrderByCreatedAtAsc(reservationId).stream()
                .map(d -> new HotelGuestDocumentResponse(d.getId(), d.getGuest().getId(), d.getGuest().getName(), d.getGuest().getDocumentType(), d.getOriginalFilename(), d.getContentType(), d.getFileSize(), d.getCreatedAt())).toList();
    }
    @Transactional(readOnly=true) public HotelReservationTrackingResponse track(String slug, String reservationId, String phone) {
        Business b=publicBusiness(slug); HotelReservation r=findPublicReservation(b,reservationId,phone);
        List<HotelReservationGuestResponse> guestDetails = reservationGuests.findByReservation_IdOrderByGuestOrderAsc(r.getId()).stream()
                .map(g -> new HotelReservationGuestResponse(g.getId(), g.getName(), g.getPhone(), g.getDocumentType(), g.getPrimaryGuest(), documents.existsByGuest_Id(g.getId()))).toList();
        return new HotelReservationTrackingResponse(r.getId(),r.getReferenceCode(),r.getStatus().name(),r.getRoomType()!=null?r.getRoomType().getName():r.getRoom()!=null?r.getRoom().getRoomType():"",r.getRoom()==null?null:r.getRoom().getRoomNumber(),r.getGuestName(),r.getCheckInDate(),r.getCheckOutDate(),r.getQuotedTotal(),r.getCheckedInAt(),r.getCheckedOutAt(),r.getPaymentMethod(),r.getPaymentStatus(),guestDetails);
    }
    public void requestCheckout(String slug, String reservationId, String phone) {
        Business b=publicBusiness(slug); HotelReservation r=findPublicReservation(b,reservationId,phone);
        if(r.getStatus()!=HotelReservationStatus.CHECKED_IN) throw new BusinessException("Only checked-in reservations can request checkout.");
        if(checkoutRequests.existsByReservation_IdAndStatus(r.getId(),HotelCheckoutRequestStatus.PENDING)) throw new BusinessException("A checkout request is already pending.");
        HotelCheckoutRequest request=new HotelCheckoutRequest(); request.setReservation(r); request.setRequestedAt(LocalDateTime.now()); checkoutRequests.save(request); r.setStatus(HotelReservationStatus.CHECKOUT_REQUESTED);
        ownerNotifications.notifyOwner(b, "Hotel checkout requested " + r.getReferenceCode(),
                "A guest has requested checkout.\nGuest: " + r.getGuestName()
                        + "\nRoom: " + (r.getRoom() == null ? "Not assigned" : r.getRoom().getRoomNumber())
                        + "\nReference: " + r.getReferenceCode());
    }
    @Transactional(readOnly=true) public List<HotelCheckoutRequestResponse> pendingCheckoutRequests() {
        Business b=ownerBusiness(); return checkoutRequests.findByReservation_Business_IdAndStatusOrderByCreatedAtDesc(b.getId(),HotelCheckoutRequestStatus.PENDING).stream().map(this::mapCheckout).toList();
    }
    public HotelCheckoutRequestResponse decideCheckout(UUID requestId, boolean approve, String note) {
        Business b=ownerBusiness(); HotelCheckoutRequest request=checkoutRequests.findByIdAndReservation_Business_Id(requestId,b.getId()).orElseThrow(() -> new BusinessException("Checkout request not found."));
        if(request.getStatus()!=HotelCheckoutRequestStatus.PENDING) throw new BusinessException("Checkout request has already been processed.");
        HotelReservation r=request.getReservation();
        HotelGuest checkedInGuest = null;
        if (approve) {
            checkedInGuest = hotelGuests.findByReservation_Id(r.getId()).orElseThrow(() -> new BusinessException("Checked-in guest record not found."));
            BigDecimal due = folioItems.findByGuest_IdOrderByCreatedAtAsc(checkedInGuest.getId()).stream()
                    .filter(item -> item.getStatus()==HotelFolioStatus.OPEN)
                    .map(HotelFolioItem::getAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (due.compareTo(BigDecimal.ZERO)>0) throw new BusinessException("First clear all pending dues before checkout.");
        }
        request.setStatus(approve?HotelCheckoutRequestStatus.APPROVED:HotelCheckoutRequestStatus.REJECTED); request.setDecidedAt(LocalDateTime.now()); request.setOwnerNote(note);
        if(approve){ LocalDateTime now=LocalDateTime.now(); r.setCheckedOutAt(now); r.setStatus(HotelReservationStatus.CHECKED_OUT); checkedInGuest.setCheckedOutAt(now); if(r.getRoom()!=null) r.getRoom().setStatus(HotelRoomStatus.CLEANING); } else { r.setStatus(HotelReservationStatus.CHECKED_IN); }
        return mapCheckout(request);
    }
    public HotelGuestDocument uploadGuestDocument(String slug, UUID reservationId, String phone, UUID guestId, MultipartFile file) {
        Business b=publicBusiness(slug); HotelReservation r=reservations.findByIdAndBusiness(reservationId,b).filter(x -> safeEquals(x.getGuestPhone(),phone)).orElseThrow(() -> new BusinessException("Reservation not found for the supplied details."));
        if(r.getStatus()!=HotelReservationStatus.PENDING) throw new BusinessException("Documents can only be added while a reservation is pending approval.");
        HotelReservationGuest guest=reservationGuests.findById(guestId).filter(x -> x.getReservation().getId().equals(r.getId())).orElseThrow(() -> new BusinessException("Guest not found for this reservation."));
        String key=storage.save(file); HotelGuestDocument doc=new HotelGuestDocument(); doc.setGuest(guest); doc.setStorageKey(key); doc.setOriginalFilename(safeFilename(file.getOriginalFilename())); doc.setContentType(file.getContentType()); doc.setFileSize(file.getSize());
        try { return documents.save(doc); } catch (RuntimeException ex) { storage.delete(key); throw ex; }
    }
    @Transactional(readOnly=true) public Resource ownerDocument(UUID documentId) {
        Business b=ownerBusiness(); HotelGuestDocument doc=documents.findByIdAndGuest_Reservation_Business_Id(documentId, b.getId()).orElse(null);
        // Query by business ownership without exposing the private storage key in any DTO.
        if(doc==null || !doc.getGuest().getReservation().getBusiness().getId().equals(b.getId())) throw new BusinessException("Document not found.");
        java.nio.file.Path path=storage.resolve(doc.getStorageKey()); if(!Files.exists(path)) throw new BusinessException("Document file is missing."); return new FileSystemResource(path);
    }
    public void markRoomClean(UUID roomId) { HotelRoom room=rooms.findByIdAndBusiness(roomId,ownerBusiness()).orElseThrow(() -> new BusinessException("Room not found.")); if(room.getStatus()!=HotelRoomStatus.CLEANING) throw new BusinessException("Only rooms in cleaning status can be marked available."); room.setStatus(HotelRoomStatus.AVAILABLE); }

    private long availableCount(HotelRoomType type) { return rooms.findByBusinessOrderByRoomNumberAsc(type.getBusiness()).stream().filter(r -> r.getCategory()!=null && r.getCategory().getId().equals(type.getId()) && r.getActive() && r.getStatus()==HotelRoomStatus.AVAILABLE).count(); }
    private long availableCount(HotelRoomType type, LocalDate checkIn, LocalDate checkOut) {
        long inventory = rooms.findByBusinessOrderByRoomNumberAsc(type.getBusiness()).stream()
                .filter(r -> r.getCategory()!=null && r.getCategory().getId().equals(type.getId()) && r.getActive())
                .filter(r -> r.getStatus()!=HotelRoomStatus.BLOCKED && r.getStatus()!=HotelRoomStatus.MAINTENANCE)
                .count();
        long reserved = reservations.countOverlappingByRoomType(type, checkIn, checkOut,
                List.of(HotelReservationStatus.REJECTED, HotelReservationStatus.CANCELLED, HotelReservationStatus.CHECKED_OUT, HotelReservationStatus.NO_SHOW));
        return Math.max(0, inventory - reserved);
    }
    private HotelRoomTypeResponse roomType(HotelRoomType t,long available) { return new HotelRoomTypeResponse(t.getId(),t.getName(),t.getDescription(),t.getBedConfiguration(),t.getCapacity(),t.getBedCount(),t.getPricePerNight(),List.copyOf(t.getImages()),List.copyOf(t.getFacilities()),available); }
    private HotelRoomResponse mapRoom(HotelRoom r) { return new HotelRoomResponse(r.getId(),r.getRoomNumber(),r.getCategory()!=null?r.getCategory().getName():r.getRoomType(),r.getFloor(),r.getCapacity(),r.getBedCount(),r.getPricePerNight(),r.getAmenities(),r.getImageUrl(),r.getStatus(),r.getActive()); }
    private HotelReservation findPublicReservation(Business business, String identifier, String phone) {
        if (identifier == null || identifier.isBlank() || phone == null || phone.isBlank()) {
            throw new BusinessException("Enter the reservation reference and primary guest phone number.");
        }
        String key = identifier.trim().toUpperCase(Locale.ROOT);
        if (key.matches("[0-9A-F]{8}-[0-9A-F]{4}-[0-9A-F]{4}-[0-9A-F]{4}-[0-9A-F]{12}")) {
            try {
                return reservations.findByIdAndBusiness(UUID.fromString(key), business)
                        .filter(r -> safeEquals(r.getGuestPhone(), phone))
                        .orElseThrow(() -> new BusinessException("Reservation not found for the supplied details."));
            } catch (IllegalArgumentException ignored) { }
        }
        if (key.matches("[A-Z]{2}-[A-Z0-9]{6,8}")) {
            return reservations.findByReferenceCodeAndBusiness(key, business)
                    .filter(r -> safeEquals(r.getGuestPhone(), phone))
                    .orElseThrow(() -> new BusinessException("Reservation not found for the supplied details."));
        }
        // Last-six lookup is accepted for a short code; phone + business scope prevents cross-customer disclosure.
        if (key.matches("[A-Z0-9]{6}")) {
            return reservations.findTop100ByBusinessAndGuestPhoneOrderByCreatedAtDesc(business, phone).stream()
                    .filter(r -> r.getReferenceCode() != null && r.getReferenceCode().replace("-", "").endsWith(key))
                    .findFirst().orElseThrow(() -> new BusinessException("Reservation not found for the supplied details."));
        }
        throw new BusinessException("Enter the short reservation reference shown on your booking confirmation.");
    }

    private HotelReservationResponse mapReservation(HotelReservation r) { List<HotelReservationGuestResponse> guests=reservationGuests.findByReservation_IdOrderByGuestOrderAsc(r.getId()).stream().map(g -> new HotelReservationGuestResponse(g.getId(),g.getName(),g.getPhone(),g.getDocumentType(),g.getPrimaryGuest(),documents.existsByGuest_Id(g.getId()))).toList(); return new HotelReservationResponse(r.getId(),r.getReferenceCode(),r.getRoom()==null?null:r.getRoom().getRoomNumber(),r.getRoomType()!=null?r.getRoomType().getName():r.getRoom()!=null?r.getRoom().getRoomType():null,r.getGuestName(),r.getGuestPhone(),r.getGuestEmail(),r.getCheckInDate(),r.getCheckOutDate(),r.getGuestCount(),r.getQuotedTotal(),r.getStatus(),r.getCustomerNotes(),r.getDecisionNote(),r.getPaymentMethod(),r.getPaymentStatus(),guests); }
    private HotelCheckoutRequestResponse mapCheckout(HotelCheckoutRequest r) {
        HotelReservation reservation = r.getReservation();
        BigDecimal roomCharges = reservation.getQuotedTotal() == null ? BigDecimal.ZERO : reservation.getQuotedTotal();
        BigDecimal additional = BigDecimal.ZERO; BigDecimal paid = BigDecimal.ZERO;
        HotelGuest guest = hotelGuests.findByReservation_Id(reservation.getId()).orElse(null);
        if (guest != null) {
            additional = folioItems.findByGuest_IdOrderByCreatedAtAsc(guest.getId()).stream()
                    .filter(item -> item.getStatus() != HotelFolioStatus.VOID && !"ROOM_CHARGE".equals(item.getReferenceType()))
                    .map(HotelFolioItem::getAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
            paid = folioPayments.findByGuest_IdOrderByReceivedAtAsc(guest.getId()).stream()
                    .map(HotelFolioPayment::getAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        BigDecimal balance = roomCharges.add(additional).subtract(paid).max(BigDecimal.ZERO);
        return new HotelCheckoutRequestResponse(r.getId(), reservation.getId(), guest == null ? null : guest.getId(), reservation.getGuestName(),
                reservation.getRoom()==null?null:reservation.getRoom().getRoomNumber(), r.getStatus(), r.getRequestedAt(), r.getOwnerNote(), roomCharges, additional, paid, balance);
    }
    private HotelSettingsResponse mapSettings(HotelSettings s, Business b) { return new HotelSettingsResponse(s.getCheckInTime(),s.getCheckOutTime(),s.getRequireGuestDocuments(),s.getEarlyCheckInGraceMinutes(),s.getLateCheckOutGraceMinutes(),paymentSettings.publicSettings(b).options()); }
    private static boolean safeEquals(String a,String b) { return a!=null&&b!=null&&a.trim().equals(b.trim()); }
    private static String safeFilename(String value) { if(value==null) return "document"; String safe=value.replaceAll("[^A-Za-z0-9._-]","_"); return safe.substring(0,Math.min(180,safe.length())); }
    private static List<String> cleanStrings(List<String> input, int max) {
        if (input == null) return new ArrayList<>();
        if (input.size() > max) throw new BusinessException("Too many items were submitted.");
        LinkedHashSet<String> values = new LinkedHashSet<>();
        for (String value : input) {
            if (value == null || value.isBlank()) continue;
            values.add(value.trim());
        }
        return new ArrayList<>(values);
    }
}
