package com.scanaura.payment.service;

import com.scanaura.business.entity.Business;
import com.scanaura.business.repository.BusinessRepository;
import com.scanaura.common.exception.BusinessException;
import com.scanaura.common.util.SecurityUtil;
import com.scanaura.payment.dto.UpiGatewayCredentialResponse;
import com.scanaura.payment.dto.UpiGatewayCredentialUpdateRequest;
import com.scanaura.payment.entity.BusinessUpiGatewayCredential;
import com.scanaura.payment.repository.BusinessUpiGatewayCredentialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service @RequiredArgsConstructor @Transactional
public class UpiGatewayCredentialService {
    private final BusinessRepository businesses;
    private final BusinessUpiGatewayCredentialRepository credentials;
    private final PaymentCredentialCipher cipher;
    @Value("${scanaura.payment.youpi.api-url:}") private String apiUrl;

    public record PlainCredentials(String merchantId, String merchantApiKey, String webhookSecret) {}

    public UpiGatewayCredentialResponse current() { return status(currentBusiness()); }
    public UpiGatewayCredentialResponse save(UpiGatewayCredentialUpdateRequest request) {
        Business business = currentBusiness();
        if (!endpointConfigured()) throw new BusinessException("ScanAura's YouPI endpoint has not been configured by the platform administrator.");
        if (!cipher.isConfigured()) throw new BusinessException("The platform payment-encryption key is not configured. Contact ScanAura support.");
        BusinessUpiGatewayCredential credential = credentials.findByBusiness(business).orElseGet(BusinessUpiGatewayCredential::new);
        credential.setBusiness(business); credential.setProvider("YOUPI"); credential.setMerchantId(request.merchantId().trim());
        credential.setMerchantApiKeyEncrypted(cipher.encrypt(request.merchantApiKey().trim()));
        credential.setWebhookSecretEncrypted(cipher.encrypt(request.webhookSecret().trim())); credential.setEnabled(true);
        credentials.save(credential);
        return status(business);
    }

    @Transactional(readOnly = true)
    public boolean isConfigured(Business business) { return endpointConfigured() && cipher.isConfigured() && credentials.findByBusiness(business).filter(c -> c.isEnabled()).isPresent(); }

    @Transactional(readOnly = true)
    public PlainCredentials forBusiness(Business business) {
        BusinessUpiGatewayCredential c = credentials.findByBusiness(business).filter(BusinessUpiGatewayCredential::isEnabled)
                .orElseThrow(() -> new BusinessException("This business has not connected its own UPI merchant account."));
        if (!endpointConfigured() || !cipher.isConfigured()) throw new BusinessException("ScanAura's UPI gateway endpoint or payment-encryption key is not configured.");
        return new PlainCredentials(c.getMerchantId(), cipher.decrypt(c.getMerchantApiKeyEncrypted()), cipher.decrypt(c.getWebhookSecretEncrypted()));
    }

    public String encryptSnapshot(String secret) { return cipher.encrypt(secret); }
    public String decryptSnapshot(String encrypted) { return cipher.decrypt(encrypted); }
    private UpiGatewayCredentialResponse status(Business business) {
        Optional<BusinessUpiGatewayCredential> current = credentials.findByBusiness(business).filter(BusinessUpiGatewayCredential::isEnabled);
        String masked = current.map(c -> { String id = c.getMerchantId(); return id.length() <= 5 ? "•••••" : "••••" + id.substring(id.length() - 5); }).orElse(null);
        return new UpiGatewayCredentialResponse(current.isPresent() && endpointConfigured(), masked, endpointConfigured());
    }
    private boolean endpointConfigured() { return apiUrl != null && !apiUrl.isBlank() && (apiUrl.startsWith("https://") || apiUrl.startsWith("http://localhost")); }
    private Business currentBusiness() { return businesses.findByOwner(SecurityUtil.getCurrentUser()).orElseThrow(() -> new BusinessException("Business not found.")); }
}
