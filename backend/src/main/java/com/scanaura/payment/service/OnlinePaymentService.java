package com.scanaura.payment.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.scanaura.business.entity.Business;
import com.scanaura.business.repository.BusinessRepository;
import com.scanaura.common.exception.BusinessException;
import com.scanaura.common.util.SecurityUtil;
import com.scanaura.ordering.entity.CustomerOrder;
import com.scanaura.ordering.enums.PaymentMethod;
import com.scanaura.ordering.enums.PaymentStatus;
import com.scanaura.ordering.repository.CustomerOrderRepository;
import com.scanaura.payment.dto.*;
import com.scanaura.payment.entity.OnlinePaymentAttempt;
import com.scanaura.payment.repository.OnlinePaymentAttemptRepository;
import com.scanaura.payment.repository.OnlinePaymentWebhookReceiptRepository;
import com.scanaura.payment.entity.OnlinePaymentWebhookReceipt;
import com.scanaura.publicapi.service.PublicQrBusinessResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service @RequiredArgsConstructor @Transactional
public class OnlinePaymentService {
    private final OnlinePaymentAttemptRepository attempts;
    private final OnlinePaymentWebhookReceiptRepository webhookReceipts;
    private final CustomerOrderRepository orders;
    private final BusinessRepository businesses;
    private final PublicQrBusinessResolver qrResolver;
    private final ObjectMapper mapper;
    @Value("${scanaura.payment.youpi.api-url:}") private String apiUrl;
    private final UpiGatewayCredentialService upiGatewayCredentials;
    @Value("${scanaura.payment.youpi.return-url:https://scanaura.in/payment-return}") private String returnUrl;

    public boolean configured() { return present(apiUrl); }

    public OnlinePaymentResponse start(String qr, UUID orderId, StartOnlinePaymentRequest request) {
        Business business = qrResolver.resolveActiveBusiness(qr);
        if (!configured()) throw new BusinessException("Online payments are not configured. Please contact the business.");
        UpiGatewayCredentialService.PlainCredentials merchant = upiGatewayCredentials.forBusiness(business);
        CustomerOrder order = orders.findByIdAndBusinessAndCustomerPhoneForUpdate(orderId, business, request.customerPhone().trim())
                .orElseThrow(() -> new BusinessException("Order not found for this phone number."));
        if (order.getPaymentMethod() != PaymentMethod.ONLINE) throw new BusinessException("This order was not placed for online payment.");
        if (order.getPaymentStatus() == PaymentStatus.PAID) throw new BusinessException("This order is already paid.");
        OnlinePaymentAttempt existing = attempts.findTopByOrderOrderByCreatedAtDesc(order).orElse(null);
        if (existing != null && ("INITIATED".equals(existing.getStatus()) || "PENDING_VERIFICATION".equals(existing.getStatus())
                || "OBSERVED_NOT_SETTLED".equals(existing.getStatus())) && present(existing.getCheckoutUrl())) return map(existing);

        String amount = order.getGrandTotal().setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
        String idempotency = "scanaura-" + order.getId() + "-" + UUID.randomUUID();
        JsonNode response;
        try {
            response = RestClient.create(apiUrl.replaceAll("/+$", "")).post().uri("/api/v1/payments")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("X-Merchant-Id", merchant.merchantId())
                    .header("X-Merchant-Key", merchant.merchantApiKey())
                    .header("Idempotency-Key", idempotency)
                    .body(mapper.createObjectNode().put("orderId", order.getOrderNumber())
                            .put("amount", amount).put("currency", "INR").put("method", "MANUAL_UPI")
                            .put("returnUrl", returnUrl).put("description", "ScanAura order " + order.getOrderNumber())
                            .set("metadata", mapper.createObjectNode().put("scanAuraOrderId", order.getId().toString())))
                    .retrieve().body(JsonNode.class);
        } catch (RestClientResponseException ex) {
            int status = ex.getStatusCode().value();
            String message = switch (status) {
                case 400 -> "The UPI gateway rejected the payment details. Check the merchant setup and order amount.";
                case 401, 403 -> "The business UPI merchant credentials were rejected. Reconnect the merchant account in Payment Settings.";
                case 409 -> "The gateway reports an existing or conflicting payment session. Refresh the order payment status before retrying.";
                case 429 -> "The UPI gateway is receiving too many requests. Please retry in a moment.";
                case 503 -> "The UPI gateway is temporarily unavailable. Please choose another payment method or try later.";
                default -> "The UPI gateway could not start checkout (HTTP " + status + "). Please retry later.";
            };
            throw new BusinessException(message);
        } catch (Exception ex) {
            throw new BusinessException("Payment gateway could not start checkout because of a network or configuration error. Please retry or choose another payment method.");
        }
        if (response == null || !response.hasNonNull("paymentId") || !response.hasNonNull("checkoutUrl"))
            throw new BusinessException("Payment gateway returned an incomplete checkout response.");
        String checkout = response.path("checkoutUrl").asText();
        if (!checkout.startsWith("https://") && !checkout.startsWith("http://localhost"))
            throw new BusinessException("Payment gateway returned an invalid checkout URL.");
        OnlinePaymentAttempt attempt = new OnlinePaymentAttempt();
        attempt.setOrder(order); attempt.setProvider("YOUPI_MANUAL_UPI");
        attempt.setProviderPaymentId(response.path("paymentId").asText());
        attempt.setProviderOrderId(response.path("orderId").asText(order.getOrderNumber()));
        attempt.setWebhookSecretSnapshotEncrypted(upiGatewayCredentials.encryptSnapshot(merchant.webhookSecret()));
        attempt.setCheckoutUrl(checkout);
        attempt.setStatus("INITIATED");
        order.setPaymentStatus(PaymentStatus.INITIATED);
        return map(attempts.save(attempt));
    }

