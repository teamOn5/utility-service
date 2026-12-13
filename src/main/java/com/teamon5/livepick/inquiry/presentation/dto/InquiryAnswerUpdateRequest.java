package com.teamon5.livepick.inquiry.presentation.dto;

import com.teamon5.livepick.inquiry.domain.enums.InquiryAnswerStatus;
import com.teamon5.livepick.inquiry.application.dto.InquiryAnswerUpdateCommand;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import com.fasterxml.jackson.annotation.JsonSetter;

// 답변 임시저장 수정. 보낸 필드만 바꾼다. status=PUBLISHED면 발행한다 (본문이 비어 있으면 400).
public class InquiryAnswerUpdateRequest {

    private final Set<String> sentFields = new HashSet<>();
    private String content;
    private List<UUID> attachmentMediaIds;
    private Boolean notifyCustomer;
    private InquiryAnswerStatus status;

    @JsonSetter("content")
    public void setContent(String content) {
        markSent("content");
        this.content = content;
    }

    @JsonSetter("attachmentMediaIds")
    public void setAttachmentMediaIds(List<UUID> attachmentMediaIds) {
        markSent("attachmentMediaIds");
        this.attachmentMediaIds = attachmentMediaIds;
    }

    @JsonSetter("notifyCustomer")
    public void setNotifyCustomer(Boolean notifyCustomer) {
        markSent("notifyCustomer");
        this.notifyCustomer = notifyCustomer;
    }

    @JsonSetter("status")
    public void setStatus(InquiryAnswerStatus status) {
        markSent("status");
        this.status = status;
    }

    public InquiryAnswerUpdateCommand toCommand(String userUuid, String shopId, String inquiryId) {
        return new InquiryAnswerUpdateCommand(
                userUuid,
                shopId,
                inquiryId,
                Set.copyOf(sentFields),
                content,
                attachmentMediaIds == null
                        ? List.of()
                        : attachmentMediaIds.stream().map(UUID::toString).toList(),
                notifyCustomer == null || notifyCustomer,
                status == null ? InquiryAnswerStatus.DRAFT : status
        );
    }

    private void markSent(String field) {
        sentFields.add(field);
    }
}