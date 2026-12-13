package com.teamon5.livepick.inquiry.application.dto;

import com.teamon5.livepick.inquiry.domain.enums.InquiryAnswerStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquirySubtype;
import com.teamon5.livepick.inquiry.domain.enums.InquiryType;
import com.teamon5.livepick.inquiry.domain.model.Inquiry;

import java.time.LocalDateTime;

public record InquiryResult(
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

    public static InquiryResult from(Inquiry inquiry) {
        return new InquiryResult(
                inquiry.getPublicId(),
                inquiry.getInquiryNo(),
                inquiry.getInquiryType(),
                inquiry.getStoreUuid(),
                inquiry.getSubtype(),
                inquiry.getRelatedOrderNo(),
                inquiry.getTitle(),
                inquiry.getInquiryStatus(),
                inquiry.getReplyStatus(),
                inquiry.getPublishedAt(),
                inquiry.getCreatedAt(),
                inquiry.getRepliedAt()
        );
    }
}