    @Transactional(readOnly = true)
    public OnlinePaymentResponse customerStatus(String qr, UUID orderId, String phone) {
        Business business = qrResolver.resolveActiveBusiness(qr);
        CustomerOrder order = orders.findByIdAndBusinessAndCustomerPhone(orderId, business, phone == null ? "" : phone.trim())
                .orElseThrow(() -> new BusinessException("Order not found for this phone number."));
        return attempts.findTopByOrderOrderByCreatedAtDesc(order).map(this::map)
                .orElseThrow(() -> new BusinessException("No online payment attempt exists for this order."));
    }

    @Transactional(readOnly = true)
    public List<OnlinePaymentResponse> listForOwner() {
        Business business = businesses.findByOwner(SecurityUtil.getCurrentUser()).orElseThrow(() -> new BusinessException("Business not found."));
        return attempts.findByOrder_BusinessOrderByCreatedAtDesc(business).stream().map(this::map).toList();
    }

    public OnlinePaymentResponse reviewPaid(UUID id, ReviewOnlinePaymentRequest request) {
        Business business = businesses.findByOwner(SecurityUtil.getCurrentUser()).orElseThrow(() -> new BusinessException("Business not found."));
        OnlinePaymentAttempt attempt = attempts.findByIdForUpdate(id).filter(a -> a.getOrder().getBusiness().getId().equals(business.getId()))
                .orElseThrow(() -> new BusinessException("Payment not found."));
        if (attempt.getOrder().getPaymentStatus() == PaymentStatus.PAID) return map(attempt);
        if (!"PENDING_VERIFICATION".equals(attempt.getStatus()) && !"OBSERVED_NOT_SETTLED".equals(attempt.getStatus()))
            throw new BusinessException("Only payments awaiting bank verification can be confirmed.");
        // Explicit owner action after checking the receiving bank statement. Never auto-confirm from webhook/UTR.
        attempt.setStatus("VERIFIED_BY_MERCHANT"); attempt.setReviewNote(request.bankVerificationNote().trim());
        attempt.getOrder().setPaymentStatus(PaymentStatus.PAID);
        return map(attempts.save(attempt));
    }

