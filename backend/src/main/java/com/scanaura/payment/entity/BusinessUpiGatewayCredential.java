package com.scanaura.payment.entity;

import com.scanaura.business.entity.Business;
import com.scanaura.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity @Table(name = "business_upi_gateway_credentials", uniqueConstraints = @UniqueConstraint(name = "uk_business_upi_gateway_credential", columnNames = "business_id"))
@Getter @Setter
public class BusinessUpiGatewayCredential extends BaseEntity {
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;
    @Column(name = "provider", nullable = false, length = 30) private String provider = "YOUPI";
    @Column(name = "merchant_id", nullable = false, length = 100) private String merchantId;
    @Column(name = "merchant_api_key_encrypted", nullable = false, length = 1000) private String merchantApiKeyEncrypted;
    @Column(name = "webhook_secret_encrypted", nullable = false, length = 1000) private String webhookSecretEncrypted;
    @Column(name = "enabled", nullable = false) private boolean enabled = true;
}
