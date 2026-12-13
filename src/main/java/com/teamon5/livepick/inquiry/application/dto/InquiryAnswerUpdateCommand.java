package com.teamon5.livepick.inquiry.application.dto;

import com.teamon5.livepick.inquiry.domain.enums.InquiryAnswerStatus;

import java.util.List;
import java.util.Set;

// sentFields: 요청 본문에 보낸 필드 이름. 보내지 않은 필드는 기존 임시저장 값을 그대로 쓴다.
public record InquiryAnswerUpdateCommand(
        String userUuid,
        String shopUuid,
        String inquiryId,
        Set<String> sentFields,
        String content,
        List<String> mediaUuids,
        boolean notifyCustomer,
        InquiryAnswerStatus status
) {

    public boolean isSent(String field) {
        return sentFields.contains(field);
    }
}