    public void acceptWebhook(byte[] rawBody, String signature, String deliveryId, String eventHeader) {
        try {
            JsonNode body = mapper.readTree(rawBody);
            String bodyEvent = body.path("event").asText("");
            String event = present(bodyEvent) ? bodyEvent : (eventHeader == null ? "" : eventHeader);
            if (present(eventHeader) && present(bodyEvent) && !eventHeader.equals(bodyEvent))
                throw new BusinessException("Payment webhook event header does not match its signed payload.");
            if (!java.util.Set.of("OBSERVED_SUCCESS", "MANUAL_REVIEW", "RECONCILED", "SUCCESS", "FAILED", "EXPIRED", "CANCELLED").contains(event))
                throw new BusinessException("Payment webhook contains an unsupported event type.");
            String providerId = body.path("paymentId").asText();
            if (!present(deliveryId) || !present(providerId)) throw new BusinessException("Payment webhook is missing its delivery or payment identifier.");
            OnlinePaymentAttempt attempt = attempts.findByProviderPaymentIdForUpdate(providerId).orElse(null);
            if (attempt == null) return; // Unknown/out-of-scope provider event: acknowledge without mutating an order.
            String merchantWebhookSecret = upiGatewayCredentials.decryptSnapshot(attempt.getWebhookSecretSnapshotEncrypted());
            if (!validSignature(rawBody, signature, merchantWebhookSecret)) throw new BusinessException("Invalid payment webhook signature.");
            String orderNumber = body.path("orderId").asText();
            long amountPaise = body.path("amountPaise").asLong(-1L);
            long expectedPaise = attempt.getOrder().getGrandTotal().movePointRight(2).setScale(0, java.math.RoundingMode.HALF_UP).longValueExact();
            String currency = body.path("currency").asText("");
            String method = body.path("method").asText("");
            if (!attempt.getProviderOrderId().equals(orderNumber) || amountPaise != expectedPaise
                    || !"INR".equalsIgnoreCase(currency) || !("UPI".equalsIgnoreCase(method) || "MANUAL_UPI".equalsIgnoreCase(method))) {
                throw new BusinessException("Payment webhook does not match the expected ScanAura order and amount.");
            }
            if (present(deliveryId)) {
                if (webhookReceipts.existsByDeliveryId(deliveryId)) return;
                OnlinePaymentWebhookReceipt receipt = new OnlinePaymentWebhookReceipt();
                receipt.setDeliveryId(deliveryId); receipt.setProviderPaymentId(providerId); receipt.setEventName(event);
                try { webhookReceipts.saveAndFlush(receipt); }
                catch (org.springframework.dao.DataIntegrityViolationException duplicateDelivery) { return; }
            }
            attempt.setGatewayDeliveryId(deliveryId); attempt.setGatewayEvent(event);
            if (attempt.getOrder().getPaymentStatus() == PaymentStatus.PAID) {
                // Late or replayed provider events must never downgrade a manually verified order.
                attempts.save(attempt);
                return;
            }
            String utr = body.path("utr").asText(null); if (present(utr)) attempt.setUtr(utr);
            if ("MANUAL_REVIEW".equals(event) || "RECONCILED".equals(event) || "SUCCESS".equals(event)) attempt.setStatus("PENDING_VERIFICATION");
            else if ("OBSERVED_SUCCESS".equals(event)) attempt.setStatus("OBSERVED_NOT_SETTLED");
            else if ("FAILED".equals(event) || "EXPIRED".equals(event) || "CANCELLED".equals(event)) {
                attempt.setStatus(event);
                OnlinePaymentAttempt latest = attempts.findTopByOrderOrderByCreatedAtDesc(attempt.getOrder()).orElse(null);
                if (latest != null && latest.getId().equals(attempt.getId())) {
                    attempt.getOrder().setPaymentStatus(PaymentStatus.FAILED);
                }
            }
            // No YouPI event can automatically settle the ScanAura order in this manual-verification integration.
            attempts.save(attempt);
        } catch (BusinessException ex) { throw ex; }
        catch (Exception ex) { throw new BusinessException("Invalid payment webhook payload."); }
    }

    private boolean validSignature(byte[] raw, String header, String merchantWebhookSecret) {
        try {
            if (!present(header) || !present(merchantWebhookSecret)) return false;
            Mac mac = Mac.getInstance("HmacSHA256"); mac.init(new SecretKeySpec(merchantWebhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String expected = HexFormat.of().formatHex(mac.doFinal(raw));
            String supplied = header.startsWith("sha256=") ? header.substring(7) : header;
            return MessageDigest.isEqual(expected.getBytes(StandardCharsets.US_ASCII), supplied.toLowerCase().getBytes(StandardCharsets.US_ASCII));
        } catch (Exception ex) { return false; }
    }
    private boolean present(String value) { return value != null && !value.isBlank(); }
    private OnlinePaymentResponse map(OnlinePaymentAttempt a) {
        CustomerOrder o = a.getOrder();
        return new OnlinePaymentResponse(a.getId(), o.getId(), o.getOrderNumber(), o.getCustomerName(), o.getCustomerPhone(),
                o.getGrandTotal(), a.getProvider(), a.getProviderPaymentId(), a.getCheckoutUrl(), a.getStatus(), a.getUtr(),
                a.getGatewayEvent(), a.getReviewNote(), a.getCreatedAt(), o.getPaymentStatus().name());
    }
}
