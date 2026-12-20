package com.patua.core.compliance.application.ports.out;

import java.util.Map;

public interface DocumentVerificationPort {

    boolean supports(String documentType);

    VerificationResult verify(DocumentVerificationRequest request);

    record DocumentVerificationRequest(
            String country,
            String state,
            String city,
            String documentType,
            String documentNumber,
            byte[] fileBytes) {
    }

    record VerificationResult(
            VerificationStatus status,
            String summary,
            Map<String, String> extractedFields) {
    }

    enum VerificationStatus {
        VERIFIED,
        REJECTED,
        NEEDS_MANUAL_REVIEW,
        UNAVAILABLE
    }
}
