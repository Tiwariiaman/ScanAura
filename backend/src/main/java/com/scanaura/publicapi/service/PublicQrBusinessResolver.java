package com.scanaura.publicapi.service;

import com.scanaura.business.entity.Business;
import com.scanaura.common.exception.BusinessException;
import com.scanaura.qr.entity.QrCode;
import com.scanaura.qr.repository.QrCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Resolves the public QR token in exactly the same way as PublicServiceImpl.
 * Public customer routes receive QrCode.qrCode, not Business.qrSlug.
 */
@Component
@RequiredArgsConstructor
public class PublicQrBusinessResolver {

    private final QrCodeRepository qrCodeRepository;

    public Business resolveActiveBusiness(String qrCodeValue) {
        if (qrCodeValue == null || qrCodeValue.isBlank()) {
            throw new BusinessException("QR Code is required.");
        }

        QrCode qrCode = qrCodeRepository.findByQrCode(qrCodeValue.trim())
                .orElseThrow(() -> new BusinessException("QR Code not found."));

        if (!Boolean.TRUE.equals(qrCode.getActive())) {
            throw new BusinessException("QR Code is inactive.");
        }

        Business business = qrCode.getBusiness();
        if (business == null || !Boolean.TRUE.equals(business.getActive())) {
            throw new BusinessException("Business not found.");
        }

        return business;
    }
}
