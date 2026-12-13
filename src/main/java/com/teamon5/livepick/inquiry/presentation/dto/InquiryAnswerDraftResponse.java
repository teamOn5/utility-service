package com.teamon5.livepick.inquiry.presentation.dto;

import com.teamon5.livepick.inquiry.application.dto.InquiryAnswerDraftResult;

import java.time.LocalDateTime;
import java.util.List;

public record InquiryAnswerDraftResponse(
        String content,
        List<String> attachmentMediaIds,
        boolean notifyCustomer,
        LocalDateTime updatedAt
) {

    public static InquiryAnswerDraftResponse from(InquiryAnswerDraftResult result) {
        return new InquiryAnswerDraftResponse(
                result.content(),
                result.mediaUuids(),
                result.notifyCustomer(),
                result.updatedAt()
        );
    }
}