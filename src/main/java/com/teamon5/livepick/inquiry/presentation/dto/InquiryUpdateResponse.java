package com.teamon5.livepick.inquiry.presentation.dto;

import com.teamon5.livepick.inquiry.application.dto.InquiryUpdateResult;
import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;

import java.time.LocalDateTime;

public record InquiryUpdateResponse(
        String inquiryId,
        InquiryStatus status,
        LocalDateTime updatedAt
) {

    public static InquiryUpdateResponse from(InquiryUpdateResult result) {
        return new InquiryUpdateResponse(result.inquiryId(), result.status(), result.updatedAt());
    }
}
