package com.teamon5.livepick.inquiry.application.dto;

import com.teamon5.livepick.inquiry.domain.enums.InquiryAnswerStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquirySubtype;
import com.teamon5.livepick.inquiry.domain.enums.InquiryType;
import com.teamon5.livepick.inquiry.domain.model.Inquiry;

import java.time.LocalDateTime;

public record InquiryDetailResult(
        String inquiryId,
        String inquiryNo,
        InquiryType inquiryType,
        String storeUuid,
        InquirySubtype subtype,
        String relatedOrderUuid,
        String relatedOrderNo,
        String relatedOrderItemUuid,
        String relatedProductUuid,
        String title,
        String content,
        InquiryStatus status,
        InquiryAnswerStatus replyStatus,
        String replyContent,
        String repliedByDisplayName,
        boolean replyNotifyCustomer,
        LocalDateTime publishedAt,
        LocalDateTime repliedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static InquiryDetailResult from(Inquiry inquiry) {
        return new InquiryDetailResult(
                inquiry.getPublicId(),
                inquiry.getInquiryNo(),
                inquiry.getInquiryType(),
                inquiry.getStoreUuid(),
                inquiry.getSubtype(),
                inquiry.getRelatedOrderUuid(),
                inquiry.getRelatedOrderNo(),
                inquiry.getRelatedOrderItemUuid(),
                inquiry.getRelatedProductUuid(),
                inquiry.getTitle(),
                inquiry.getContent(),
                inquiry.getInquiryStatus(),
                inquiry.getReplyStatus(),
                inquiry.getReplyContent(),
                inquiry.getRepliedByDisplayName(),
                inquiry.isReplyNotifyCustomer(),
                inquiry.getPublishedAt(),
                inquiry.getRepliedAt(),
                inquiry.getCreatedAt(),
                inquiry.getUpdatedAt()
        );
    }
}
