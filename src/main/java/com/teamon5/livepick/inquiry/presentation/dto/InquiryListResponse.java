package com.teamon5.livepick.inquiry.presentation.dto;

import com.teamon5.livepick.inquiry.application.dto.InquiryResult;
import com.teamon5.livepick.inquiry.domain.enums.InquiryAnswerStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquirySubtype;
import com.teamon5.livepick.inquiry.domain.enums.InquiryType;

import java.time.LocalDateTime;

public record InquiryListResponse(
        String inquiryId,
        String inquiryNo,
        InquiryType inquiryType,
        String storeUuid,
        InquirySubtype subtype,
        String relatedOrderNo,
        String title,
        InquiryStatus status,
        InquiryAnswerStatus replyStatus,
        LocalDateTime publishedAt,
        LocalDateTime createdAt,
        LocalDateTime repliedAt
) {

    public static InquiryListResponse from(InquiryResult result) {
        return new InquiryListResponse(
                result.inquiryId(),
                result.inquiryNo(),
                result.inquiryType(),
                result.storeUuid(),
                result.subtype(),
                result.relatedOrderNo(),
                result.title(),
                result.status(),
                result.replyStatus(),
                result.publishedAt(),
                result.createdAt(),
                result.repliedAt()
        );
    }
}
