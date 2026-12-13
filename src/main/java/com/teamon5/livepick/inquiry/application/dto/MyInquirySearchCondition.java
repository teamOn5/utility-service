package com.teamon5.livepick.inquiry.application.dto;

public record MyInquirySearchCondition(
        String userUuid,
        String relatedOrderNo,
        int page,
        int size
) {
}
