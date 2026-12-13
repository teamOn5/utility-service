package com.teamon5.livepick.inquiry.domain.enums;

import java.util.Set;

public enum InquiryMediaType {
    IMAGE(Set.of("image/jpeg", "image/png", "image/gif", "image/webp")),
    DOCUMENT(Set.of("application/pdf"));

    private final Set<String> allowedContentTypes;

    InquiryMediaType(Set<String> allowedContentTypes) {
        this.allowedContentTypes = allowedContentTypes;
    }

    public boolean supports(String contentType) {
        if (contentType == null) {
            return false;
        }
        return allowedContentTypes.contains(contentType.toLowerCase());
    }
}
