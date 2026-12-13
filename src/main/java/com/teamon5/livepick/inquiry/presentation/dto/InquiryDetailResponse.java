package com.teamon5.livepick.inquiry.presentation.dto;

import com.teamon5.livepick.inquiry.application.dto.InquiryAnswerDraftResult;
import com.teamon5.livepick.inquiry.application.dto.InquiryDetailResult;
import com.teamon5.livepick.inquiry.domain.enums.InquiryAnswerStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquirySubtype;
import com.teamon5.livepick.inquiry.domain.enums.InquiryType;

import java.time.LocalDateTime;
import java.util.Optional;

public record InquiryDetailResponse(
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
        LocalDateTime updatedAt,
        // 임시저장 답변: 판매자 상세 조회에서만 채운다. 그 외에는 null
        InquiryAnswerDraftResponse answerDraft
) {

    public static InquiryDetailResponse from(InquiryDetailResult result) {
        return from(result, Optional.empty());
    }

    public static InquiryDetailResponse from(InquiryDetailResult result, Optional<InquiryAnswerDraftResult> draft) {
        return new InquiryDetailResponse(
                result.inquiryId(),
                result.inquiryNo(),
                result.inquiryType(),
                result.storeUuid(),
                result.subtype(),
                result.relatedOrderUuid(),
                result.relatedOrderNo(),
                result.relatedOrderItemUuid(),
                result.relatedProductUuid(),
                result.title(),
                result.content(),
                result.status(),
                result.replyStatus(),
                result.replyContent(),
                result.repliedByDisplayName(),
                result.replyNotifyCustomer(),
                result.publishedAt(),
                result.repliedAt(),
                result.createdAt(),
                result.updatedAt(),
                draft.map(InquiryAnswerDraftResponse::from).orElse(null)
        );
    }
}
