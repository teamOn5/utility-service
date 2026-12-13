package com.teamon5.livepick.inquiry.application.dto;

import com.teamon5.livepick.inquiry.domain.enums.InquiryAnswerStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
import com.teamon5.livepick.inquiry.domain.model.Inquiry;

import java.time.LocalDateTime;

public record InquiryAnswerResult(
        String inquiryId,
        InquiryStatus status,
        InquiryAnswerStatus answerStatus,
        LocalDateTime answeredAt
) {

    public static InquiryAnswerResult published(Inquiry inquiry) {
        return new InquiryAnswerResult(
                inquiry.getPublicId(), inquiry.getInquiryStatus(), InquiryAnswerStatus.PUBLISHED, inquiry.getRepliedAt());
    }

    public static InquiryAnswerResult draft(Inquiry inquiry) {
        return new InquiryAnswerResult(
                inquiry.getPublicId(), inquiry.getInquiryStatus(), InquiryAnswerStatus.DRAFT, null);
    }
}
