package com.teamon5.livepick.inquiry.presentation.dto;

import com.msa.common.core.page.PageConstants;
import com.teamon5.livepick.inquiry.application.dto.MyInquirySearchCondition;

public record MyInquirySearchRequest(
        String relatedOrderNo,
        Integer page,
        Integer size
) {

    public MyInquirySearchCondition toCondition(String userUuid) {
        return new MyInquirySearchCondition(
                userUuid,
                blankToNull(relatedOrderNo),
                page == null ? PageConstants.DEFAULT_PAGE : page,
                size == null ? PageConstants.DEFAULT_SIZE : size
        );
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
