package com.scanaura.common.exception;

import com.scanaura.common.response.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ApiResponse<Object>> handleCustomException(CustomException ex) {
        return ResponseEntity.badRequest().body(new ApiResponse<>(false, ex.getMessage(), null));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleResourceNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(false, ex.getMessage(), null));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidation(MethodArgumentNotValidException ex) {
        String error = ex.getBindingResult().getFieldError() != null
                ? ex.getBindingResult().getFieldError().getDefaultMessage()
                : "Validation failed.";
        return ResponseEntity.badRequest().body(new ApiResponse<>(false, error, null));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Object>> handleBusinessException(BusinessException ex) {
        String message = ex.getMessage();
        HttpStatus status = HttpStatus.BAD_REQUEST;
        if ("EMAIL_NOT_VERIFIED".equals(message)
                || "Your subscription has expired. Please renew your plan.".equalsIgnoreCase(message)
                || "This business is currently unavailable. Please try again later.".equalsIgnoreCase(message)) {
            status = HttpStatus.FORBIDDEN;
        } else if ("Business not found.".equalsIgnoreCase(message)
                || "Subscription not found.".equalsIgnoreCase(message)) {
            status = HttpStatus.NOT_FOUND;
        }
        return ResponseEntity.status(status).body(new ApiResponse<>(false, message, null));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleDataIntegrityViolation(
            DataIntegrityViolationException ex, HttpServletRequest request) {
        String constraint = constraintName(ex);
        log.error("Database constraint rejected {} (constraint={})", request.getRequestURI(),
                constraint == null ? "unknown" : constraint, ex);
        String message = isPublicHotelReservationRequest(request)
                ? "Hotel booking could not be saved. Apply the latest hotel booking schema repair so hotel_reservations.room_id can remain empty until the owner assigns a physical room, then retry the booking."
                : "The request conflicts with existing data. Please refresh and try again.";
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiResponse<>(false, message, null));
    }

    @ExceptionHandler(TransactionSystemException.class)
    public ResponseEntity<ApiResponse<Object>> handleTransactionException(
            TransactionSystemException ex, HttpServletRequest request) {
        String constraint = constraintName(ex);
        log.error("Database transaction could not be committed for {} (constraint={})",
                request.getRequestURI(), constraint == null ? "unknown" : constraint, ex);
        String message = isPublicHotelReservationRequest(request)
                ? "Hotel booking could not be completed because the reservation could not be saved. Apply the latest hotel booking schema repair and try again."
                : "The request could not be saved. Please refresh and try again.";
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiResponse<>(false, message, null));
    }

    private boolean isPublicHotelReservationRequest(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path != null && path.startsWith("/api/public/hotels/")
                && path.contains("/reservations");
    }

    private String constraintName(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof org.hibernate.exception.ConstraintViolationException violation
                    && violation.getConstraintName() != null) {
                return violation.getConstraintName();
            }
        }
        return null;
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGenericException(Exception ex) {
        log.error("Unhandled API error", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, "Unable to complete this request. Please try again.", null));
    }
}
