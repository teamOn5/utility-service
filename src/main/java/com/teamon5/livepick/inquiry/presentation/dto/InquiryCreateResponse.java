package com.teamon5.livepick.inquiry.presentation.dto;

import com.teamon5.livepick.inquiry.application.dto.InquiryCreateResult;
import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;

import java.time.LocalDateTime;

public record InquiryCreateResponse(
        String inquiryId,
        String inquiryNo,
        InquiryStatus status,
        LocalDateTime createdAt
) {

    public static InquiryCreateResponse from(InquiryCreateResult result) {
        return new InquiryCreateResponse(
                result.inquiryId(),
                result.inquiryNo(),
                result.status(),
                result.createdAt()
        );
    }
}
