package com.teamon5.livepick.inquiry.presentation.dto;

import com.msa.common.core.page.PageConstants;
import com.teamon5.livepick.inquiry.application.dto.ShopInquirySearchCondition;
import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;

public record ShopInquirySearchRequest(
        InquiryStatus status,
        String relatedOrderNo,
        Integer page,
        Integer size
) {

    public ShopInquirySearchCondition toCondition(String shopId) {
        return new ShopInquirySearchCondition(
                shopId,
                status,
                blankToNull(relatedOrderNo),
                page == null ? PageConstants.DEFAULT_PAGE : page,
                size == null ? PageConstants.DEFAULT_SIZE : size
        );
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
