package com.teamon5.livepick.inquiry.application.dto;

import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
import com.teamon5.livepick.inquiry.domain.model.Inquiry;

import java.time.LocalDateTime;

public record InquiryCreateResult(
        String inquiryId,
        String inquiryNo,
        InquiryStatus status,
        LocalDateTime createdAt
) {

    public static InquiryCreateResult from(Inquiry inquiry) {
        return new InquiryCreateResult(
                inquiry.getPublicId(),
                inquiry.getInquiryNo(),
                inquiry.getInquiryStatus(),
                inquiry.getCreatedAt()
        );
    }
}
