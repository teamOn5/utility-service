package com.teamon5.livepick.inquiry.presentation.dto;

import com.teamon5.livepick.inquiry.application.dto.InquiryReplyCommand;
import com.teamon5.livepick.inquiry.domain.enums.InquiryAnswerStatus;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

// status를 생략하면 발행(PUBLISHED). 임시저장(DRAFT)은 본문 필수 검사를 하지 않고, 발행 시 도메인에서 검사한다.
public record InquiryAnswerRequest(
        @Size(max = 2000) String content,
        @Size(max = 5) List<UUID> attachmentMediaIds,
        Boolean notifyCustomer,
        InquiryAnswerStatus status
) {

    public InquiryReplyCommand toCommand(String userUuid, String shopId, String inquiryId) {
        return new InquiryReplyCommand(
                userUuid,
                shopId,
                inquiryId,
                content,
                toMediaUuids(attachmentMediaIds),
                notifyCustomer == null || notifyCustomer,
                status == null ? InquiryAnswerStatus.PUBLISHED : status
        );
    }

    static List<String> toMediaUuids(List<UUID> mediaIds) {
        return mediaIds == null ? List.of() : mediaIds.stream().map(UUID::toString).toList();
    }
}
