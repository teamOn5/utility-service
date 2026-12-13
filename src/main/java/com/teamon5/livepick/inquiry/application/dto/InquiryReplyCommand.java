package com.teamon5.livepick.inquiry.application.dto;

import com.teamon5.livepick.inquiry.domain.enums.InquiryAnswerStatus;

import java.util.List;

public record InquiryReplyCommand(
        String userUuid,
        String shopUuid,
        String inquiryId,
        String content,
        List<String> mediaUuids,
        boolean notifyCustomer,
        InquiryAnswerStatus status
) {
}
