package com.teamon5.livepick.inquiry.presentation.dto;

import com.teamon5.livepick.inquiry.application.dto.InquiryAnswerResult;
import com.teamon5.livepick.inquiry.domain.enums.InquiryAnswerStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;

import java.time.LocalDateTime;

// 임시저장이면 answeredAt은 null이고 inquiry 상태는 WAITING 그대로다
public record InquiryAnswerResponse(
        String inquiryId,
        InquiryStatus status,
        InquiryAnswerStatus answerStatus,
        LocalDateTime answeredAt
) {

    public static InquiryAnswerResponse from(InquiryAnswerResult result) {
        return new InquiryAnswerResponse(
                result.inquiryId(), result.status(), result.answerStatus(), result.answeredAt());
    }
}
