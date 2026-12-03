package com.scanaura.hotel.dto;
import java.time.LocalDateTime;
import java.util.UUID;
public record HotelGuestDocumentResponse(UUID id, UUID guestId, String guestName, String documentType, String originalFilename, String contentType, Long fileSize, LocalDateTime uploadedAt) {}
