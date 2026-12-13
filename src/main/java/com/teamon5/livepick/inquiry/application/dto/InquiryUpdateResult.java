package com.teamon5.livepick.inquiry.application.dto;

import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
import com.teamon5.livepick.inquiry.domain.model.Inquiry;

import java.time.LocalDateTime;

public record InquiryUpdateResult(
        String inquiryId,
        InquiryStatus status,
        LocalDateTime updatedAt
) {

    public static InquiryUpdateResult from(Inquiry inquiry) {
        return new InquiryUpdateResult(inquiry.getPublicId(), inquiry.getInquiryStatus(), inquiry.getUpdatedAt());
    }
}
