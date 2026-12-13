package com.teamon5.livepick.inquiry.application.dto;

import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;

public record ShopInquirySearchCondition(
        String shopId,
        InquiryStatus status,
        String relatedOrderNo,
        int page,
        int size
) {
}
